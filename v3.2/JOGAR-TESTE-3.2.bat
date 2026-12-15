@echo off
cd /d "%~dp0"
java -jar Labirinto-ABC-Solo.jar --test-mode --profile=perfil-teste.properties
if errorlevel 1 pause
