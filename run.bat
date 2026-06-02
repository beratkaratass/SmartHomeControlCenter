@echo off
REM Build, then launch the Smart Home Control Center (Windows).
REM   run.bat        -> modern Swing UI (default)
REM   run.bat cli    -> console demo (Main.java, 6 test scenarios)
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
del sources.txt
if "%1"=="cli" (
  echo === build ok, running console demo ===
  java -cp out com.smarthome.Main
) else (
  echo === build ok, launching UI ===
  java -cp out com.smarthome.ui.SmartHomeApp
)
