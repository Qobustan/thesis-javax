#!/bin/bash
set -euo pipefail

# generate_protobuf.sh - Protocol Buffer Compilation Script
# Version: 1.0.0
# Description: Generate Java classes from Protocol Buffer definitions
# Requirements: protoc (Protocol Buffer compiler)

SCRIPT_VERSION="1.0.0"
SCRIPT_NAME="generate_protobuf.sh - Protocol Buffer Compilation Script"

# Generates Java classes from all proto files found in "/spec" and puts them in the appropriate
# src folder. This script requires protoc to be installed, see here:
# https://developers.google.com/protocol-buffers/docs/downloads

# Usage: ./generate_protobuf.sh [--help] [--version] [--verbose]
#   --help      Show this help message
#   --version   Show version information and exit
#   --verbose   Enable verbose output

# Parse command line arguments
VERBOSE=0

show_version() {
    echo "$SCRIPT_NAME"
    echo "Version: $SCRIPT_VERSION"
    exit 0
}

show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Generate Java classes from Protocol Buffer definitions."
    echo ""
    echo "Options:"
    echo "  --help      Show this help message and exit"
    echo "  --version   Show version information and exit"
    echo "  --verbose   Enable verbose output"
    echo ""
    echo "Requirements:"
    echo "  - protoc (Protocol Buffer compiler)"
    echo ""
    echo "This script will compile all .proto files from:"
    echo "  common/protocols/src/main/proto/"
    echo ""
    echo "Output will be placed in:"
    echo "  common/protocols/src/main/java/"
    echo ""
    echo "Exit Status:"
    echo "  0  Success"
    echo "  1  protoc not found or compilation failure"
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
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Check if protoc is available
if ! command -v protoc >/dev/null 2>&1; then
    echo "Error: protoc is not installed or not in PATH"
    echo "Please install Protocol Buffer compiler and try again."
    echo "See: https://developers.google.com/protocol-buffers/docs/downloads"
    exit 1
fi

if [ "$VERBOSE" -eq 1 ]; then
    echo "protoc version: $(protoc --version)"
fi

pushd "$(dirname "${BASH_SOURCE[0]}")" > /dev/null || exit

if [ "$VERBOSE" -eq 1 ]; then
    echo "Changing to proto directory..."
fi

cd ../common/protocols/src/main/proto || exit

if [ "$VERBOSE" -eq 1 ]; then
    echo "Compiling proto files from: $(pwd)"
    echo "Proto files found:"
    ls -1 *.proto 2>/dev/null || echo "  (no .proto files found)"
fi

protoc --java_out=../java --proto_path=. *.proto

if [ "$VERBOSE" -eq 1 ]; then
    echo "Compilation complete. Output written to: $(cd ../java && pwd)"
fi

popd > /dev/null || exit

echo "Protocol Buffer compilation completed successfully."
