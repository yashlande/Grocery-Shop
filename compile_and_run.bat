@echo off
echo ============================================
echo   Grocery Management System - Build and Run
echo ============================================
echo.
echo [1/2] Compiling all source files...
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\*.java src\util\*.java src\manager\*.java src\ui\*.java src\Main.java
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed! Check for errors above.
    pause
    exit /b 1
)
echo       Compilation successful!
echo.
echo [2/2] Launching application...
java -cp out Main
pause
