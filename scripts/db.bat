@echo off
setlocal enabledelayedexpansion

REM db.bat - Database Management Script
REM Version: 1.0.0
REM Description: Manage PostgreSQL database via Docker Compose

set SCRIPT_VERSION=1.0.0
set SCRIPT_NAME=db.bat - Database Management Script

REM Get script directory
set SCRIPT_DIR=%~dp0
set PROJECT_DIR=%SCRIPT_DIR%..
set DOCKER_DIR=%PROJECT_DIR%\docker

:parse_args
if "%~1"=="" goto show_help
if /i "%~1"=="--help" goto show_help
if /i "%~1"=="-h" goto show_help
if /i "%~1"=="--version" goto show_version
if /i "%~1"=="-v" goto show_version
if /i "%~1"=="start" goto start_db
if /i "%~1"=="stop" goto stop_db
if /i "%~1"=="restart" goto restart_db
if /i "%~1"=="logs" goto show_logs
if /i "%~1"=="clean" goto clean_db
echo Unknown command: %~1
echo Use --help for usage information
exit /b 2

:show_version
echo %SCRIPT_NAME%
echo Version: %SCRIPT_VERSION%
exit /b 0

:show_help
echo Usage: %~nx0 {start^|stop^|restart^|logs^|clean} [OPTIONS]
echo.
echo Manage PostgreSQL database via Docker Compose.
echo.
echo Commands:
echo   start    Start the database container
echo   stop     Stop the database container
echo   restart  Restart the database container
echo   logs     Show database logs (follow mode)
echo   clean    Stop and remove database container and volumes
echo.
echo Options:
echo   --help        Show this help message and exit
echo   --version     Show version information and exit
echo.
echo Database connection details:
echo   Host: localhost
echo   Port: 9997
echo   Database: jdbc
echo   User: dbuser (from .env)
echo   Password: dbpass (from .env)
echo.
echo Exit Status:
echo   0  Success
echo   1  Operation failed or Docker not available
exit /b 0

:start_db
echo Starting PostgreSQL database...
cd /d "%DOCKER_DIR%"
docker compose up -d
if errorlevel 1 (
    echo Failed to start database.
    exit /b 1
)
echo.
echo Database started successfully!
echo Connection string: postgresql://localhost:9997/jdbc
echo User: dbuser
exit /b 0

:stop_db
echo Stopping PostgreSQL database...
cd /d "%DOCKER_DIR%"
docker compose down
if errorlevel 1 (
    echo Failed to stop database.
    exit /b 1
)
echo Database stopped.
exit /b 0

:restart_db
echo Restarting PostgreSQL database...
call :stop_db
timeout /t 2 /nobreak >nul
call :start_db
exit /b 0

:show_logs
echo Showing database logs (Ctrl+C to exit)...
cd /d "%DOCKER_DIR%"
docker compose logs -f
exit /b 0

:clean_db
echo Cleaning up database (this will remove all data)...
set /p CONFIRM="Are you sure? (y/N): "
if /i not "%CONFIRM%"=="y" (
    echo Cancelled.
    exit /b 0
)
cd /d "%DOCKER_DIR%"
docker compose down -v
if errorlevel 1 (
    echo Failed to clean database.
    exit /b 1
)
echo Database cleaned.
exit /b 0
