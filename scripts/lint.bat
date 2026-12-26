@echo off
setlocal enabledelayedexpansion

REM lint.bat - Code Linting and Formatting Script
REM Version: 1.0.0
REM Description: Format and lint code using Spotless

set SCRIPT_VERSION=1.0.0
set SCRIPT_NAME=lint.bat - Code Linting and Formatting Script

REM Parse command line arguments
set MODE=fix

:parse_args
if "%~1"=="" goto args_done
if /i "%~1"=="--help" goto show_help
if /i "%~1"=="-h" goto show_help
if /i "%~1"=="--version" goto show_version
if /i "%~1"=="-v" goto show_version
if /i "%~1"=="--fix" (
    set MODE=fix
    shift
    goto parse_args
)
if /i "%~1"=="--check" (
    set MODE=check
    shift
    goto parse_args
)
echo Unknown option: %~1
echo Use --help for usage information
exit /b 2

:show_version
echo %SCRIPT_NAME%
echo Version: %SCRIPT_VERSION%
exit /b 0

:show_help
echo Usage: %~nx0 [OPTIONS]
echo.
echo Format and lint code using Spotless.
echo.
echo Options:
echo   --help      Show this help message and exit
echo   --version   Show version information and exit
echo   --fix       Apply formatting fixes automatically (default)
echo   --check     Only check formatting without fixing
echo.
echo This script formats:
echo   - Java files (Google Java Format)
echo   - Gradle files
echo   - XML files
echo.
echo Exit Status:
echo   0  Success (code formatted or check passed)
echo   1  Formatting check failed (--check mode)
echo   2  Invalid arguments
exit /b 0

:args_done

REM Get script directory
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..

cd /d "%PROJECT_DIR%"

if "%MODE%"=="fix" (
    echo Applying code formatting...
    call gradlew.bat spotlessApply
    if errorlevel 1 exit /b 1
    echo.
    echo Code formatting applied successfully!
) else (
    echo Checking code formatting...
    call gradlew.bat spotlessCheck
    if errorlevel 1 exit /b 1
    echo.
    echo Code formatting check completed!
)

exit /b 0
