#!/bin/bash
set -euo pipefail

# dev.sh - Development Server Script
# Version: 1.0.0
# Description: Start the Spring Boot application in development mode with hot reload

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="dev.sh - Development Server Script"

# Development server startup script
# Starts the Spring Boot application in development mode

# Usage: ./dev.sh [--help] [--version] [--port PORT] [--profile PROFILE]
#   --help           Show this help message
#   --version        Show version information
#   --port PORT      Server port (default: 8080)
#   --profile PROFILE Spring profile (default: dev)

# Parse command line arguments
PORT=8080
PROFILE="dev"

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Start the Spring Boot application in development mode."
    echo ""
    echo "Options:"
    echo "  --help           Show this help message and exit"
    echo "  --version        Show version information and exit"
    echo "  --port PORT      Server port (default: 8080)"
    echo "  --profile PROFILE Spring profile (default: dev)"
    echo ""
    echo "This script will:"
    echo "  1. Start the Spring Boot application with bootRun"
    echo "  2. Enable Spring DevTools for hot reload"
    echo "  3. Use the specified profile and port"
    echo ""
    echo "Exit Status:"
    echo "  0  Server stopped cleanly"
    echo "  1  Server startup failure"
    echo "  2  Invalid arguments"
    exit 0
}

while [[ $# -gt 0 ]]; do
    case $1 in
        --help|-h)
            show_help
            ;;
        --version|-v)
            show_version
            ;;
        --port)
            PORT="$2"
            shift 2
            ;;
        --profile)
            PROFILE="$2"
            shift 2
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Get script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

echo "Starting development server..."
echo "Port: $PORT"
echo "Profile: $PROFILE"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""

./gradlew bootRun -Pspring.profiles.active="$PROFILE" -Pserver.port="$PORT"
