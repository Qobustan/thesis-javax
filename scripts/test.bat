@echo off
setlocal enabledelayedexpansion

REM test.bat - Test Runner Script
REM Version: 1.0.0
REM Description: Run unit tests, integration tests, or coverage reports

set SCRIPT_VERSION=1.0.0
set SCRIPT_NAME=test.bat - Test Runner Script

REM Parse command line arguments
set TEST_TYPE=all
set COVERAGE=false
set VERBOSE=false

:parse_args
if "%~1"=="" goto args_done
if /i "%~1"=="--help" goto show_help
if /i "%~1"=="-h" goto show_help
if /i "%~1"=="--version" goto show_version
if /i "%~1"=="-v" goto show_version
if /i "%~1"=="--unit" (
    set TEST_TYPE=unit
    shift
    goto parse_args
)
if /i "%~1"=="--integration" (
    set TEST_TYPE=integration
    shift
    goto parse_args
)
if /i "%~1"=="--coverage" (
    set COVERAGE=true
    shift
    goto parse_args
)
if /i "%~1"=="--verbose" (
    set VERBOSE=true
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
echo Run tests for the Spring Boot application.
echo.
echo Options:
echo   --help           Show this help message and exit
echo   --version        Show version information and exit
echo   --unit           Run only unit tests
echo   --integration    Run only integration tests
echo   --coverage       Run tests with coverage report (pitest)
echo   --verbose        Show verbose test output
echo.
echo Examples:
echo   %~nx0                  # Run all tests
echo   %~nx0 --unit          # Run only unit tests
echo   %~nx0 --coverage      # Run tests with coverage
echo.
echo Exit Status:
echo   0  All tests passed
echo   1  Test failures
echo   2  Invalid arguments
exit /b 0

:args_done

REM Get script directory
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..

cd /d "%PROJECT_DIR%"

if "%COVERAGE%"=="true" (
    echo Running tests with coverage report...
    call gradlew.bat pitest
    if errorlevel 1 exit /b 1
    echo.
    echo Coverage report available at: build\reports\pitest\index.html
) else (
    echo Running %TEST_TYPE% tests...
    
    set TEST_CMD=gradlew.bat test
    
    REM Note: JUnit 5 doesn't have built-in support for filtering unit vs integration tests
    REM This requires proper test organization with tags or separate source sets
    REM For now, we run all tests but log what was requested
    if not "%TEST_TYPE%"=="all" (
        echo Note: Test filtering requires proper JUnit tags or source sets configuration
        echo Running all tests for now...
    )
    
    if "%VERBOSE%"=="true" (
        call !TEST_CMD! --info
    ) else (
        call !TEST_CMD!
    )
    
    if errorlevel 1 exit /b 1
    
    echo.
    echo Test report available at: build\reports\tests\test\index.html
)

exit /b 0
