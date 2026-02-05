@echo off
echo ========================================
echo Online Examination System - Setup
echo ========================================
echo.

echo Step 1: Setting up Database...
echo Please enter your MySQL root password when prompted
echo.

echo Creating database schema...
mysql -u root -p < database\schema.sql
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Failed to create database schema
    pause
    exit /b 1
)

echo.
echo Loading sample data...
mysql -u root -p < database\sample_data.sql
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Failed to load sample data
    pause
    exit /b 1
)

echo.
echo ========================================
echo Database setup complete!
echo ========================================
echo.
echo Database: online_examination_db
echo Tables created: users, subjects, exams, questions, options, enrollments, exam_attempts, student_answers, results
echo.
echo Sample users loaded:
echo - Admin: admin / admin123
echo - Instructor: prof_smith / prof123
echo - Student: student001 / stud123
echo.
echo ========================================
echo.
pause
