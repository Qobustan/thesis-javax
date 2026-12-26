# Security Policy

## Anwendungsbereich und Zweck

Diese Sicherheitsrichtlinie gilt für das Repository hhu-propra2-ws25/thesis-javax
Das Dokument beschreibt unseren Umgang mit Sicherheit, unterstützte Branches, Abhängigkeitsmanagement und das Verfahren zur Meldung von Schwachstellen

## Projektkontext

Dieses Repository enthält
- Quellcode in Java, Rust (Skripte, fehlgeschlagener Versuch) und Web Assets in SCSS, CSS, HTML und JavaScript
- Build und Test Skripte
- CI CD Workflows für GitHub Actions
- Dokumentation und Hilfsdateien

Schwerpunkt der Sicherheitsbetrachtung liegt auf
- Lieferkettensicherheit für GitHub Actions und Abhängigkeiten
- Integrität und Reproduzierbarkeit von Builds
- Sichere Handhabung von Beiträgen
- Schutz von Geheimnissen und Repository Infrastruktur

## Unterstützte Branches und Versionen

Das Repository wird in kontinuierlicher Entwicklung auf dem main Branch gepflegt. Sicherheitsupdates und Patches gelten für

| Branch Version | Status | Hinweise |
| -------------- | ------ | -------- |
| main | ✅ | aktiv gepflegt |
| feature branches | ⚠️ | temporär, werden gemerged oder gelöscht |
| archivierte branches | ❌ | historisch, nicht gepflegt |

## Sicherheitsüberlegungen

### LaTeX Hinweis
Das Repo enthält keine primären LaTeX Artefakte. Falls LaTeX Dateien ergänzt werden, gelten die üblichen Vorsichtsmaßnahmen gegenüber Shell escapes

### Build und Laufzeit für Java und Rust
Risiko
- Unsichere Abhängigkeiten können Angriffsvektoren bieten
- Unsichere Konfigurationen können verhindert, dass Secrets geschützt bleiben

Gegenmaßnahmen
- Builds und Tests laufen in isolierten CI Umgebungen
- Containerisierung für reproduzierbare Builds bevorzugen
- Abhängigkeiten explizit versionieren und regelmäßig prüfen
- Sicherheitsrelevante Konfigurationen in Secrets speichern, nicht im Code

### Web Assets und Frontend
Risiko
- XSS und Injections durch unbemerkte Änderungen in HTML, CSS, JS

Gegenmaßnahmen
- Linting und automatisierte Tests für Frontend Dateien
- Content Security Policy in Deployments prüfen
- Keine harten Codedaten wie API Keys im Frontend speichern

### GitHub Actions und CI CD
Risiko
- Kompromittierte Actions oder Workflows können Supply Chain Angriffe ermöglichen

Gegenmaßnahmen
- Actions auf Commit SHAs oder festen Versionen pinnen wenn möglich
- Minimale Berechtigungen für Workflows setzen
- Dependabot für Actions und Abhängigkeiten aktivieren
- Artefakte und Logs mit Zugriffsbeschränkungen versehen

Gute Beispiele für Actions Verwendung
- gepinnt auf Commit SHA oder Versions-Tag
- keine Verwendungen von branches wie main als Pin

### Abhängigkeitsmanagement
Aktuelle Abhängigkeiten
- Java Bibliotheken (Maven oder Gradle)
- Rust Crates
- Node Tooling falls vorhanden
- Docker Basis Images

Sicherheitsmaßnahmen
- Dependabot oder vergleichbare Tools aktivieren
- Offizielle und bekannte Basis Images verwenden
- Sicherheitsupdates zeitnah prüfen und anwenden
- Verifizierte Signaturen bei wichtigen Artefakten prüfen sofern möglich

### Geheimnisse und Zugangsdaten
- Keine Secrets im Versionskontrollsystem commiten
- GitHub Secrets für CI verwenden
- Zugriff auf Secrets einschränken und rotieren bei Bedarf

### Code Review und Qualitätssicherung
- Alle Beiträge über Pull Requests
- Automatisierte Prüfungen vor Merge
- Code Review verpflichtend für main Branch via Branch Protection

## Meldung von Schwachstellen

Wir nehmen Sicherheitsmeldungen ernst. Bitte nicht öffentliche Issues oder PRs verwenden zur Meldung

Wie melden
- bevorzugt GitHub Security Advisory falls verfügbar
- alternativ sichere E Mail an den Projektkontakt (Kontaktangaben bitte im README ergänzen)
- bei sehr sensiblen Daten PGP verschlüsselt melden

Was angeben
- betroffene Komponente oder Dateipfad
- Commit SHA oder Branch
- kurze Beschreibung der Schwachstelle
- Reproduktionsschritte oder Proof of Concept
- erwarteter Einfluss
- Umgebung (OS, Java Version, Rust Toolchain, Build Tools)
- Wunsch zur Anerkennung oder anonymität

Vermeide in ersten Meldungen vollständige Exploitdetails in öffentlichen Kanälen

Antwortzeiten und Prozess
- Empfangsbestätigung innerhalb von 72 Stunden
- erste Triage Rückmeldung innerhalb von 7 Tagen
- Statusupdates wöchentlich bis zur Lösung
- Zielzeiten für Behebung nach Schweregrad
  - kritisch innerhalb 7 Tagen
  - hoch innerhalb 14 Tagen
  - mittel innerhalb 30 Tagen
  - gering innerhalb 60 Tagen

Bei bestätigten Lücken koordinieren wir Offenlegung und bieten auf Wunsch Unterstützung bei CVE Anfragen

## Erwartungen an Beitrager

Beim Beitrag
- keine Shell escapes in Buildskripten verwenden
- keine harten Secrets committen
- Abhängigkeiten pinnen und begründen
- Tests und Lints lokal ausführen vor PR
- Security relevante Änderungen im PR deutlich beschreiben

Bei GitHub Actions
- offiziellen oder vertrauenswürdigen Actions den Vorzug geben
- Versionen pinnen, Berechtigungen einschränken
- Quellcode von Drittanbieter Actions prüfen wenn möglich

Beim lokalen Bauen
- Docker für Isolation verwenden wenn möglich
- saubere Builds und Aufräumen temporärer Artefakte
- Tools aktuell halten

## Sicherheitsupdates und Ankündigungen

Sicherheitsrelevante Änderungen werden kommuniziert über
- GitHub Security Advisories für bestätigte Lücken
- Release Notes bei relevanten Releases
- Pull Request Beschreibungen bei Abhängigkeitsupdates
- Commit Nachrichten markiert mit [security] wenn relevant

## Zusätzliche Ressourcen
- GitHub Security Best Practices
- Dependabot Dokumentation
- Repository README für Projekt spezifische Hinweise

## Kontakt
Für Sicherheitsfragen die keine Schwachstelle darstellen
- GitHub Discussions öffnen
- Repository Maintainer kontaktieren über GitHub Profil
- Hinweise und Kontaktangaben ergänzen wir im README

---

Letzte Aktualisierung 2026-02-04  
Version 1.0
