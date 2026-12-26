#!/bin/bash
set -e

# SSH statt HTTPS!
REMOTE_REPO="git@github.com:Qobustan/penpot_github_runner_server.git"
LOCAL_DIR="penpot_github_runner_server"

echo ""
echo "== Schritt 1: Klone dein Ziel-Repo in $LOCAL_DIR über SSH ..."
if [ -d "$LOCAL_DIR" ]; then
  echo "Ordner $LOCAL_DIR existiert schon! Bitte lösche oder benenne ihn um, bevor du weitermachst."
  exit 1
fi
git clone "$REMOTE_REPO" "$LOCAL_DIR"

cd "$LOCAL_DIR" || { echo "FEHLER: Konnte nicht in $LOCAL_DIR wechseln."; exit 1; }
if [ ! -d .git ]; then
  echo "FEHLER: Kein Git-Repo im Zielordner. Skript abgebrochen!"
  exit 1
else
  echo "Check: Im gültigen Git-Repo!"
fi

echo ""
echo "== Schritt 2: Klone Penpot als Unterordner (SSH, falls gewünscht) ..."
if [ -d penpot ]; then
  echo "Der Ordner 'penpot' existiert bereits! Bitte entferne ihn (rm -rf penpot) oder prüfe, ob vorherige Daten korrekt sind."
  exit 1
fi
git clone git@github.com:penpot/penpot.git penpot

echo ""
echo "== Schritt 3: Workflow & README erstellen/überschreiben..."

mkdir -p .github/workflows

cat > .github/workflows/penpot.yml <<'EOF'
name: Penpot temporär

on:
  workflow_dispatch:
    inputs:
      max_runtime:
        description: "Wie viele Sekunden soll Penpot laufen? (Max. 21600 = 6h, Standard: 3600)"
        required: false
        default: "3600"

jobs:
  penpot:
    runs-on: ubuntu-latest
    steps:
      - name: Docker & Tools installieren
        run: |
          sudo apt-get update
          sudo apt-get install -y docker.io jq

      - name: Penpot Full-Stack (via Docker Compose) aus lokalem Ordner starten
        run: |
          cd penpot
          docker compose -f docker/docker-compose.demo.yml up -d
          cd ..
      
      - name: ngrok installieren
        run: |
          curl -s https://bin.equinox.io/c/4VmDzA7iaHb/ngrok-stable-linux-amd64.zip -o ngrok.zip
          unzip ngrok.zip
          sudo mv ngrok /usr/local/bin

      - name: ngrok Tunnel öffnen (Penpot-Port: 9001)
        env:
          NGROK_AUTHTOKEN: ${{ secrets.NGROK_AUTHTOKEN }}
        run: |
          ngrok config add-authtoken "$NGROK_AUTHTOKEN"
          nohup ngrok http 9001 > /dev/null &
          sleep 15
          curl -s http://localhost:4040/api/tunnels | jq -r '.tunnels[0].public_url' > penpot_url.txt
          echo "Penpot-URL:"
          cat penpot_url.txt

      - name: Penpot-URL im Summary anzeigen
        run: |
          echo "## Penpot-Link (für die gewählte Dauer gültig):" >> $GITHUB_STEP_SUMMARY
          cat penpot_url.txt >> $GITHUB_STEP_SUMMARY

      - name: Instanz so lange laufen lassen wie gewünscht
        run: |
          echo "Penpot läuft jetzt für ${{ github.event.inputs.max_runtime }} Sekunden..."
          sleep ${{ github.event.inputs.max_runtime }}
EOF

cat > README.md <<'EOF'
# Penpot Temporär mit GitHub Actions & ngrok (flexible Laufzeit)

Mit diesem Projekt kannst du Penpot per “Run workflow” in GitHub Actions für eine frei wählbare Zeitspanne (bis zu 6 Stunden) temporär nutzen.

## Voraussetzungen

- Kostenloser [ngrok-Account](https://ngrok.com/) (Personal Auth Token → als Secret anlegen: `NGROK_AUTHTOKEN`)
- Docker/Actions Support im eigenen GitHub-Repo

## Start

1. **Dieses Repo auf GitHub hochladen** (alle Dateien aus diesem Verzeichnis).
2. **Secret `NGROK_AUTHTOKEN` anlegen:**  
   Gehe zu „Settings“ → „Secrets and variables“ → „Actions“ → „New repository secret“, Name: `NGROK_AUTHTOKEN`, Wert: *[dein Token]*.
3. **Unter “Actions” → “Penpot temporär” den Workflow per „Run workflow“ starten.**
   - Vor dem Start kannst du im Dialogfeld die gewünschte Laufzeit in Sekunden bei „max_runtime“ angeben (z. B. **4800** für 80 Minuten).
   - Lässt du das Feld leer, läuft die Instanz **1 Stunde** (3600 Sekunden).
   - Maximal sind (auf GitHub-hosted runners) **6 Stunden** (21600 Sekunden) möglich – dann erzwingt GitHub ein Ende.
4. **Im Log & in der Workflow-Summary erscheint nach ~30 Sekunden der individuelle ngrok-Link**; diesen im Browser aufrufen.

---

## Optionen zur Laufzeit

**Die Laufzeit ist frei wählbar!**  
Im Startdialog des Workflows gilt für „max_runtime“:

| Zeit        | Sekundenwert |
|-------------|:------------|
| 30 Minuten  | 1800         |
| 1 Stunde    | 3600         |
| 90 Minuten  | 5400         |
| 3 Stunden   | 10800        |
| 6 Stunden   | 21600        |

*Wichtig:* Nach Ablauf oder Beenden des Actions-Jobs wird Penpot abgeschaltet.

---

## Hinweise

- Die Instanz lebt maximal bis zum Ende der gewählten Zeit (danach wird alles gelöscht).
- Alles, was du in Penpot anlegst, **geht beim Beenden verloren** – exportiere Designs rechtzeitig!
- Für einfache Tests eignet sich das Setup prima. Für dauerhaftes Hosting nutze die Anbieter aus dem GitHub Student Pack.

## Troubleshooting

- **Fehler beim ngrok-Link:** Prüfe, dass dein Token gültig ist und als Secret „NGROK_AUTHTOKEN“ vorliegt.
- **Workflows laufen nicht?**: Stelle sicher, dass GitHub Actions im Repo aktiv ist und du die Rechtestufe hast.
EOF

echo ""
echo "== Schritt 4: Git add, commit, push ..."

git add .
git commit -m "Penpot-App eingebettet, temporärer Hosting-Workflow und Anleitung hinzugefügt"
git push

echo ""
echo "== FERTIG! ==> NGROK_AUTHTOKEN ins Repo als Secret eintragen und Workflow im Actions-Tab starten!"