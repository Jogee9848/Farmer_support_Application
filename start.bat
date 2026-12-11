@echo off
setlocal enabledelayedexpansion
title Farmer Support Application - Startup

echo ============================================
echo   Farmer Support Application - Start Script
echo ============================================
echo.

set MYSQL_USER=root
set DB_NAME=farmer_portal_v3_db
set SCHEMA_FILE=%~dp0database\schema.sql
set BACKEND_DIR=%~dp0backend
set FRONTEND_DIR=%~dp0frontend

where mysql >nul 2>nul
if errorlevel 1 (
    echo [ERROR] "mysql" command not found in PATH.
    echo Fix: add your MySQL bin folder to PATH, e.g.:
    echo   C:\Program Files\MySQL\MySQL Server 8.0\bin
    echo Then close this window, reopen a new terminal, and re-run start.bat
    pause
    exit /b 1
)

if not exist "%BACKEND_DIR%\pom.xml" (
    echo [ERROR] Cannot find %BACKEND_DIR%\pom.xml
    echo Make sure this start.bat sits at the project root next to backend\, frontend\, database\
    pause
    exit /b 1
)

echo [1/3] Loading schema.sql into MySQL database "%DB_NAME%"...
echo You will be prompted for your MySQL root password.
echo.

mysql -u %MYSQL_USER% -p %DB_NAME% < "%SCHEMA_FILE%"

if errorlevel 1 (
    echo.
    echo [WARN] mysql reported an error above. Often harmless if tables already
    echo exist from a previous run. Continuing to start the servers...
    echo.
) else (
    echo [OK] Database "%DB_NAME%" and all tables are ready.
    echo.
)

echo [2/3] Starting backend (Spring Boot) on http://localhost:8080 ...
start "Farmer Support - Backend" cmd /k "cd /d %BACKEND_DIR% && mvn spring-boot:run"

timeout /t 8 /nobreak >nul

echo [3/3] Starting frontend (React) on http://localhost:3000 ...
if not exist "%FRONTEND_DIR%\node_modules" (
    echo First-time setup detected - running npm install, this may take a few minutes...
    start "Farmer Support - Frontend" cmd /k "cd /d %FRONTEND_DIR% && npm install && npm start"
) else (
    start "Farmer Support - Frontend" cmd /k "cd /d %FRONTEND_DIR% && npm start"
)

echo.
echo ============================================
echo   All set! Two new windows have opened:
echo     - Backend  (Spring Boot)  http://localhost:8080
echo     - Frontend (React)        http://localhost:3000
echo   Test the backend directly:  http://localhost:8080/api/store/products
echo.
echo   IMPORTANT: If a backend is already running from before, close that
echo   window FIRST (port 8080 can only be used by one process at a time).
echo ============================================
pause
