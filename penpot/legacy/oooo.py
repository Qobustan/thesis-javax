#!/usr/bin/env python3
import os
import re
import zipfile
import json
from pathlib import Path
import uuid

def parse_project(root='.'):
    controllers = {}
    templates = {}
    
    print("🔍 Analysiere Spring-Projekt...")
    
    # Controller extrahieren
    for root_dir, _, files in os.walk(f"{root}/src/main/java"):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root_dir, file)
                try:
                    with open(path, 'r', encoding='utf-8') as f:
                        content = f.read()
                        # Präzise Regex für Spring Annotations
                        patterns = [
                            r'[@]GetMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]PostMapping\s*\(\s*["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]RequestMapping\s*\(\s*(?:value\s*=\s*)?["\']([^"\',\)]+)["\',\s\)]',
                            r'[@]GetMapping\s*\(\s*value\s*=\s*["\']([^"\',\)]+)["\',\s\)]'
                        ]
                        urls = []
                        for pattern in patterns:
                            urls.extend(re.findall(pattern, content, re.MULTILINE | re.IGNORECASE))
                        
                        if urls:
                            controllers[file] = list(set([u.strip() for u in urls]))
                except:
                    continue
    
    # Templates listen
    template_dir = Path(f"{root}/src/main/resources/templates")
    if template_dir.exists():
        for html_file in template_dir.glob("*.html"):
            templates[html_file.name] = str(html_file)
    
    print(f"📊 {len(controllers)} Controller, {len(templates)} Templates")
    return controllers, templates

def create_valid_penpot(controllers, templates):
    # Penpot v2 korrektes Format
    project_id = str(uuid.uuid4())
    file_data = {
        "id": project_id,
        "name": "Spring-Prototyp",
        "version": 2,
        "data": {
            "pages": {},
            "components": {},
            "project-settings": {
                "layout-grid": {"enabled": False}
            }
        }
    }
    
    # Page 1: Controller Overview
    page1_id = str(uuid.uuid4())
    file_data["data"]["pages"][page1_id] = {
        "id": page1_id,
        "name": "🏗️ Controller Flow",
        "objects": {}
    }
    
    # Controller Rectangles
    y_offset = 200
    for i, (controller_name, urls) in enumerate(controllers.items()):
        rect_id = str(uuid.uuid4())
        text_id = str(uuid.uuid4())
        
        file_data["data"]["pages"][page1_id]["objects"][rect_id] = {
            "id": rect_id,
            "type": "rect",
            "x": 100 + (i % 4) * 350,
            "y": y_offset + (i // 4) * 150,
            "width": 320,
            "height": 100,
            "rx": 12,
            "fills": [{"fill": "#4caf50", "opacity": 1}],
            "strokes": [{"stroke": "#388e3c", "stroke-width": 3, "opacity": 1}],
            "name": f"Controller {controller_name}"
        }
        
        file_data["data"]["pages"][page1_id]["objects"][text_id] = {
            "id": text_id,
            "type": "text",
            "x": 120 + (i % 4) * 350,
            "y": y_offset + 40 + (i // 4) * 150,
            "width": 280,
            "height": 30,
            "content": f"{controller_name}\n{len(urls)} URLs",
            "font-family": "Inter",
            "font-size": 14,
            "fills": [{"fill": "#ffffff", "opacity": 1}]
        }
    
    # Page 2: Templates
    page2_id = str(uuid.uuid4())
    file_data["data"]["pages"][page2_id] = {
        "id": page2_id,
        "name": "🎨 UI Templates",
        "objects": {}
    }
    
    y_offset = 150
    for i, (template_name, _) in enumerate(templates.items()):
        rect_id = str(uuid.uuid4())
        text_id = str(uuid.uuid4())
        
        file_data["data"]["pages"][page2_id]["objects"][rect_id] = {
            "id": rect_id,
            "type": "rect",
            "x": 100,
            "y": y_offset + i * 120,
            "width": 600,
            "height": 100,
            "rx": 8,
            "fills": [{"fill": "#e3f2fd", "opacity": 1}],
            "strokes": [{"stroke": "#2196f3", "stroke-width": 2, "opacity": 1}],
            "name": f"Template {template_name}"
        }
        
        file_data["data"]["pages"][page2_id]["objects"][text_id] = {
            "id": text_id,
            "type": "text",
            "x": 120,
            "y": y_offset + 40 + i * 120,
            "width": 560,
            "height": 30,
            "content": template_name,
            "font-family": "Inter",
            "font-size": 18,
            "font-weight": "600",
            "fills": [{"fill": "#1976d2", "opacity": 1}]
        }
    
    # Als .penpot ZIP speichern
    with zipfile.ZipFile('spring-prototyp.penpot', 'w', zipfile.ZIP_DEFLATED) as zf:
        zf.writestr('data.json', json.dumps(file_data, indent=2))
        zf.writestr('version.json', '{"schema-version": 2}')
    
    print("✅ spring-prototyp.penpot ERSTELLT!")
    print("🚀 Penpot: File → Open → Datei öffnen")

if __name__ == "__main__":
    controllers, templates = parse_project()
    create_valid_penpot(controllers, templates)
