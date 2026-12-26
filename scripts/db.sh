#!/bin/bash
set -euo pipefail

# db.sh - Database Management Script
# Version: 1.0.0
# Description: Manage PostgreSQL database via Docker Compose

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="db.sh - Database Management Script"

# Docker database management script
# Starts, stops, and manages PostgreSQL database via Docker Compose

# Usage: ./db.sh [start|stop|restart|logs|clean] [--help] [--version]
#   start    Start the database container
#   stop     Stop the database container
#   restart  Restart the database container
#   logs     Show database logs
#   clean    Stop and remove database container and volumes

# Get script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
DOCKER_DIR="$PROJECT_DIR/docker"

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 {start|stop|restart|logs|clean} [OPTIONS]"
    echo ""
    echo "Manage PostgreSQL database via Docker Compose."
    echo ""
    echo "Commands:"
    echo "  start    Start the database container"
    echo "  stop     Stop the database container"
    echo "  restart  Restart the database container"
    echo "  logs     Show database logs (follow mode)"
    echo "  clean    Stop and remove database container and volumes"
    echo ""
    echo "Options:"
    echo "  --help        Show this help message and exit"
    echo "  --version     Show version information and exit"
    echo ""
    echo "Database connection details:"
    echo "  Host: localhost"
    echo "  Port: 9997"
    echo "  Database: jdbc"
    echo "  User: dbuser (from .env)"
    echo "  Password: dbpass (from .env)"
    echo ""
    echo "Exit Status:"
    echo "  0  Success"
    echo "  1  Operation failed or Docker not available"
    exit 0
}

start_db() {
    echo "Starting PostgreSQL database..."
    cd "$DOCKER_DIR"
    docker compose up -d
    echo ""
    echo "Database started successfully!"
    echo "Connection string: postgresql://localhost:9997/jdbc"
    echo "User: dbuser"
}

stop_db() {
    echo "Stopping PostgreSQL database..."
    cd "$DOCKER_DIR"
    docker compose down
    echo "Database stopped."
}

restart_db() {
    echo "Restarting PostgreSQL database..."
    stop_db
    sleep 2
    start_db
}

show_logs() {
    echo "Showing database logs (Ctrl+C to exit)..."
    cd "$DOCKER_DIR"
    docker compose logs -f
}

clean_db() {
    echo "Cleaning up database (this will remove all data)..."
    read -p "Are you sure? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        cd "$DOCKER_DIR"
        docker compose down -v
        echo "Database cleaned."
    else
        echo "Cancelled."
    fi
}

# Parse command
if [[ $# -eq 0 ]]; then
    show_help
fi

case $1 in
    start)
        start_db
        ;;
    stop)
        stop_db
        ;;
    restart)
        restart_db
        ;;
    logs)
        show_logs
        ;;
    clean)
        clean_db
        ;;
    --help|-h)
        show_help
        ;;
    --version|-v)
        show_version
        ;;
    *)
        echo "Unknown command: $1"
        echo "Use --help for usage information"
        exit 1
        ;;
esac
