@echo off
echo ========================================
echo Online Examination System - Backend
echo ========================================
echo.

echo Compiling Java backend...
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Compilation failed
    pause
    exit /b 1
)

echo.
echo ========================================
echo Starting Backend API Server...
echo ========================================
echo Server will start on http://localhost:8080
echo.
echo Available API Endpoints:
echo - POST /api/auth/login
echo - POST /api/auth/register
echo.
echo Press Ctrl+C to stop the server
echo ========================================
echo.

call mvn exec:java -Dexec.mainClass="com.examination.ServerMain"
