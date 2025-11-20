# Instrucciones para Actualizar las Dependencias JWT

## Problema
Las dependencias JWT no se han descargado todavía, por lo que el proyecto muestra errores de compilación relacionados con `io.jsonwebtoken`.

## Solución

### Opción 1: Usando Maven (Recomendado)

1. Abre una terminal en la carpeta del proyecto: `C:\LP_II\Backend Renteasy\crudbackend`

2. Ejecuta los siguientes comandos en orden:

```bash
# Limpiar el proyecto
mvn clean

# Descargar dependencias
mvn dependency:resolve

# Compilar el proyecto
mvn compile
```

### Opción 2: Usando el wrapper de Maven

Si tienes el `mvnw` (Maven Wrapper) en el proyecto:

```bash
# Windows
.\mvnw.cmd clean
.\mvnw.cmd dependency:resolve
.\mvnw.cmd compile

# Linux/Mac
./mvnw clean
./mvnw dependency:resolve
./mvnw compile
```

### Opción 3: Usando un IDE (IntelliJ IDEA, Eclipse, VS Code)

1. **IntelliJ IDEA:**
   - Haz clic derecho en el archivo `pom.xml`
   - Selecciona "Maven" → "Reload project"
   - O ve a "File" → "Invalidate Caches / Restart"

2. **Eclipse:**
   - Haz clic derecho en el proyecto
   - Selecciona "Maven" → "Update Project"
   - Marca "Force Update of Snapshots/Releases"

3. **VS Code:**
   - Abre la paleta de comandos (Ctrl+Shift+P)
   - Ejecuta "Java: Clean Java Language Server Workspace"
   - Luego "Java: Reload Projects"

### Verificar que las dependencias se descargaron

Después de ejecutar los comandos, verifica que las dependencias JWT estén en:
- `C:\Users\<TuUsuario>\.m2\repository\io\jsonwebtoken\`

O verifica en tu IDE que las dependencias aparezcan en el classpath.

### Si el problema persiste

1. Verifica que Maven esté instalado correctamente:
   ```bash
   mvn --version
   ```

2. Limpia el caché de Maven:
   ```bash
   mvn dependency:purge-local-repository
   ```

3. Verifica la conexión a internet (Maven necesita descargar las dependencias)

4. Revisa el archivo `pom.xml` para asegurarte de que las dependencias estén correctamente configuradas

## Dependencias JWT Configuradas

Las siguientes dependencias están configuradas en el `pom.xml`:

- `jjwt-api` versión 0.11.5
- `jjwt-impl` versión 0.11.5 (runtime)
- `jjwt-jackson` versión 0.11.5 (runtime)

Estas versiones son compatibles con Spring Boot 3.2.0.





