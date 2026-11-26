@echo off
rem Builds the browser live demo into docs\app.jar. Needs a JDK 8 (CheerpJ runs Java 8 bytecode).
cd /d "%~dp0"
if exist out-web rmdir /s /q out-web
mkdir out-web
javac -source 8 -target 8 -encoding UTF-8 -d out-web Start.java Admin\*.java ArtGallery\*.java LoginInterface\*.java Shop\*.java User\*.java web\WebLauncher.java || exit /b 1
jar cfe docs\app.jar WebLauncher -C out-web . "ArtGallery/original size" "ArtGallery/resized pic" Shop\decor Shop\fashion Shop\Prints LoginInterface\Frame1.jpg || exit /b 1
rmdir /s /q out-web
echo Built docs\app.jar
