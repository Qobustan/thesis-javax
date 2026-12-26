# SpotBugs Integration

SpotBugs ist in dieses Projekt integriert und kann verwendet werden, um statische Code-Analyse durchzuführen.

## Was ist SpotBugs?

SpotBugs ist der Nachfolger von FindBugs und ein statisches Analysetool für Java-Code. Es sucht nach häufigen Fehlern und Problemen in Java-Programmen.

## Verwendung

### SpotBugs ausführen

```bash
# Analysiere den main-Code
./gradlew spotbugsMain

# Analysiere den test-Code
./gradlew spotbugsTest

# Beide ausführen
./gradlew spotbugs
```

### Berichte anzeigen

Nach der Ausführung von SpotBugs werden Berichte generiert:

- **HTML-Bericht**: `build/reports/spotbugs/main.html`
- **XML-Bericht**: `build/reports/spotbugs/main.xml`

Öffnen Sie den HTML-Bericht in einem Browser, um die Ergebnisse anzuzeigen.

## Konfiguration

Die SpotBugs-Konfiguration befindet sich in:

- `build.gradle` - Hauptkonfiguration
- `config/spotbugs/spotbugs-include.xml` - Filter für einzuschließende Klassen
- `config/spotbugs/spotbugs-exclude.xml` - Filter für auszuschließende Klassen

### Aktuelle Einstellungen

- **Effort**: `max` - Maximaler Analyseaufwand
- **Report Level**: `medium` - Mittleres Schwellenwert-Level für Berichte
- **Ignore Failures**: `true` - Build schlägt nicht bei Fehlern fehl

### Filter anpassen

Sie können die Filter in den XML-Dateien anpassen:

**spotbugs-include.xml**: Definiert, welche Pakete analysiert werden sollen.
```xml
<Match>
  <Package name="~de\.hhu\.javax\..*" />
</Match>
```

**spotbugs-exclude.xml**: Definiert, welche Klassen oder Pakete ausgeschlossen werden sollen.
```xml
<Match>
  <Class name="~.*\.generated\..*" />
</Match>
```

## Integration in den Build-Prozess

SpotBugs ist in den `check`-Task integriert:

```bash
./gradlew check
```

Dies führt alle Qualitätsprüfungen einschließlich SpotBugs aus.

## Bekannte Einschränkungen

**Java 25 Kompatibilität**: Die aktuelle Version von SpotBugs (4.8.6) hat eingeschränkte Unterstützung für Java 25 Bytecode (Class File Major Version 69). Dies kann dazu führen, dass einige Klassen nicht analysiert werden können. SpotBugs wird die Analyse jedoch auf die Klassen beschränken, die es lesen kann, und der Build wird nicht fehlschlagen (`ignoreFailures = true`).

### Mögliche Lösungen

1. Warten Sie auf eine neuere Version von SpotBugs mit vollständiger Java 25 Unterstützung
2. Kompilieren Sie den Code mit einem früheren Java-Target (z.B. Java 21), wenn vollständige SpotBugs-Analyse erforderlich ist

## Weitere Informationen

- [SpotBugs Offizielle Dokumentation](https://spotbugs.github.io/)
- [SpotBugs Gradle Plugin](https://plugins.gradle.org/plugin/com.github.spotbugs)
