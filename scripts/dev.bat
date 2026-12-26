@echo off
setlocal enabledelayedexpansion

REM dev.bat - Development Server Script
REM Version: 1.0.0
REM Description: Start the Spring Boot application in development mode with hot reload

set SCRIPT_VERSION=1.0.0
set SCRIPT_NAME=dev.bat - Development Server Script

REM Parse command line arguments
set PORT=8080
set PROFILE=dev

:parse_args
if "%~1"=="" goto args_done
if /i "%~1"=="--help" goto show_help
if /i "%~1"=="-h" goto show_help
if /i "%~1"=="--version" goto show_version
if /i "%~1"=="-v" goto show_version
if /i "%~1"=="--port" (
    set PORT=%~2
    shift
    shift
    goto parse_args
)
if /i "%~1"=="--profile" (
    set PROFILE=%~2
    shift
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
echo Start the Spring Boot application in development mode.
echo.
echo Options:
echo   --help           Show this help message and exit
echo   --version        Show version information and exit
echo   --port PORT      Server port (default: 8080)
echo   --profile PROFILE Spring profile (default: dev)
echo.
echo This script will:
echo   1. Start the Spring Boot application with bootRun
echo   2. Enable Spring DevTools for hot reload
echo   3. Use the specified profile and port
echo.
echo Exit Status:
echo   0  Server stopped cleanly
echo   1  Server startup failure
echo   2  Invalid arguments
exit /b 0

:args_done

REM Get script directory
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..

cd /d "%PROJECT_DIR%"

echo Starting development server...
echo Port: %PORT%
echo Profile: %PROFILE%
echo.
echo Press Ctrl+C to stop the server
echo.

call gradlew.bat bootRun -Pspring.profiles.active=%PROFILE% -Pserver.port=%PORT%
exit /b %errorlevel%
