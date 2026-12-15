@echo off
cd /d "%~dp0"
java -cp Labirinto-ABC-Solo.jar abc.GameServer %*
if errorlevel 1 pause
