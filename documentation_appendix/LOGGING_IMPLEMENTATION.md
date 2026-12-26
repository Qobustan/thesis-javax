# Method Logging Implementation

## Übersicht (Overview)

Dieses Projekt verfügt jetzt über ein Method-Logging-System, das durch eine globale unveränderliche boolesche Variable gesteuert wird.

This project now has a method logging system controlled by a global immutable boolean variable.

## Implementierung (Implementation)

### Hauptklasse: GameOfAdvistorsApplication.java

```java
@SuppressWarnings("all")
public static final boolean LOGGER_OUTPUT_IS_WANTED = true;
```

- **Global**: `public static` - von überall im Projekt zugänglich
- **Unveränderlich**: `final` - kann nach der Initialisierung nicht geändert werden
- **Standard**: `true` - Logging ist standardmäßig **aktiviert**

### Logging-Komponente: LoggingAspect.java

Das LoggingAspect verwendet AspectJ, um alle Methodenaufrufe im Projekt zu überwachen:

```java
@Aspect
@Component
public class LoggingAspect {
    @Around("inAppPackage() && excludeFrameworkAndContainers()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        // Prüft die boolesche Variable
        if (!GameOfAdvistorsApplication.LOGGER_OUTPUT_IS_WANTED) {
            return pjp.proceed();
        }
        // ... Logging-Code ...
    }
}
```

## Verwendung (Usage)

### Logging deaktivieren (Disable Logging)

Um das Logging zu deaktivieren, ändern Sie die Variable in `GameOfAdvistorsApplication.java`:

```java
public static final boolean LOGGER_OUTPUT_IS_WANTED = false;
```

Dann kompilieren Sie das Projekt neu:

```bash
./gradlew compileJava
```

### Logging-Ausgabe (Logging Output)

Wenn aktiviert, gibt jede Methode beim Aufruf folgende Informationen aus:

```
2026-02-06T21:00:00.123Z TID=1 CALL de.hhu.javax.gameofadvistors.MyClass.myMethod()
2026-02-06T21:00:00.124Z TID=1 RETURN de.hhu.javax.gameofadvistors.MyClass.myMethod() -> result
```

Die Ausgabe enthält:
- **Zeitstempel** (Timestamp)
- **Thread-ID** (TID)
- **Methodenname** (Method name)
- **Klassenname** (Class name)
- **Rückgabewert** (Return value)
- **Einrückung** für verschachtelte Aufrufe (Indentation for nested calls)

### Beispiel (Example)

Mit `LOGGER_OUTPUT_IS_WANTED = true` (Standard / Default):
```
2026-02-06T21:00:00.123Z TID=1 CALL de.hhu.javax.gameofadvistors.service.StudentService.findAll()
2026-02-06T21:00:00.124Z TID=1   CALL de.hhu.javax.gameofadvistors.repository.StudentRepository.findAll()
2026-02-06T21:00:00.125Z TID=1   RETURN de.hhu.javax.gameofadvistors.repository.StudentRepository.findAll() -> [Student@123, Student@456]
2026-02-06T21:00:00.126Z TID=1 RETURN de.hhu.javax.gameofadvistors.service.StudentService.findAll() -> [Student@123, Student@456]
```

Mit `LOGGER_OUTPUT_IS_WANTED = false`:
```
// Keine Ausgabe (No output)
```

Mit `LOGGER_OUTPUT_IS_WANTED = true`:
```
2026-02-06T21:00:00.123Z TID=1 CALL de.hhu.javax.gameofadvistors.service.StudentService.findAll()
2026-02-06T21:00:00.124Z TID=1   CALL de.hhu.javax.gameofadvistors.repository.StudentRepository.findAll()
2026-02-06T21:00:00.125Z TID=1   RETURN de.hhu.javax.gameofadvistors.repository.StudentRepository.findAll() -> [Student@123, Student@456]
2026-02-06T21:00:00.126Z TID=1 RETURN de.hhu.javax.gameofadvistors.service.StudentService.findAll() -> [Student@123, Student@456]
```

## Technische Details (Technical Details)

### Ausschlüsse (Exclusions)

Das Logging-Aspect überwacht **alle** Methoden in **allen** Paketen des Projekts, außer:
- Spring Framework Interna
- Servlet-API
- Container/Server-Klassen
- Das LoggingAspect-Paket selbst (zur Vermeidung von Endlosschleifen)

**Wichtig**: Alle Anwendungsklassen werden geloggt, einschließlich:
- Konfigurationsklassen (`@Configuration`)
- Service-Klassen
- Controller
- Repository-Klassen
- Domain-Modelle
- Utility-Klassen

### Performance

- **Aktiviert** (`true`, Standard): Alle Methodenaufrufe werden geloggt (kann viel Output erzeugen)
- **Deaktiviert** (`false`): Minimaler Overhead (nur ein Boolean-Check pro Methode)

## Tests

Siehe `LoggingAspectManualTest.java` für eine Demonstration der Funktionalität.

## Hinweise (Notes)

Da die Variable `final` ist (unveränderlich), muss das Projekt neu kompiliert werden, um die Logging-Einstellung zu ändern. Dies entspricht der Anforderung einer "unveränderlichen" booleschen Variable.

**Standardmäßig ist das Logging aktiviert**, sodass jede Methode ihren Namen auf der Konsole ausgibt, wenn sie aufgerufen wird.
