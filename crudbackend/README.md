# 🏠 RentEasy Backend - Spring Boot + MySQL

API REST completa para la gestión de propiedades en alquiler con sistema de reservas, reseñas y usuarios.

## 📋 Requisitos Previos

- ✅ Java 17 o superior
- ✅ MySQL instalado y corriendo
- ✅ Maven (incluido con IntelliJ)

## 🗄️ Configuración de Base de Datos

1. **Crear la base de datos en MySQL:**
```sql
CREATE DATABASE renteasy_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **Verificar conexión:**
- Usuario: `root`
- Contraseña: (vacía por defecto)
- Puerto: `3306`

## 🏃‍♂️ Ejecutar la Aplicación

1. **En IntelliJ IDEA:**
   - Abre el proyecto
   - Ejecuta `RentEasyApplication.java`
   - Espera el mensaje: `Tomcat started on port 8080`

2. **Verificar que funciona:**
   - Abre: http://localhost:8080/api/propiedades
   - Deberías ver: `[]` (lista vacía)

## 🌐 Endpoints Principales

### 🏠 Propiedades
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/propiedades` | Listar propiedades (paginado) |
| GET | `/api/propiedades/{id}` | Obtener propiedad por ID |
| POST | `/api/propiedades` | Crear nueva propiedad |
| PUT | `/api/propiedades/{id}` | Actualizar propiedad |
| DELETE | `/api/propiedades/{id}` | Eliminar propiedad |
| GET | `/api/propiedades/buscar/ciudad` | Buscar por ciudad |
| GET | `/api/propiedades/buscar/avanzada` | Búsqueda avanzada |

### 👥 Usuarios
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/usuarios` | Listar usuarios |
| POST | `/api/usuarios/register` | Registrar usuario |
| POST | `/api/usuarios/login` | Iniciar sesión |
| PUT | `/api/usuarios/{id}` | Actualizar usuario |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario |

### 📅 Reservas
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/reservas` | Listar reservas |
| POST | `/api/reservas` | Crear reserva |
| PUT | `/api/reservas/{id}/confirmar` | Confirmar reserva |
| PUT | `/api/reservas/{id}/cancelar` | Cancelar reserva |
| GET | `/api/reservas/disponibilidad` | Verificar disponibilidad |

### ⭐ Reseñas
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/resenas` | Listar reseñas |
| POST | `/api/resenas` | Crear reseña |
| PUT | `/api/resenas/{id}` | Actualizar reseña |
| GET | `/api/resenas/propiedad/{id}` | Reseñas de una propiedad |

## 🧪 Probar con Postman

### 1. Registrar Usuario (POST)
```
URL: http://localhost:8080/api/usuarios/register
Method: POST
Headers: Content-Type: application/json
Body:
{
  "nombre": "Juan Pérez",
  "email": "juan@example.com",
  "password": "123456",
  "telefono": "123456789",
  "rol": "PROPIETARIO"
}
```

### 2. Crear Propiedad (POST)
```
URL: http://localhost:8080/api/propiedades
Method: POST
Headers: Content-Type: application/json
Body:
{
  "titulo": "Apartamento Moderno en el Centro",
  "descripcion": "Hermoso apartamento de 2 habitaciones en el centro de la ciudad",
  "ciudad": "Madrid",
  "direccion": "Calle Gran Vía 123",
  "precioMensual": 1500.0,
  "numHabitaciones": 2,
  "numBanos": 2,
  "metrosCuadrados": 80,
  "tipoPropiedad": "APARTAMENTO",
  "propietarioId": 1,
  "imagenUrls": ["url1.jpg", "url2.jpg"]
}
```

### 3. Crear Reserva (POST)
```
URL: http://localhost:8080/api/reservas
Method: POST
Headers: Content-Type: application/json
Body:
{
  "fechaInicio": "2024-01-01",
  "fechaFin": "2024-01-31",
  "usuarioId": 2,
  "propiedadId": 1,
  "comentarios": "Reserva para vacaciones"
}
```

## 📁 Estructura del Proyecto

```
src/main/java/com/renteasy/
├── RentEasyApplication.java            # Punto de entrada
├── config/
│   ├── SecurityConfig.java            # Configuración de seguridad
│   └── AppConfig.java                 # Configuración general
├── controller/
│   ├── PropiedadController.java       # Endpoints de propiedades
│   ├── UsuarioController.java         # Endpoints de usuarios
│   ├── ReservaController.java         # Endpoints de reservas
│   └── ResenaController.java          # Endpoints de reseñas
├── dto/
│   ├── PropiedadDTO.java             # DTOs de propiedades
│   ├── UsuarioDTO.java               # DTOs de usuarios
│   ├── ReservaDTO.java               # DTOs de reservas
│   └── ResenaDTO.java                # DTOs de reseñas
├── exception/
│   ├── GlobalExceptionHandler.java   # Manejo global de errores
│   ├── ResourceNotFoundException.java # Excepción de recurso no encontrado
│   ├── BusinessException.java        # Excepción de negocio
│   └── ValidationException.java      # Excepción de validación
├── mapper/
│   ├── PropiedadMapper.java          # Mappers de propiedades
│   ├── UsuarioMapper.java            # Mappers de usuarios
│   ├── ReservaMapper.java            # Mappers de reservas
│   └── ResenaMapper.java             # Mappers de reseñas
├── model/
│   ├── Usuario.java                  # Entidad Usuario
│   ├── Propiedad.java                # Entidad Propiedad
│   ├── Imagen.java                   # Entidad Imagen
│   ├── Reserva.java                  # Entidad Reserva
│   ├── Resena.java                   # Entidad Resena
│   ├── Rol.java                      # Enum Rol
│   ├── EstadoReserva.java            # Enum EstadoReserva
│   └── TipoPropiedad.java            # Enum TipoPropiedad
├── repository/
│   ├── UsuarioRepository.java        # Repositorio de usuarios
│   ├── PropiedadRepository.java      # Repositorio de propiedades
│   ├── ImagenRepository.java         # Repositorio de imágenes
│   ├── ReservaRepository.java        # Repositorio de reservas
│   └── ResenaRepository.java         # Repositorio de reseñas
├── service/
│   ├── UsuarioService.java           # Interfaz de servicio de usuarios
│   ├── PropiedadService.java         # Interfaz de servicio de propiedades
│   ├── ReservaService.java           # Interfaz de servicio de reservas
│   ├── ResenaService.java            # Interfaz de servicio de reseñas
│   └── impl/
│       ├── UsuarioServiceImpl.java   # Implementación de usuarios
│       ├── PropiedadServiceImpl.java # Implementación de propiedades
│       ├── ReservaServiceImpl.java   # Implementación de reservas
│       └── ResenaServiceImpl.java    # Implementación de reseñas
└── util/
    └── (utilidades futuras)
```

## 🔧 Configuración

- **Puerto:** 8080
- **Base de datos:** MySQL (renteasy_db)
- **CORS:** Habilitado para http://localhost:4200 (Angular)
- **Seguridad:** Spring Security con BCrypt
- **Validaciones:** Automáticas con Bean Validation

## ✅ Características Implementadas

### 🏠 Gestión de Propiedades
- ✅ CRUD completo de propiedades
- ✅ Búsqueda avanzada (ciudad, precio, habitaciones, tipo)
- ✅ Gestión de imágenes
- ✅ Filtros de disponibilidad
- ✅ Estadísticas y contadores

### 👥 Gestión de Usuarios
- ✅ Registro e inicio de sesión
- ✅ Roles (ADMIN, PROPIETARIO, INQUILINO)
- ✅ Gestión de cuentas (activar/desactivar)
- ✅ Cambio de contraseñas con BCrypt
- ✅ Validaciones de email único

### 📅 Sistema de Reservas
- ✅ Creación de reservas con validaciones
- ✅ Estados (PENDIENTE, CONFIRMADA, CANCELADA)
- ✅ Verificación de disponibilidad
- ✅ Cálculo automático de montos
- ✅ Gestión de conflictos de fechas

### ⭐ Sistema de Reseñas
- ✅ Reseñas con puntuación (1-5)
- ✅ Validación de usuarios que pueden reseñar
- ✅ Gestión de visibilidad y verificación
- ✅ Cálculo de puntuaciones promedio
- ✅ Ordenamiento por fecha y puntuación

### 🔒 Seguridad y Validaciones
- ✅ Encriptación de contraseñas con BCrypt
- ✅ Validaciones de datos con Bean Validation
- ✅ Manejo global de errores
- ✅ CORS configurado para frontend
- ✅ Excepciones personalizadas

## 🎯 Próximos Pasos

1. ✅ Backend completado
2. 🔄 Conectar con Angular
3. 🎨 Crear interfaz de usuario
4. 🔐 Implementar JWT para autenticación
5. 📧 Agregar notificaciones por email
6. 📊 Dashboard de estadísticas
7. 🚀 Desplegar aplicación

¡Tu API REST RentEasy está lista para conectarse con Angular! 🚀


