@echo off
cd /d "%~dp0"
call PREPARAR-JAR.bat
if errorlevel 1 (pause & exit /b 1)
java -jar Labirinto-ABC-Solo.jar --test-mode --profile=perfil-teste.properties
if errorlevel 1 pause
