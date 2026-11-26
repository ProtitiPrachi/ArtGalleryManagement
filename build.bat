@echo off
rem Compiles the project into the "out" folder. Needs a JDK 8 or newer with javac on the PATH.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out Start.java Admin\*.java ArtGallery\*.java LoginInterface\*.java Shop\*.java User\*.java
if errorlevel 1 (
    echo Build failed.
    exit /b 1
)
echo Build OK. Start the app with run.bat
