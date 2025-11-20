# Script para ejecutar RentEasy Backend
Write-Host "=== RentEasy Backend ===" -ForegroundColor Green
Write-Host "Compilando y ejecutando la aplicación..." -ForegroundColor Yellow

# Verificar que Java esté instalado
Write-Host "Verificando Java..." -ForegroundColor Cyan
java -version
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error: Java no está instalado o no está en el PATH" -ForegroundColor Red
    exit 1
}

# Compilar el proyecto
Write-Host "Compilando proyecto..." -ForegroundColor Cyan
& .\mvnw.cmd clean compile
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error en la compilación" -ForegroundColor Red
    exit 1
}

# Ejecutar la aplicación
Write-Host "Ejecutando aplicación..." -ForegroundColor Cyan
& .\mvnw.cmd spring-boot:run
