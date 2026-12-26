#!/bin/bash
set -euo pipefail

# build.sh - Application Build Script
# Version: 1.0.0
# Description: Build the Spring Boot application with various configuration options

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="build.sh - Application Build Script"

# Build script with various options
# Builds the application with different configurations

# Usage: ./build.sh [--help] [--version] [--clean] [--skip-tests] [--war]
#   --help        Show this help message
#   --version     Show version information
#   --clean       Clean before building
#   --skip-tests  Skip running tests
#   --war         Build WAR file for deployment

# Parse command line arguments
CLEAN=false
SKIP_TESTS=false
BUILD_WAR=false

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Build the Spring Boot application."
    echo ""
    echo "Options:"
    echo "  --help        Show this help message and exit"
    echo "  --version     Show version information and exit"
    echo "  --clean       Clean before building"
    echo "  --skip-tests  Skip running tests"
    echo "  --war         Build WAR file for deployment"
    echo ""
    echo "Examples:"
    echo "  $0                    # Standard build with tests"
    echo "  $0 --clean --skip-tests  # Clean build without tests"
    echo "  $0 --war              # Build deployable WAR file"
    echo ""
    echo "Exit Status:"
    echo "  0  Success"
    echo "  1  Build failure"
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
        --clean)
            CLEAN=true
            shift
            ;;
        --skip-tests)
            SKIP_TESTS=true
            shift
            ;;
        --war)
            BUILD_WAR=true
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

# Clean if requested
if [ "$CLEAN" = true ]; then
    echo "Cleaning build directory..."
    ./gradlew clean
    echo ""
fi

# Build
echo "Building application..."

BUILD_CMD="./gradlew build"

if [ "$SKIP_TESTS" = true ]; then
    BUILD_CMD="$BUILD_CMD -x test"
fi

if [ "$BUILD_WAR" = true ]; then
    BUILD_CMD="./gradlew war"
    if [ "$SKIP_TESTS" = true ]; then
        BUILD_CMD="$BUILD_CMD -x test"
    fi
fi

$BUILD_CMD

echo ""
echo "Build completed successfully!"

if [ "$BUILD_WAR" = true ]; then
    echo "WAR file: build/libs/*.war"
else
    echo "JAR file: build/libs/*.jar"
fi
