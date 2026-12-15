@echo off
setlocal
cd /d "%~dp0"
if exist "Labirinto-ABC-Solo.jar" exit /b 0

for %%P in (01 02 03) do (
  if not exist "distribuicao\Labirinto-ABC-Solo.jar.part%%P" (
    echo Falta a parte %%P do jogo. Baixe e extraia o repositorio inteiro.
    exit /b 1
  )
)
copy /b "distribuicao\Labirinto-ABC-Solo.jar.part01"+"distribuicao\Labirinto-ABC-Solo.jar.part02"+"distribuicao\Labirinto-ABC-Solo.jar.part03" "Labirinto-ABC-Solo.jar" >nul
if errorlevel 1 (
  echo Falha ao montar o arquivo do jogo.
  exit /b 1
)

powershell -NoProfile -Command "$h=(Get-FileHash -LiteralPath 'Labirinto-ABC-Solo.jar' -Algorithm SHA256).Hash; if ($h -ne '888AC6443306EFDDAEB69592D33861E97BD47EE28AFD003ABAE00BD1707005C3') {exit 1}"
if errorlevel 1 (
  del /q "Labirinto-ABC-Solo.jar"
  echo As partes do jogo nao passaram na verificacao de integridade.
  exit /b 1
)
echo Arquivo do jogo preparado.
exit /b 0
