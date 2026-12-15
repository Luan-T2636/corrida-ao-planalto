@echo off
cd /d "%~dp0"
if not exist build mkdir build
javac -encoding UTF-8 -source 8 -target 8 -d build src\abc\*.java
if errorlevel 1 goto erro
jar cfm Labirinto-ABC-Solo.jar MANIFEST.MF -C build abc -C resources .
if errorlevel 1 goto erro
echo JAR 3.2 atualizado. Abra JOGAR-TESTE-3.2.bat.
exit /b 0
:erro
echo Falha ao compilar. E necessario JDK 8 ou superior.
pause
exit /b 1
