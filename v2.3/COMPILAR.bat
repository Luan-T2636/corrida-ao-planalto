@echo off
cd /d "%~dp0"
if not exist build mkdir build
javac -encoding UTF-8 -source 8 -target 8 -d build src\abc\*.java
if errorlevel 1 goto erro
jar cfe Labirinto-ABC-Solo.jar abc.Game -C build abc -C resources .
if errorlevel 1 goto erro
echo JAR atualizado. Abra JOGAR.bat para iniciar.
exit /b 0
:erro
echo Falha ao compilar. Use o JDK 8 ou superior.
pause
exit /b 1
