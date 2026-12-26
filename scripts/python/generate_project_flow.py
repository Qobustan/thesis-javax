#!/usr/bin/env python3
"""
Generate flow.puml, project-analysis.html and project.penpot from a Spring Boot project.

- Scans src/main/java and src/main/resources/templates
- Excludes files/paths that contain 'legacy' or 'deprecated' (case-insensitive)
- Excludes Java files that contain @Deprecated or @Legacy (simple text search)
- Best-effort parsing of @GetMapping/@PostMapping/@RequestMapping and method return "view" strings
- Best-effort parsing of templates for href/th:href, action/th:action, button[formaction]

Usage:
  python3 tools/generate_project_flow.py --root . --outdir .

Requires:
  pip install beautifulsoup4 lxml
"""
from pathlib import Path
import re
import json
import zipfile
from bs4 import BeautifulSoup
import argparse

JAVA_ROOT = "src/main/java"
TEMPLATE_ROOT = "src/main/resources/templates"
OUT_PUML = "flow.puml"
OUT_HTML = "project-analysis.html"
OUT_PENPOT = "project.penpot"

MAPPING_ANNOS = ["GetMapping","PostMapping","PutMapping","DeleteMapping","PatchMapping","RequestMapping"]

def is_ignored_path(path_str: str) -> bool:
    p = path_str.lower()
    return ("legacy" in p) or ("deprecated" in p)

def file_contains_deprecated_or_legacy(text: str) -> bool:
    return bool(re.search(r'@\s*Deprecated\b', text)) or bool(re.search(r'@\s*Legacy\b', text))

def normalize_path(p: str) -> str:
    if not p:
        return "/"
    s = p.strip()
    m = re.search(r'@\{\s*([^}]+)\s*\}', s)
    if m:
        s = m.group(1)
    s = s.split("?")[0].split("#")[0]
    s = s.strip().strip('"').strip("'")
    if s == "":
        return "/"
    if not s.startswith("/"):
        s = "/" + s
    if len(s) > 1 and s.endswith("/"):
        s = s[:-1]
    return s

def parse_templates(root: Path):
    templates = {}
    if not root.exists():
        return templates
    for f in root.rglob("*.html"):
        rel = str(f.relative_to(root)).replace("\\","/")
        if is_ignored_path(rel):
            continue
        txt = f.read_text(encoding="utf-8", errors="ignore")
        soup = BeautifulSoup(txt, "lxml")
        links = set()
        forms = set()
        assets = set()
        for a in soup.find_all("a"):
            href = a.get("href") or a.get("th:href")
            if href:
                links.add(href.strip())
        for form in soup.find_all("form"):
            action = form.get("action") or form.get("th:action")
            if action:
                forms.add(action.strip())
        for b in soup.find_all(["button","input"]):
            fa = b.get("formaction") or b.get("th:formaction")
            if fa:
                forms.add(fa.strip())
        for tag in soup.find_all(["script","link","img"]):
            src = tag.get("src") or tag.get("href")
            if src:
                assets.add(src.strip())
        templates[rel] = {"links": list(links), "forms": list(forms), "assets": list(assets)}
    return templates

def parse_java_controllers(root: Path):
    controllers = {}
    java_root = root / JAVA_ROOT
    if not java_root.exists():
        return controllers
    for f in java_root.rglob("*.java"):
        rel = str(f.relative_to(root)).replace("\\","/")
        if is_ignored_path(rel):
            continue
        txt = f.read_text(encoding="utf-8", errors="ignore")
        if file_contains_deprecated_or_legacy(txt):
            continue
        # quick check for controller annotation
        if not re.search(r'@\s*(Controller|RestController|UnmappedController)\b', txt):
            continue
        # class name
        cn = None
        mcn = re.search(r'\bclass\s+([A-Za-z0-9_]+)', txt)
        if mcn:
            cn = mcn.group(1)
        else:
            cn = f.stem
        # class-level mappings
        class_paths = []
        for m in re.finditer(r'@RequestMapping\s*\(\s*([^\)]*)\)', txt, re.DOTALL):
            inner = m.group(1)
            vals = re.findall(r'"([^"]+)"', inner)
            for v in vals:
                class_paths.append(normalize_path(v))
        if not class_paths:
            class_paths = ["/"]
        # methods
        methods = []
        # find method annotations + signature (best-effort)
        method_iter = re.finditer(r'((?:\s*@[\w\(\)\s="{},.:/_-]*\s*)*)\s*(public|private|protected)?\s+[^\(]+\s+([A-Za-z0-9_]+)\s*\([^\)]*\)\s*\{', txt, re.DOTALL)
        for mi in method_iter:
            ann_block = mi.group(1) or ""
            method_name = mi.group(3)
            # collect mapping annotations from annotation block
            mappings = []
            http_methods = []
            for anno in MAPPING_ANNOS:
                for amm in re.finditer(r'@%s\s*\(\s*([^\)]*)\)'%anno, ann_block, re.DOTALL):
                    inner = amm.group(1)
                    vals = re.findall(r'"([^"]+)"', inner)
                    if not vals:
                        vals = re.findall(r'path\s*=\s*"(.*?)"', inner)
                    for v in vals:
                        mappings.append(normalize_path(v))
                    if anno != "RequestMapping":
                        http_methods.append(anno.replace("Mapping","").upper())
                    else:
                        mm = re.findall(r'RequestMethod\.([A-Z]+)', inner)
                        http_methods.extend(mm)
            if not mappings:
                mappings = ["/"]
            # extract method body text roughly to find return "view"
            # naive: find substring from method start to next "}" at same depth (approx)
            start = mi.end()
            depth = 1
            idx = start
            body = ""
            while idx < len(txt):
                if txt[idx] == "{":
                    depth += 1
                elif txt[idx] == "}":
                    depth -= 1
                    if depth == 0:
                        body = txt[start:idx]
                        break
                idx += 1
            rv = None
            mrv = re.search(r'return\s+"([^"]+)";', body or "")
            if mrv:
                rv = mrv.group(1)
            response_body = bool(re.search(r'@\s*ResponseBody\b', ann_block)) or bool(re.search(r'@\s*RestController\b', txt))
            methods.append({"name": method_name, "mappings": mappings, "http": http_methods, "return_view": rv, "response_body": response_body})
        controllers[cn] = {"file": rel, "class_paths": class_paths, "methods": methods}
    return controllers

def build_entries(controllers):
    entries = []
    for cname, cinfo in controllers.items():
        for m in cinfo["methods"]:
            for cp in cinfo["class_paths"]:
                for mp in m["mappings"]:
                    # combine
                    if cp == "/":
                        full = mp
                    elif mp == "/":
                        full = cp
                    else:
                        full = (cp.rstrip("/") + "/" + mp.lstrip("/")).replace("//","/")
                    full = normalize_path(full)
                    entries.append({"controller": cname, "method": m["name"], "path": full, "return_view": m["return_view"], "response_body": m["response_body"], "file": cinfo["file"]})
    return entries

def generate_puml(controllers, templates, entries, out_path: Path):
    lines = []
    lines.append("@startuml")
    lines.append("skinparam componentStyle rect")
    lines.append("left to right direction")
    lines.append("title Project Flow (auto-generated)")
    lines.append("")
    # Controller components (controller.method names must be valid identifiers)
    for cname, cinfo in controllers.items():
        lines.append(f'package "Controller: {cname}" {{')
        for m in cinfo["methods"]:
            node = f'CTRL_{cname}_{m["name"]}'
            label = f'{m["name"]}\\n({cname})'
            lines.append(f'  component "{label}" as {node}')
        lines.append("}")
        lines.append("")
    # Templates
    lines.append('package "Templates" {')
    for tpl in sorted(templates.keys()):
        node = "TPL_" + re.sub(r'[^0-9A-Za-z_]','_', tpl)
        lines.append(f'  component "{tpl}" as {node}')
    lines.append("}")
    lines.append("")
    # static
    lines.append('component "Static / External" as STATIC')
    lines.append("")
    # controller -> template edges (returns)
    for e in entries:
        if e["return_view"]:
            view = e["return_view"]
            # find matching template file (best-effort)
            matched = None
            for tpl in templates.keys():
                if tpl.endswith(view + ".html") or tpl == view or tpl == view + ".html" or tpl.replace(".html","") == view:
                    matched = tpl
                    break
            if matched:
                cnode = f'CTRL_{e["controller"]}_{e["method"]}'
                tnode = "TPL_" + re.sub(r'[^0-9A-Za-z_]','_', matched)
                lines.append(f'{cnode} --> {tnode} : returns "{view}"')
    # template -> controller edges from template links/forms
    # build quick lookup: path -> list(controller.method)
    lookup = {}
    for e in entries:
        lookup.setdefault(e["path"], []).append(f'CTRL_{e["controller"]}_{e["method"]}')
    for tpl, info in templates.items():
        tnode = "TPL_" + re.sub(r'[^0-9A-Za-z_]','_', tpl)
        for raw in info["links"] + info["forms"]:
            # normalize
            np = raw
            m = re.search(r'@\{\s*([^}]+)\s*\}', np)
            if m:
                np = m.group(1)
            np = np.split("?")[0].split("#")[0]
            if not np.startswith("/"):
                # relative or dynamic -> unresolved
                lines.append(f'{tnode} --> STATIC : unresolved "{raw}"')
                continue
            npn = normalize_path(np)
            if npn in lookup:
                for target in lookup[npn]:
                    lines.append(f'{tnode} --> {target} : "{raw}"')
            else:
                # try pattern matching for path params (simple)
                matched_any = False
                for p in lookup.keys():
                    patt = '^' + re.sub(r'\{[^/]+\}', '[^/]+', p) + '$'
                    try:
                        if re.match(patt, npn):
                            for target in lookup[p]:
                                lines.append(f'{tnode} --> {target} : "{raw}" (pattern match)')
                                matched_any = True
                    except re.error:
                        pass
                if not matched_any:
                    lines.append(f'{tnode} --> STATIC : unresolved "{raw}"')
    lines.append("")
    lines.append('note bottom left')
    lines.append('  Generated by generate_project_flow.py')
    lines.append('  Excludes files with @Deprecated/@Legacy and paths containing legacy/deprecated')
    lines.append('end note')
    lines.append("@enduml")
    out_path.write_text("\n".join(lines), encoding="utf-8")
    print("WROTE:", out_path)

def generate_html(controllers, templates, entries, out_path: Path):
    html = []
    html.append("<!doctype html><html><head><meta charset='utf-8'><title>Project Analysis</title></head><body>")
    html.append("<h1>Project Analysis</h1>")
    html.append(f"<p>Controllers: {len(controllers)} — Templates: {len(templates)}</p>")
    html.append("<h2>Endpoints</h2><table border='1'><tr><th>Controller</th><th>Method</th><th>Path</th><th>Return View</th></tr>")
    for e in entries:
        html.append(f"<tr><td>{e['controller']}</td><td>{e['method']}</td><td>{e['path']}</td><td>{e['return_view'] or ''}</td></tr>")
    html.append("</table>")
    html.append("<h2>Templates</h2><table border='1'><tr><th>Template</th><th>Links/Forms</th><th>Assets</th></tr>")
    for tpl, info in templates.items():
        raw = "<br/>".join(info["links"]+info["forms"])
        assets = "<br/>".join(info["assets"])
        html.append(f"<tr><td>{tpl}</td><td>{raw}</td><td>{assets}</td></tr>")
    html.append("</table></body></html>")
    out_path.write_text("\n".join(html), encoding="utf-8")
    print("WROTE:", out_path)

def generate_penpot(controllers, templates, entries, out_path: Path):
    data = {"controllers": controllers, "templates": list(templates.keys()), "entries": entries}
    with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("data.json", json.dumps(data, indent=2, ensure_ascii=False))
        zf.writestr("version.json", json.dumps({"schema-version": 2}))
    print("WROTE:", out_path)

def main(root, outdir):
    rootp = Path(root)
    tpl_root = rootp / TEMPLATE_ROOT
    controllers = parse_java_controllers(rootp)
    templates = parse_templates(tpl_root)
    entries = build_entries(controllers)
    outdirp = Path(outdir)
    outdirp.mkdir(parents=True, exist_ok=True)
    generate_puml(controllers, templates, entries, outdirp / OUT_PUML)
    generate_html(controllers, templates, entries, outdirp / OUT_HTML)
    generate_penpot(controllers, templates, entries, outdirp / OUT_PENPOT)

if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", "-r", default=".", help="project root")
    ap.add_argument("--outdir", "-o", default=".", help="output dir")
    args = ap.parse_args()
    main(args.root, args.outdir)
