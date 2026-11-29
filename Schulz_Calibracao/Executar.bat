@echo off
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
    echo O Java nao foi encontrado neste computador.
    echo Instale o Java 11 ou mais novo pelo site https://adoptium.net e tente de novo.
    pause
    exit /b
)
start "" javaw -jar Schulz_Calibracao.jar
