@echo off
setlocal
cd /d "%~dp0"
call PREPARAR-JAR.bat
if errorlevel 1 goto erro
title Corrida ao Planalto - Jogador TCP 3.1
if not "%~1"=="" goto argumentos
echo No PC servidor: 127.0.0.1:12345
echo Em outro PC: IPv4 LAN mostrado na janela do servidor, por exemplo 192.168.1.20:12345.
echo Nao escolha CRIAR SALA se 1-SERVIDOR.bat ja estiver aberto.
set "PLANALTO_DESTINO="
set /p "PLANALTO_DESTINO=IP:porta do servidor [127.0.0.1:12345]: "
if not defined PLANALTO_DESTINO set "PLANALTO_DESTINO=127.0.0.1:12345"
java -jar Labirinto-ABC-Solo.jar --test-mode "--profile=%~dp0perfil-teste.properties" "--join=%PLANALTO_DESTINO%"
if errorlevel 1 goto erro
exit /b 0
:argumentos
rem Preserve --join, --character and --profile for repeatable demonstrations.
java -jar Labirinto-ABC-Solo.jar --test-mode "--profile=%~dp0perfil-teste.properties" %*
if errorlevel 1 goto erro
exit /b 0
:erro
echo Jogador nao iniciou. Confira a mensagem acima e MULTIPLAYER-LAN.md.
pause
exit /b 1
