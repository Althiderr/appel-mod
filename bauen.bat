@echo off
title Althider FPS bauen
cd /d "%~dp0"
if not exist "gradlew.bat" goto zipfehler

if exist "java\fertig.txt" goto javada
echo [1/2] Java 25 wird geladen (etwa 200 MB, nur beim ersten Mal)...
if exist "java" rmdir /s /q "java"
mkdir "java"
curl.exe -fL -o "java\jdk.zip" "https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jdk/hotspot/normal/eclipse"
if errorlevel 1 goto javafehler
tar.exe -xf "java\jdk.zip" -C "java"
if errorlevel 1 goto javafehler
del "java\jdk.zip"
echo ok> "java\fertig.txt"

:javada
for /d %%D in ("java\jdk*") do set "JAVA_HOME=%~dp0java\%%~nxD"
if not exist "%JAVA_HOME%\bin\java.exe" goto javafehler

echo [2/2] Althider FPS wird gebaut (beim ersten Mal ein paar Minuten)...
call gradlew.bat build
if errorlevel 1 goto baufehler
copy /y "build\libs\althider-fps-1.0.0.jar" "althider-fps-1.0.0.jar" >nul
if errorlevel 1 goto baufehler
echo.
echo FERTIG: althider-fps-1.0.0.jar liegt jetzt in diesem Ordner.
start "" explorer.exe /select,"%~dp0althider-fps-1.0.0.jar"
pause
exit /b 0

:zipfehler
echo FEHLER: Bitte zuerst die Zip mit Rechtsklick - Alle extrahieren - entpacken.
pause
exit /b 1

:javafehler
echo FEHLER: Java konnte nicht geladen werden. Bitte Internet pruefen und nochmal starten.
if exist "java\fertig.txt" del "java\fertig.txt"
pause
exit /b 1

:baufehler
echo.
echo FEHLER beim Bauen. Bitte einen Screenshot von diesem Fenster schicken.
pause
exit /b 1
