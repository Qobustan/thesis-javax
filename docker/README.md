# Docker Setup für Game of Advistors

## Übersicht

Diese Anwendung kann mit Docker Compose ausgeführt werden, wobei die Datei-Uploads in einem separaten, persistenten Volume gespeichert werden.

## Voraussetzungen

- Docker und Docker Compose installiert

## Build-Prozess

Das Docker-Image wird automatisch beim Start gebaut – ein separater Gradle-Build ist nicht notwendig.

### Docker Container starten

```bash
cd docker
docker compose up -d
```

## Architektur

Die Docker-Umgebung besteht aus zwei Services:

1. **database**: PostgreSQL 15 Datenbank
2. **app**: Spring Boot Anwendung

## Persistente Volumes

### Database Volume
- **Name**: `postgres_data`
- **Zweck**: Speichert alle Datenbankdaten persistent

### Upload Volume
- **Name**: `upload_data`
- **Mount-Punkt im Container**: `/app/uploads`
- **Zweck**: Speichert alle hochgeladenen Dateien persistent außerhalb des Container-Dateisystems

## Konfiguration

### Umgebungsvariablen

Die Datei `.env` enthält die erforderlichen Umgebungsvariablen:

```
POSTGRES_USER=dbuser
POSTGRES_PASSWORD=dbpass
```

### Upload-Verzeichnis

Das Upload-Verzeichnis kann über die Umgebungsvariable `FILE_UPLOAD_DIR` konfiguriert werden:
- **Standard**: `/app/uploads`
- **Konfigurierbar in**: `docker-compose.yaml` oder als Umgebungsvariable

## Verwendung

### Anwendung starten

```bash
cd docker
docker-compose up -d
```

### Anwendung stoppen

```bash
docker-compose down
```

### Volumes löschen (ACHTUNG: Alle Daten gehen verloren!)

```bash
docker-compose down -v
```

### Logs anzeigen

```bash
# Alle Logs
docker-compose logs -f

# Nur App-Logs
docker-compose logs -f app

# Nur Datenbank-Logs
docker-compose logs -f database
```

## Produktion

Für Produktionsumgebungen können Sie das Upload-Volume an ein Host-Verzeichnis binden:

```yaml
volumes:
  - /path/auf/host/uploads:/app/uploads
```

Dies ermöglicht:
- Einfachen Zugriff auf hochgeladene Dateien vom Host
- Backups außerhalb des Containers
- Persistenz über Container-Neuerstarts hinaus

## Ports

- **Anwendung**: 9999 (HTTP)
- **Datenbank**: 9997 (PostgreSQL)

## Netzwerk

Alle Services sind über das `app-network` Bridge-Netzwerk miteinander verbunden.
