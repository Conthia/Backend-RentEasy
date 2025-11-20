# Script para ejecutar Maven en Windows
$ErrorActionPreference = "Stop"

# Verificar si Java está instalado
try {
    $javaVersion = java -version 2>&1
    Write-Host "Java encontrado: $javaVersion"
} catch {
    Write-Error "Java no está instalado o no está en el PATH"
    exit 1
}

# Verificar si Maven está instalado
try {
    $mavenVersion = mvn -version 2>&1
    Write-Host "Maven encontrado: $mavenVersion"
    
    # Compilar el proyecto
    Write-Host "Compilando el proyecto..."
    mvn clean compile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Compilación exitosa!"
        
        # Ejecutar la aplicación
        Write-Host "Ejecutando la aplicación..."
        mvn spring-boot:run
    } else {
        Write-Error "Error en la compilación"
        exit 1
    }
} catch {
    Write-Host "Maven no está instalado, intentando con Maven Wrapper..."
    
    # Intentar con Maven Wrapper
    if (Test-Path "mvnw.cmd") {
        Write-Host "Usando Maven Wrapper..."
        cmd /c "mvnw.cmd clean compile"
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Compilación exitosa con Maven Wrapper!"
            cmd /c "mvnw.cmd spring-boot:run"
        } else {
            Write-Error "Error en la compilación con Maven Wrapper"
            exit 1
        }
    } else {
        Write-Error "No se encontró Maven ni Maven Wrapper"
        exit 1
    }
}
