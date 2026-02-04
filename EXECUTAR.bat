@echo off
REM Script para executar a aplicação via Maven
setlocal enabledelayedexpansion

color 0A
cls

echo.
echo ========================================
echo     GESTOR DE TURMA - EXECUTAR
echo ========================================
echo.

REM Verificar se Maven está instalado
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    color 0C
    echo ERRO: Maven não está instalado ou não está no PATH
    echo.
    echo Instale Maven ou adicione ao PATH do sistema.
    pause
    exit /b 1
)

REM Executar a aplicação
echo Executando a aplicação...
echo.

mvn clean javafx:run

pause
