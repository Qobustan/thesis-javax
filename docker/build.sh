#!/bin/bash
# Build script for Docker deployment

set -e

echo "Building WAR file with Gradle..."
cd "$(dirname "$0")/.."
./gradlew clean bootWar --no-daemon

echo ""
echo "WAR file built successfully!"
echo "Now you can run: docker compose -f docker/docker-compose.yaml up"
