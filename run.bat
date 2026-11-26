@echo off
rem Runs from the project folder so the pictures and data files are found.
cd /d "%~dp0"
if not exist out\Start.class (
    call build.bat
    if errorlevel 1 exit /b 1
)
java -cp out Start
