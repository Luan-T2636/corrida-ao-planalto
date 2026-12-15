@echo off
cd /d "%~dp0"
java -jar Labirinto-ABC-Solo.jar %*
if errorlevel 1 (
 echo Para jogar, confira se o Java 8 ou superior esta instalado.
 pause
)
