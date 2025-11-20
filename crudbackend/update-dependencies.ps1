# Script para actualizar las dependencias Maven del proyecto

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Actualizando dependencias Maven" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Cambiar al directorio del proyecto
Set-Location $PSScriptRoot

# Verificar que mvnw.cmd existe
if (-not (Test-Path "mvnw.cmd")) {
    Write-Host "Error: No se encontró mvnw.cmd" -ForegroundColor Red
    Write-Host "Asegúrate de estar en el directorio correcto del proyecto." -ForegroundColor Red
    exit 1
}

Write-Host "Paso 1: Limpiando el proyecto..." -ForegroundColor Yellow
& .\mvnw.cmd clean
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error al limpiar el proyecto" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Paso 2: Descargando dependencias..." -ForegroundColor Yellow
& .\mvnw.cmd dependency:resolve
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error al descargar dependencias" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Paso 3: Compilando el proyecto..." -ForegroundColor Yellow
& .\mvnw.cmd compile
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error al compilar el proyecto" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "¡Dependencias actualizadas correctamente!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Las dependencias JWT deberían estar disponibles ahora." -ForegroundColor Green
Write-Host "Vuelve a compilar tu proyecto en tu IDE." -ForegroundColor Green





