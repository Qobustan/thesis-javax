#!/bin/bash
set -euo pipefail

# setup.sh - Application Setup and Deployment Script
# Version: 1.0.0
# Description: Setup and deploy the application to Tomcat
# Requirements: Root privileges, Maven, Tomcat 9

#####
# This script will setup this project.
# Run ./setup.sh to run this project.
#####

# Usage: ./setup.sh [--help] [--verbose] [--skip-tests]
#   --help        Show this help message
#   --verbose     Enable verbose output
#   --skip-tests  Skip the Maven test phase

# Parse command line arguments
VERBOSE=0
SKIP_TESTS=0

show_help() {
    echo "Usage: $0 [OPTIONS] [APP_CONTEXT]"
    echo ""
    echo "Setup and deploy this project to Tomcat."
    echo ""
    echo "Options:"
    echo "  --help        Show this help message and exit"
    echo "  --verbose     Enable verbose output"
    echo "  --skip-tests  Skip the Maven test phase"
    echo ""
    echo "Arguments:"
    echo "  APP_CONTEXT   Application context path (default: 'app')"
    echo "                You will be prompted if not provided"
    echo ""
    echo "Requirements:"
    echo "  - Root privileges (run with sudo)"
    echo "  - Maven"
    echo "  - Tomcat 9"
    echo ""
    echo "This script will:"
    echo "  1. Update apt repositories"
    echo "  2. Install Maven and Tomcat 9"
    echo "  3. Run Maven tests and build"
    echo "  4. Deploy WAR file to Tomcat"
    exit 0
}

APP_CONTEXT=""

while [[ $# -gt 0 ]]; do
    case $1 in
        --help|-h)
            show_help
            ;;
        --verbose|-v)
            VERBOSE=1
            export VERBOSE
            shift
            ;;
        --skip-tests)
            SKIP_TESTS=1
            shift
            ;;
        *)
            # Assume it's the APP_CONTEXT
            if [ -z "$APP_CONTEXT" ]; then
                APP_CONTEXT="$1"
                shift
            else
                echo "Unknown option: $1"
                echo "Use --help for usage information"
                exit 1
            fi
            ;;
    esac
done

# Include files. 
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
. "${SCRIPT_DIR}/scripts/utils.sh"
. "${SCRIPT_DIR}/scripts/variables.sh"


function clean_up(){
    log "Cleaning up..."
    if rm -rf ./target
    then
        echo -e "${GREEN}clean up successful.${NOCOLOR}"
    else
        echo -e "${RED}not able to do clean up.${NOCOLOR}"
    fi
}

trap "clean_up;exit 2" 2 INT TERM

showBanner scripts/banner.txt

# Check for root privileges
if [[ $UID != 0 ]]
then
    print_exit 1 "user is not a root user. Please run with sudo."
fi

# Get application context
if [ -z "$APP_CONTEXT" ]; then
    read -p "please enter access path (default: app): " APP_CONTEXT
    APP_CONTEXT=${APP_CONTEXT:-app}
else
    log "Using provided APP_CONTEXT: $APP_CONTEXT"
fi

log "Application will be deployed to: http://{IPADDRESS}/${APP_CONTEXT}"

# Check dependencies
log "Checking system dependencies..."

log "Updating apt repositories..."
apt-get update > /dev/null &
last_command_pid=$!
showProgress ${last_command_pid}

wait ${last_command_pid} || print_exit 1 "not able to update the repository."

log "Installing required packages..."
installPackage maven
installPackage tomcat9

# Run Maven build
if [ "$SKIP_TESTS" -eq 0 ]; then
    log "Running Maven tests..."
    mavenTarget test
else
    log "Skipping Maven tests (--skip-tests flag set)"
fi

log "Building Maven package..."
mavenTarget package

# Deploy the application
log "Deploying application to Tomcat..."
if cp -rf target/hello-world-0.0.1-SNAPSHOT.war /var/lib/tomcat9/webapps/${APP_CONTEXT}.war
then
    echo ""
    echo -e "${GREEN}✅ Application deployed successfully!${NOCOLOR}"
    echo -e "${GREEN}   Access it at: http://{IPADDRESS}/${APP_CONTEXT}${NOCOLOR}"
    echo ""
else
    print_exit 1 "not able to Deploy the application."
fi

# Clean Up code
log "Performing cleanup..."
clean_up

log "Setup completed successfully!"
exit 0
