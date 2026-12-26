@echo off
setlocal enabledelayedexpansion

REM build.bat - Application Build Script
REM Version: 1.0.0
REM Description: Build the Spring Boot application with various configuration options

set SCRIPT_VERSION=1.0.0
set SCRIPT_NAME=build.bat - Application Build Script

REM Parse command line arguments
set CLEAN=false
set SKIP_TESTS=false
set BUILD_WAR=false

:parse_args
if "%~1"=="" goto args_done
if /i "%~1"=="--help" goto show_help
if /i "%~1"=="-h" goto show_help
if /i "%~1"=="--version" goto show_version
if /i "%~1"=="-v" goto show_version
if /i "%~1"=="--clean" (
    set CLEAN=true
    shift
    goto parse_args
)
if /i "%~1"=="--skip-tests" (
    set SKIP_TESTS=true
    shift
    goto parse_args
)
if /i "%~1"=="--war" (
    set BUILD_WAR=true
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
echo Build the Spring Boot application.
echo.
echo Options:
echo   --help        Show this help message and exit
echo   --version     Show version information and exit
echo   --clean       Clean before building
echo   --skip-tests  Skip running tests
echo   --war         Build WAR file for deployment
echo.
echo Examples:
echo   %~nx0                    # Standard build with tests
echo   %~nx0 --clean --skip-tests  # Clean build without tests
echo   %~nx0 --war              # Build deployable WAR file
echo.
echo Exit Status:
echo   0  Success
echo   1  Build failure
echo   2  Invalid arguments
exit /b 0

:args_done

REM Get script directory
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..

cd /d "%PROJECT_DIR%"

REM Clean if requested
if "%CLEAN%"=="true" (
    echo Cleaning build directory...
    call gradlew.bat clean
    if errorlevel 1 exit /b 1
    echo.
)

REM Build
echo Building application...

set BUILD_CMD=gradlew.bat build

if "%SKIP_TESTS%"=="true" (
    set BUILD_CMD=!BUILD_CMD! -x test
)

if "%BUILD_WAR%"=="true" (
    set BUILD_CMD=gradlew.bat war
    if "%SKIP_TESTS%"=="true" (
        set BUILD_CMD=!BUILD_CMD! -x test
    )
)

call !BUILD_CMD!
if errorlevel 1 exit /b 1

echo.
echo Build completed successfully!

if "%BUILD_WAR%"=="true" (
    echo WAR file: build\libs\*.war
) else (
    echo JAR file: build\libs\*.jar
)

exit /b 0
