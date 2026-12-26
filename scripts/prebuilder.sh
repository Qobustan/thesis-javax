#!/bin/bash
set -euo pipefail

# prebuilder.sh - Frontend Asset Build Script
# Version: 1.0.0
# Description: Build frontend assets (SCSS, JavaScript, CSS minification)
# Requirements: Node.js, npm, npx

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="prebuilder.sh - Frontend Asset Build Script"

# Prebuilder script for frontend assets
# Compiles SCSS, minifies JavaScript and CSS, runs linters, and copies static files

# Usage: ./prebuilder.sh [--help] [--version] [--verbose] [--skip-lint] [--clean]
#   --help       Show this help message
#   --version    Show version information and exit
#   --verbose    Enable verbose output
#   --skip-lint  Skip linting step
#   --clean      Clean dist directory before building

# Parse command line arguments
VERBOSE=0
SKIP_LINT=0
CLEAN=0

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Build frontend assets: compile SCSS, minify JS/CSS, run linters."
    echo ""
    echo "Options:"
    echo "  --help       Show this help message and exit"
    echo "  --version    Show version information and exit"
    echo "  --verbose    Enable verbose output"
    echo "  --skip-lint  Skip the linting step"
    echo "  --clean      Clean dist directory before building"
    echo ""
    echo "Requirements:"
    echo "  - Node.js and npm"
    echo "  - npx (comes with npm)"
    echo "  - Dependencies listed in package.json"
    echo ""
    echo "Steps performed:"
    echo "  1. Compile SCSS to CSS"
    echo "  2. Minify JavaScript files"
    echo "  3. Minify CSS files"
    echo "  4. Run linters (optional)"
    echo "  5. Copy static files"
    echo ""
    echo "Exit Status:"
    echo "  0  Success (even with lint warnings)"
    echo "  1  Missing dependencies or build failure"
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
        --verbose)
            VERBOSE=1
            shift
            ;;
        --skip-lint)
            SKIP_LINT=1
            shift
            ;;
        --clean)
            CLEAN=1
            shift
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Check dependencies
echo "Checking dependencies..."
missing_deps=()
for cmd in node npm npx; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        missing_deps+=("$cmd")
    fi
done

if [ ${#missing_deps[@]} -gt 0 ]; then
    echo "Error: Missing required dependencies: ${missing_deps[*]}"
    echo "Please install Node.js and npm, then try again."
    exit 1
fi

if [ "$VERBOSE" -eq 1 ]; then
    echo "Node version: $(node --version)"
    echo "npm version: $(npm --version)"
fi

# Clean dist directory if requested
if [ "$CLEAN" -eq 1 ]; then
    echo "🧹 Cleaning dist directory..."
    rm -rf dist
    if [ "$VERBOSE" -eq 1 ]; then
        echo "Removed dist directory"
    fi
fi

echo "🛠️ Starte Build-Prozess..."

# 1. SCSS zu CSS kompilieren
echo "Kompiliere SCSS..."
npx sass src/styles/:dist/styles/ --no-source-map

# 2. JavaScript minifizieren
echo "Minifiziere JavaScript..."
mkdir -p dist/js
for file in src/js/*.js; do
  npx terser "$file" -o "dist/js/$(basename "$file" .js).min.js"
done

# 3. CSS minifizieren
echo "Minifiziere CSS..."
for file in dist/styles/*.css; do
  npx cleancss -o "${file%.css}.min.css" "$file"
done

# 4. Linting (optional, siehe unten)
if [ "$SKIP_LINT" -eq 0 ]; then
    echo "Führe Linting durch..."
    LINT_FAILED=0
    
    if [ "$VERBOSE" -eq 1 ]; then
        npx eslint src/js/ || LINT_FAILED=1
        npx stylelint "src/styles/**/*.scss" || LINT_FAILED=1
    else
        if ! npx eslint src/js/ 2>&1; then
            echo "⚠️  ESLint found issues"
            LINT_FAILED=1
        fi
        if ! npx stylelint "src/styles/**/*.scss" 2>&1; then
            echo "⚠️  Stylelint found issues"
            LINT_FAILED=1
        fi
    fi
    
    if [ "$LINT_FAILED" -eq 1 ]; then
        echo "⚠️  Linting found issues, but continuing with build"
    fi
else
    echo "⏭️  Skipping linting step (--skip-lint flag set)"
fi

# 5. Kopieren Sie restliche statische Dateien
echo "Kopiere statische Dateien..."
if [ -d "src/static/" ]; then
    cp -r src/static/ dist/static/
    if [ "$VERBOSE" -eq 1 ]; then
        echo "Copied src/static/ to dist/static/"
    fi
else
    if [ "$VERBOSE" -eq 1 ]; then
        echo "No src/static/ directory found, skipping"
    fi
fi

if [ -f "src/index.html" ]; then
    cp src/index.html dist/index.html
    if [ "$VERBOSE" -eq 1 ]; then
        echo "Copied src/index.html to dist/index.html"
    fi
else
    if [ "$VERBOSE" -eq 1 ]; then
        echo "No src/index.html found, skipping"
    fi
fi

echo "✅ Build erfolgreich abgeschlossen!"
