@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
 echo Java nao encontrado. Instale um JDK 8 ou superior e reabra esta janela.
 exit /b 1
)
if not exist build-network mkdir build-network
where javac >nul 2>nul
if errorlevel 1 goto modulo
javac -encoding UTF-8 -source 8 -target 8 -d build-network src\abc\*.java
if errorlevel 1 exit /b 1
goto pronto
:modulo
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -d build-network src\abc\*.java
if errorlevel 1 (
 echo Falha ao compilar. Use um JDK completo, nao apenas JRE.
 exit /b 1
)
:pronto
echo Fontes compilados em build-network. Protocolo TCP 3.1; nenhum JAR foi alterado.
exit /b 0
