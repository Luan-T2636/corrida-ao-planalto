@echo off
setlocal
cd /d "%~dp0"
call COMPILAR-REDE.bat
if errorlevel 1 goto erro
where javac >nul 2>nul
if errorlevel 1 goto modulo
javac -encoding UTF-8 -source 8 -target 8 -cp "build-network;resources" -d build-network tests\abc\*.java
if errorlevel 1 goto erro
goto executar
:modulo
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -cp "build-network;resources" -d build-network tests\abc\*.java
if errorlevel 1 goto erro
:executar
for %%T in (NetworkLifecycleCheck NetworkSelectionsCheck NetworkProcessCheck NetworkCheck HouseNetworkCheck NetworkVariants29 NetworkRosterCheck) do (
 java -Djava.awt.headless=true -cp "build-network;resources" abc.%%T
 if errorlevel 1 goto erro
)
java -Djava.awt.headless=true -cp "build-network;resources" abc.MenuNetworkCheck build-network\qa\menu
if errorlevel 1 goto erro
echo Testes TCP concluidos. Isto nao substitui teste em PCs fisicos.
pause
exit /b 0
:erro
echo Falha. Veja o teste e a mensagem acima.
pause
exit /b 1
