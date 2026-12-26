#!/bin/bash
set -euo pipefail

# lint.sh - Code Linting and Formatting Script
# Version: 1.0.0
# Description: Format and lint code using Spotless

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="lint.sh - Code Linting and Formatting Script"

# Code formatting and linting script
# Formats code using Spotless and checks for issues

# Usage: ./lint.sh [--help] [--version] [--fix] [--check]
#   --help   Show this help message
#   --version   Show version information and exit
#   --fix    Apply formatting fixes automatically
#   --check  Only check formatting without fixing

# Parse command line arguments
MODE="fix"

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Format and lint code using Spotless."
    echo ""
    echo "Options:"
    echo "  --help      Show this help message and exit"
    echo "  --version   Show version information and exit"
    echo "  --fix       Apply formatting fixes automatically (default)"
    echo "  --check     Only check formatting without fixing"
    echo ""
    echo "This script formats:"
    echo "  - Java files (Google Java Format)"
    echo "  - Gradle files"
    echo "  - XML files"
    echo ""
    echo "Exit Status:"
    echo "  0  Success (code formatted or check passed)"
    echo "  1  Formatting check failed (--check mode)"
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
        --fix)
            MODE="fix"
            shift
            ;;
        --check)
            MODE="check"
            shift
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

if [ "$MODE" = "fix" ]; then
    echo "Applying code formatting..."
    ./gradlew spotlessApply
    echo ""
    echo "Code formatting applied successfully!"
else
    echo "Checking code formatting..."
    ./gradlew spotlessCheck
    echo ""
    echo "Code formatting check completed!"
fi
