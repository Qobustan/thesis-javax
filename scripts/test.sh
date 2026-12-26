#!/bin/bash
set -euo pipefail

# test.sh - Test Runner Script
# Version: 1.0.0
# Description: Run unit tests, integration tests, or coverage reports

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="test.sh - Test Runner Script"

# Test runner script with various options
# Runs unit tests, integration tests, or all tests

# Usage: ./test.sh [--help] [--version] [--unit] [--integration] [--coverage] [--verbose]
#   --help           Show this help message
#   --version        Show version information and exit
#   --unit           Run only unit tests
#   --integration    Run only integration tests
#   --coverage       Run tests with coverage report (pitest)
#   --verbose        Show verbose test output

# Parse command line arguments
TEST_TYPE="all"
COVERAGE=false
VERBOSE=false

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Run tests for the Spring Boot application."
    echo ""
    echo "Options:"
    echo "  --help           Show this help message and exit"
    echo "  --version        Show version information and exit"
    echo "  --unit           Run only unit tests"
    echo "  --integration    Run only integration tests"
    echo "  --coverage       Run tests with coverage report (pitest)"
    echo "  --verbose        Show verbose test output"
    echo ""
    echo "Examples:"
    echo "  $0                  # Run all tests"
    echo "  $0 --unit          # Run only unit tests"
    echo "  $0 --coverage      # Run tests with coverage"
    echo ""
    echo "Exit Status:"
    echo "  0  All tests passed"
    echo "  1  Test failures"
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
        --unit)
            TEST_TYPE="unit"
            shift
            ;;
        --integration)
            TEST_TYPE="integration"
            shift
            ;;
        --coverage)
            COVERAGE=true
            shift
            ;;
        --verbose)
            VERBOSE=true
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

if [ "$COVERAGE" = true ]; then
    echo "Running tests with coverage report..."
    ./gradlew pitest
    echo ""
    echo "Coverage report available at: build/reports/pitest/index.html"
else
    echo "Running $TEST_TYPE tests..."
    
    TEST_CMD="./gradlew test"
    
    # Note: JUnit 5 doesn't have built-in support for filtering unit vs integration tests
    # This requires proper test organization with tags or separate source sets
    # For now, we run all tests but log what was requested
    if [ "$TEST_TYPE" != "all" ]; then
        echo "Note: Test filtering requires proper JUnit tags or source sets configuration"
        echo "Running all tests for now..."
    fi
    
    if [ "$VERBOSE" = true ]; then
        $TEST_CMD --info
    else
        $TEST_CMD
    fi
    
    echo ""
    echo "Test report available at: build/reports/tests/test/index.html"
fi
