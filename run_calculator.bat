@echo off
cd src\main\java
javac -encoding UTF-8 com\houarizegai\calculator\App.java
if %errorlevel% neq 0 (
    echo Compilation failed! Press any key to exit...
    pause >nul
    exit /b %errorlevel%
)
java com.houarizegai.calculator.App