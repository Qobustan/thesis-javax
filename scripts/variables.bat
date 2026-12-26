@echo off
REM variables.bat - Color and constant variables for batch scripts
REM Version: 1.0.0
REM Description: Provides color codes and constants for Windows batch scripts
REM
REM Note: This script attempts to enable VT100 terminal processing for ANSI colors
REM on Windows 10+. This modifies the user's console registry setting (HKCU\Console).

REM Exit Code Constants
set EXIT_SUCCESS=0
set EXIT_ERROR=1
set EXIT_INVALID_ARGS=2
set EXIT_MISSING_DEPENDENCY=3
set EXIT_PERMISSION_DENIED=4

REM Note: Windows Command Prompt color support is limited
REM ANSI escape codes work in Windows 10+ with VT100 enabled
REM For older systems, colors may not display correctly

REM Enable VT100 processing (Windows 10+) for ANSI color support
REM This checks if VT100 is already enabled before making changes
reg query HKCU\Console /v VirtualTerminalLevel >nul 2>&1
if errorlevel 1 (
    REM Setting not found, add it
    reg add HKCU\Console /v VirtualTerminalLevel /t REG_DWORD /d 1 /f >nul 2>&1
)

REM ANSI Color Codes
set "RED=[91m"
set "GREEN=[92m"
set "YELLOW=[93m"
set "BLUE=[94m"
set "MAGENTA=[95m"
set "CYAN=[96m"
set "WHITE=[97m"
set "NOCOLOR=[0m"
set "RESET=[0m"

REM Text Formatting
set "BOLD=[1m"
set "DIM=[2m"
set "UNDERLINE=[4m"
