@echo off
REM Hash Table Problems - Build & Run Script (Windows)

title Hash Table Problems - Build and Run

echo ==========================================
echo Hash Table Problems - Build ^& Run Script
echo ==========================================
echo.

REM Check if we're in the right directory
if not exist "src" (
    echo Error: 'src' directory not found. Please run this from the project root.
    pause
    exit /b 1
)

cd src

echo Step 1: Compiling all Java files...
echo.

REM Compile each problem
for /l %%i in (1,1,10) do (
    echo Compiling problem%%i...
    javac problem%%i\*.java 2>nul
    if !errorlevel! equ 0 (
        echo   [OK] problem%%i compiled successfully
    ) else (
        echo   [ERROR] problem%%i compilation failed
    )
)

REM Compile main runner
echo Compiling AllProblemsRunner...
javac AllProblemsRunner.java 2>nul
if !errorlevel! equ 0 (
    echo   [OK] AllProblemsRunner compiled successfully
) else (
    echo   [ERROR] AllProblemsRunner compilation failed
)

echo.
echo Step 2: Running selected problem...
echo.

REM Check command line argument
if "%1"=="" (
    echo Usage: run.bat [problem_number ^| all]
    echo.
    echo Examples:
    echo   run.bat 1     - Run Problem 1
    echo   run.bat 5     - Run Problem 5
    echo   run.bat all   - Run all 10 problems
    echo.
    echo Running all problems by default...
    java AllProblemsRunner
) else (
    if "%1"=="all" (
        java AllProblemsRunner
    ) else (
        java AllProblemsRunner %1
    )
)

echo.
echo ==========================================
echo Execution completed!
echo ==========================================
pause
