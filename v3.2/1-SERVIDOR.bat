@echo off
setlocal
cd /d "%~dp0"
call PREPARAR-JAR.bat
if errorlevel 1 goto erro
title Corrida ao Planalto - Servidor TCP 3.1
echo Iniciando servidor dedicado para 2 ou 3 computadores jogadores.
echo Mantenha esta janela aberta durante a apresentacao.
java -cp Labirinto-ABC-Solo.jar abc.GameServer %*
if errorlevel 1 goto erro
exit /b 0
:erro
echo Servidor nao iniciou. Confira a mensagem acima e MULTIPLAYER-LAN.md.
pause
exit /b 1
