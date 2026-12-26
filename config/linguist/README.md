# Generate Languages HTML — README

Dieser README enthält alles, um die GitHub‑Action aufzusetzen, die aus der GitHub Languages API eine vollständige, statische HTML‑Visualisierung erzeugt (alle Sprachen, Bytes, Prozent). Die Action benötigt keinen persönlichen Token (PAT) — sie nutzt automatisch `GITHUB_TOKEN` in GitHub Actions. Ideal für private Repos, die später public werden sollen.

Inhalt
- Kurzüberblick
- Welche Dateien / Pfade (vollständig) — zum Einfügen/Committen
- Schritt‑für‑Schritt: Installation & Ausführung
- Wie Du das erzeugte HTML bekommst
- Hinweise zu Sicherheit & Privatsphäre
- Anpassungen & Erweiterungen
- Die drei Dateien (Workflow, Node‑Script, HTML‑Template)

---

## Kurzüberblick

Ziel
- Automatisch bei jedem Push (oder manuell per `workflow_dispatch`) die GitHub Languages API aufrufen.
- Eine statische HTML‑Datei erzeugen, die sämtliche Sprachen (ohne GitHub‑UI‑Aggregation „Other“) anzeigt — Tabellen + Chart.js Diagramme.
- HTML als Action‑Artifact bereitstellen (Download & Offline‑Nutzung).

Vorteile
- Kein PAT notwendig.
- Keine Änderungen am Quellcode (nur Commit der Action/Script/Template).
- Funktioniert für private Repositories (Action hat Zugriff über `GITHUB_TOKEN`).

---

## Dateien / Pfade (zum Hinzufügen in Dein Repo)

Füge die folgenden Dateien exakt so in Dein Repo ein:

1. `.github/workflows/generate-languages.yml` — GitHub Actions Workflow  
2. `tools/generate_languages_html.js` — Node‑Script zum Einbetten des languages.json in das Template  
3. `templates/languages-visualization-template.html` — HTML‑Template, in das die Daten eingebettet werden

Die Datei‑Inhalte findest Du weiter unten (Abschnitt "Die drei Dateien").

---

## Installation & Ausführung (kurz)

1. Dateien anlegen und committen:
   ```bash
   git add .github/workflows/generate-languages.yml tools/generate_languages_html.js templates/languages-visualization-template.html
   git commit -m "ci: add languages visualization workflow"
   git push
   ```

2. Workflow läuft:
   - Automatisch: bei jedem Push.
   - Manuell: GitHub → Actions → *Generate Languages HTML* → Run workflow.

3. Ergebnis:
   - Workflow erzeugt `languages-visualization.html` und lädt es als Artifact (Artifact‑Name: `languages-visualization`).
   - Download: GitHub → Actions → gewählter Run → Artifacts → `languages-visualization` → herunterladen → `languages-visualization.html` lokal öffnen (funktioniert offline).

---

## Was die Action genau macht (Kurz)

- `curl` holt `https://api.github.com/repos/${GITHUB_REPOSITORY}/languages` und speichert `languages.json`.
- Node‑Script liest `languages.json` und das Template, ersetzt Platzhalter und erzeugt `languages-visualization.html`.
- Action lädt `languages-visualization.html` als Artifact hoch.

Wichtige Platzhalter im Template:
- `%%LANGUAGES_JSON%%` — wird vom Script ersetzt (eingebettetes JSON)
- `%%REPO_PLACEHOLDER%%` — Repository‑Name (wird gesetzt)
- `%%GENERATED_AT%%` — ISO‑Timestamp (wird gesetzt)

---

## Hinweise zu Sicherheit & Privatsphäre

- Kein persönlicher Token (PAT) notwendig: die Action verwendet `secrets.GITHUB_TOKEN` (automatisch verfügbar).
- Artifact enthält nur Sprache‑Statistiken (keine Secrets).
- Wenn Du später das HTML veröffentlichen möchtest, z. B. per `gh-pages`, kann das Workflow erweitert werden. Das würde ggf. zusätzliche Permissions erfordern — ich helfe dabei gern.
- Falls Du nicht möchtest, dass Actions regelmäßig laufen, kannst Du den Trigger entfernen und nur `workflow_dispatch` behalten (manuelle Ausführung).

---

## Erweiterungsmöglichkeiten (Optional)

- Automatisches Deployment der HTML nach `gh-pages` (nur sinnvoll, wenn Repo public oder Du möchtest eine private Pages-Lösung).
- Erzeugung eines README‑Snippets oder Badges mit Top‑N Sprachen.
- Speicherung der HTML als Release‑Asset statt Artifact.
- Periodische Runs (z. B. `schedule`) für zeitliche Historie.

---

## Die drei Dateien (Inhalt)

### 1) `.github/workflows/generate-languages.yml`
```yaml name=.github/workflows/generate-languages.yml
name: Generate Languages HTML

on:
  push:
    branches:
      - '**'
  workflow_dispatch: {}

permissions:
  contents: read

jobs:
  generate:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Get repository languages (GitHub API)
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          echo "Fetching languages for repo: $GITHUB_REPOSITORY"
          curl -s -H "Authorization: token $GITHUB_TOKEN" \
               -H "Accept: application/vnd.github.v3+json" \
               "https://api.github.com/repos/${GITHUB_REPOSITORY}/languages" \
               > languages.json
          echo "Saved languages.json (size: $(wc -c < languages.json) bytes)"
          cat languages.json || true

      - name: Setup Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '18'

      - name: Generate HTML (embed languages.json into template)
        run: |
          node tools/generate_languages_html.js languages.json templates/languages-visualization-template.html languages-visualization.html
        shell: bash
        env:
          GITHUB_REPOSITORY: ${{ github.repository }}

      - name: Upload languages HTML artifact
        uses: actions/upload-artifact@v4
        with:
          name: languages-visualization
          path: languages-visualization.html
```

---

### 2) `tools/generate_languages_html.js`
```javascript name=tools/generate_languages_html.js
#!/usr/bin/env node
/**
 * Usage:
 *   node tools/generate_languages_html.js languages.json templates/languages-visualization-template.html languages-visualization.html
 *
 * Behavior:
 * - Reads languages.json (GitHub API output)
 * - Reads template HTML
 * - Replaces placeholders:
 *     %%LANGUAGES_JSON%%      -> embedded JSON object (safe for <script>)
 *     %%REPO_PLACEHOLDER%%    -> process.env.GITHUB_REPOSITORY or 'unknown'
 *     %%GENERATED_AT%%        -> ISO timestamp
 *
 * Writes the resulting HTML to the specified output path.
 */

const fs = require('fs');
const path = require('path');

if (process.argv.length < 5) {
  console.error('Usage: node tools/generate_languages_html.js <languages.json> <template.html> <out.html>');
  process.exit(2);
}

const [,, languagesFile, templateFile, outFile] = process.argv;

function safeJsonEmbed(obj) {
  // produce a JSON string safe to embed inside a <script> block
  return JSON.stringify(obj).replace(/<\/script>/gi, '<\\/script>');
}

try {
  const langRaw = fs.existsSync(languagesFile) ? fs.readFileSync(languagesFile, 'utf8') : '{}';
  const langObj = JSON.parse(langRaw || '{}');

  const tpl = fs.readFileSync(templateFile, 'utf8');

  const embedded = safeJsonEmbed(langObj);
  const repo = process.env.GITHUB_REPOSITORY || 'unknown/unknown';
  const generatedAt = new Date().toISOString();

  let out = tpl.replace('%%LANGUAGES_JSON%%', embedded);
  out = out.replace(/%%REPO_PLACEHOLDER%%/g, repo);
  out = out.replace(/%%GENERATED_AT%%/g, generatedAt);

  fs.writeFileSync(outFile, out, 'utf8');
  console.log('Wrote', outFile);
} catch (err) {
  console.error('Error:', err);
  process.exit(1);
}
```

---

### 3) `templates/languages-visualization-template.html`
````html name=templates/languages-visualization-template.html
<!doctype html>
<html lang="de">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width,initial-scale=1"/>
  <title>GitHub Languages — vollständige Visualisierung</title>
  <style>
    body{font-family:Inter,system-ui,Arial,sans-serif;margin:20px;color:#111;background:#fff}
    header{margin-bottom:12px}
    .grid{display:grid;grid-template-columns:1fr 420px;gap:18px}
    .panel{border:1px solid #e6e6e6;padding:12px;border-radius:8px;background:#fbfbfb}
    table{width:100%;border-collapse:collapse;margin-top:8px}
    th,td{padding:8px;border-bottom:1px solid #eee;text-align:left}
    th{background:#f4f6f8}
    .small{font-size:13px;color:#666}
    .note{background:#fff8db;border:1px solid #f0e1a3;padding:8px;border-radius:6px}
    @media (max-width:980px){.grid{grid-template-columns:1fr}}
  </style>
  <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
</head>
<body>
  <header>
    <h1>Vollständige Sprachen‑Aufschlüsselung</h1>
    <p class="small">Dieses HTML wurde automatisch erzeugt durch die GitHub Action. Enthält die vollständige Liste aller Sprachen (ohne GitHub UI‑"Other").</p>
  </header>

  <div class="panel">
    <p class="small"><strong>Repository:</strong> %%REPO_PLACEHOLDER%%</p>
    <p class="small"><strong>Generiert am:</strong> %%GENERATED_AT%%</p>
  </div>

  <div class="grid" style="margin-top:14px">
    <div class="panel">
      <h3>Diagramme</h3>
      <canvas id="pieChart" style="max-height:360px"></canvas>
      <canvas id="barChart" style="margin-top:14px;max-height:280px"></canvas>
    </div>

    <aside class="panel">
      <h3>Details / Tabelle</h3>
      <div id="summary" class="small"></div>
      <table id="langTable">
        <thead><tr><th>Sprache</th><th>Bytes</th><th>%</th></tr></thead>
        <tbody></tbody>
      </table>
      <div style="margin-top:10px" class="note">
        Hinweis: Die GitHub API liefert die vollständige Liste aller Sprachen (Bytes). Diese Seite zeigt sie unverfälscht — ohne "Other"-Aggregation.
      </div>
    </aside>
  </div>

  <footer style="margin-top:14px" class="small">
    API‑Endpoint: <code>GET https://api.github.com/repos/{owner}/{repo}/languages</code>
  </footer>

<script>
/*
 The languages JSON is embedded by the Action.
 The placeholder %%LANGUAGES_JSON%% will be replaced with a JSON object, e.g.:
   {"Java":12345,"HTML":2345}
*/
const LANG_DATA = %%LANGUAGES_JSON%% || {};

function formatBytes(n) {
  if (!n) return "0 B";
  const units = ["B","KB","MB","GB"];
  const i = Math.floor(Math.log(n)/Math.log(1024) || 0);
  return (n / Math.pow(1024, i)).toFixed(2) + " " + units[i];
}

function render() {
  const data = LANG_DATA || {};
  const entries = Object.entries(data).sort((a,b)=>b[1]-a[1]);
  const total = entries.reduce((s,e)=>s+e[1],0) || 1;
  document.getElementById("summary").innerText = `Gesamt: ${total.toLocaleString()} Bytes — ${entries.length} Sprachen`;

  // populate table
  const tbody = document.querySelector("#langTable tbody");
  tbody.innerHTML = "";
  const labels = entries.map(e=>e[0]);
  const values = entries.map(e=>e[1]);
  for (const [lang, bytes] of entries) {
    const tr = document.createElement("tr");
    const pct = (bytes/total*100);
    tr.innerHTML = `<td>${lang}</td><td>${bytes.toLocaleString()} (${formatBytes(bytes)})</td><td>${pct.toFixed(2)}%</td>`;
    tbody.appendChild(tr);
  }

  // charts
  if (window._pie) window._pie.destroy();
  if (window._bar) window._bar.destroy();

  const colors = labels.map((_,i)=>`hsl(${(i*37)%360} 65% 55%)`);
  const pieCtx = document.getElementById("pieChart").getContext("2d");
  window._pie = new Chart(pieCtx, {
    type: 'pie',
    data: { labels, datasets: [{ data: values, backgroundColor: colors }] },
    options: { plugins: { legend: { position: 'right' } } }
  });

  const barCtx = document.getElementById("barChart").getContext("2d");
  window._bar = new Chart(barCtx, {
    type: 'bar',
    data: { labels, datasets: [{ label: 'Bytes', data: values, backgroundColor: colors }] },
    options: { indexAxis: 'y', scales: { x: { beginAtZero:true } }, plugins: { legend: { display:false } } }
  });
}

document.addEventListener('DOMContentLoaded', render);
</script>
</body>
</html>
