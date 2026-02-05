@echo off
echo ========================================
echo   Examination System - Quick Start
echo ========================================
echo.

cd frontend

echo [1/3] Checking if node_modules exists...
if not exist "node_modules\" (
    echo Node modules not found. Installing dependencies...
    call npm install
) else (
    echo Dependencies already installed!
)

echo.
echo [2/3] Starting React Development Server...
echo.
echo The application will open at: http://localhost:3000
echo.
echo Demo Login Credentials:
echo   Student:    username: student    password: password
echo   Instructor: username: instructor password: password
echo   Admin:      username: admin      password: password
echo.
echo [3/3] Launching...
echo.

start http://localhost:3000
call npm start
