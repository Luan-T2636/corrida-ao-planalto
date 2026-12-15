@echo off
setlocal
cd /d "%~dp0"
call PREPARAR-JAR.bat
if errorlevel 1 goto erro
if not exist perfis-teste mkdir perfis-teste
start "Servidor TCP 3.1" java -cp Labirinto-ABC-Solo.jar abc.GameServer
timeout /t 2 /nobreak >nul
start "Jogador 1" java -jar Labirinto-ABC-Solo.jar --test-mode --join=127.0.0.1:12345 --character=0 "--profile=%~dp0perfis-teste\jogador1.properties"
start "Jogador 2" java -jar Labirinto-ABC-Solo.jar --test-mode --join=127.0.0.1:12345 --character=1 "--profile=%~dp0perfis-teste\jogador2.properties"
start "Jogador 3" java -jar Labirinto-ABC-Solo.jar --test-mode --join=127.0.0.1:12345 --character=2 "--profile=%~dp0perfis-teste\jogador3.properties"
exit /b 0
:erro
pause
exit /b 1
