@echo off
cd /d "%~dp0"
if not exist build-tests mkdir build-tests
javac -encoding UTF-8 -source 8 -target 8 -d build-tests src\abc\*.java tests\abc\*.java
if errorlevel 1 goto erro
for %%T in (RulesCheck StageCheck StageBotsCheck VariantBots29 NetworkCheck HouseNetworkCheck NetworkVariants29 NetworkRosterCheck CaptionCheck) do (
 java -Djava.awt.headless=true -cp "Labirinto-ABC-Solo.jar;build-tests" abc.%%T
 if errorlevel 1 goto erro
)
for %%T in (AnimationStore31 StoryCheck Acceptance28 Acceptance29 HouseCheck HousePlayCheck MenuNetworkCheck ThemeAudit) do (
 java -Djava.awt.headless=true -cp "Labirinto-ABC-Solo.jar;build-tests" abc.%%T build-tests\qa\%%T
 if errorlevel 1 goto erro
)
echo Todos os testes passaram.
pause
exit /b 0
:erro
echo Uma verificacao falhou. Veja a mensagem acima.
pause
exit /b 1
