#!/bin/bash
# variables.sh - Variables Library for Shell Scripts
# Version: 1.0.0
# Description: Color codes, text formatting, and exit code constants for shell scripts
#
# Variables library for shell scripts
# Source this file to use color and common variables
# Usage: source ./scripts/variables.sh
#   or:  . ./scripts/variables.sh

# Color variables for terminal output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
MAGENTA='\033[0;35m'
CYAN='\033[0;36m'
WHITE='\033[0;37m'
NOCOLOR='\033[0m'  # Reset color (alias for backward compatibility)

# Text formatting
BOLD='\033[1m'
DIM='\033[2m'
UNDERLINE='\033[4m'
RESET='\033[0m'  # Reset all formatting and colors

# Exit codes
EXIT_SUCCESS=0
EXIT_ERROR=1
EXIT_INVALID_ARGS=2
EXIT_MISSING_DEPENDENCY=3
EXIT_PERMISSION_DENIED=4
