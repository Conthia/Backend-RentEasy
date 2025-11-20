@echo off
echo =========================================
echo Actualizando dependencias Maven
echo =========================================
echo.

REM Cambiar al directorio del script
cd /d "%~dp0"

REM Verificar que mvnw.cmd existe
if not exist "mvnw.cmd" (
    echo Error: No se encontro mvnw.cmd
    echo Asegurate de estar en el directorio correcto del proyecto.
    pause
    exit /b 1
)

echo Paso 1: Limpiando el proyecto...
call mvnw.cmd clean
if errorlevel 1 (
    echo Error al limpiar el proyecto
    pause
    exit /b 1
)

echo.
echo Paso 2: Descargando dependencias...
call mvnw.cmd dependency:resolve
if errorlevel 1 (
    echo Error al descargar dependencias
    pause
    exit /b 1
)

echo.
echo Paso 3: Compilando el proyecto...
call mvnw.cmd compile
if errorlevel 1 (
    echo Error al compilar el proyecto
    pause
    exit /b 1
)

echo.
echo =========================================
echo ¡Dependencias actualizadas correctamente!
echo =========================================
echo.
echo Las dependencias JWT deberian estar disponibles ahora.
echo Vuelve a compilar tu proyecto en tu IDE.
echo.
pause





