#!/bin/bash
set -euo pipefail

# utils.sh - Utility Functions Library for Shell Scripts
# Version: 1.0.0
# Description: Common utility functions for shell scripts (logging, progress, dependency checks, etc.)
#
# Utility functions library for shell scripts
# Source this file to use common utility functions
# Usage: source ./scripts/utils.sh
#   or:  . ./scripts/utils.sh
#
# Functions provided:
#   - print_exit: Print error message and exit with code
#   - showBanner: Display banner from file
#   - showProgress: Show spinner during long operations
#   - installPackage: Install apt packages with progress indicator
#   - mavenTarget: Run Maven targets with progress indicator
#   - log: Log message with timestamp
#   - log_verbose: Log verbose messages (only when VERBOSE=1)
#   - command_exists: Check if command exists in PATH
#   - check_dependencies: Check required dependencies are available

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Source variables if available
if [ -f "${SCRIPT_DIR}/variables.sh" ]; then
    . "${SCRIPT_DIR}/variables.sh"
elif [ -f "./scripts/variables.sh" ]; then
    . ./scripts/variables.sh
fi

# Verbose mode flag
VERBOSE=${VERBOSE:-0}

function print_exit(){
    local error_code=${1}
    local error_msg=${2}
    echo -e "${RED}[Fail] ${error_msg} ${NOCOLOR}" 1>&2
    exit ${error_code}
}

function showBanner(){
    banner_file=${1}
    cat ${banner_file}
}

function showProgress(){
    local last_command_pid=${1}
    while ps | grep -i "${last_command_pid}" > /dev/null
    do 
        for i in '-' '\' '|' '/'
        do
            echo -ne "\b${i}"
            sleep 0.20
        done
        echo -en "\b"
    done
}

function installPackage() {
    local packageName=${1}
    apt-get install -y ${packageName} > /dev/null &
    last_command_pid=$!
    showProgress ${last_command_pid}
    wait ${last_command_pid} || print_exit 1 "not able to install ${packageName}."
}

function mavenTarget(){
    local mavenCmd=${1}
    mvn ${mavenCmd} > /dev/null &
    last_command_pid=$!
    showProgress ${last_command_pid}
    wait ${last_command_pid} || print_exit 1 "${mavenCmd} fail."
}

# Log message with timestamp
function log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $*"
}

# Log verbose message (only if VERBOSE=1)
function log_verbose() {
    if [ "${VERBOSE}" -eq 1 ]; then
        echo "[$(date '+%Y-%m-%d %H:%M:%S')] [VERBOSE] $*"
    fi
}

# Check if command exists
function command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Check required dependencies
function check_dependencies() {
    local missing_deps=()
    for cmd in "$@"; do
        if ! command_exists "${cmd}"; then
            missing_deps+=("${cmd}")
        fi
    done
    
    if [ ${#missing_deps[@]} -gt 0 ]; then
        print_exit 1 "Missing required dependencies: ${missing_deps[*]}"
    fi
}

# Print success message
function print_success() {
    echo -e "${GREEN}✅ $*${NOCOLOR}"
}

# Print info message
function print_info() {
    echo -e "${BLUE}ℹ️  $*${NOCOLOR}"
}

# Print warning message
function print_warning() {
    echo -e "${YELLOW}⚠️  $*${NOCOLOR}"
}

# Print error message (without exit)
function print_error() {
    echo -e "${RED}❌ $*${NOCOLOR}" 1>&2
}

# Validate script is run from project root
function validate_project_root() {
    if [ ! -f "build.gradle" ] && [ ! -f "pom.xml" ]; then
        print_exit 1 "This script must be run from the project root directory"
    fi
}

# Print script header
function print_header() {
    local title="$1"
    echo ""
    echo -e "${BOLD}${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
    echo -e "${BOLD}${CYAN}  $title${RESET}"
    echo -e "${BOLD}${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
    echo ""
}

# Measure execution time
function measure_time() {
    local start_time="$1"
    local end_time
    end_time="$(date +%s)"
    local elapsed=$((end_time - start_time))
    local minutes=$((elapsed / 60))
    local seconds=$((elapsed % 60))
    
    if [ $minutes -gt 0 ]; then
        echo "${minutes}m ${seconds}s"
    else
        echo "${seconds}s"
    fi
}

