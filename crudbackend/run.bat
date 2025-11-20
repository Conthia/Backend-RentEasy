@echo off
echo Compilando y ejecutando RentEasy Backend...
echo.

REM Verificar que Java esté instalado
java -version
if %errorlevel% neq 0 (
    echo Error: Java no está instalado o no está en el PATH
    pause
    exit /b 1
)

echo.
echo Compilando proyecto...
call mvnw.cmd clean compile
if %errorlevel% neq 0 (
    echo Error en la compilación
    pause
    exit /b 1
)

echo.
echo Ejecutando aplicación...
call mvnw.cmd spring-boot:run
