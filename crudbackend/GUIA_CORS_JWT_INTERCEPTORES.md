# 🎯 Guía Práctica: Configuración CORS + JWT + Interceptores (Spring Boot + Angular)

## 📋 Objetivo

Configurar correctamente CORS, autenticación JWT e interceptores para que Angular y Spring Boot trabajen juntos sin errores de CORS o autenticación.

---

## 📦 Backend - Spring Boot

### 1️⃣ CorsConfig.java - Configuración de CORS

**Ubicación**: `src/main/java/com/renteasy/config/CorsConfig.java`

Ya está implementado en `SecurityConfig.java` con la configuración correcta.

#### 📝 Explicación de la configuración:

| Configuración | ¿Qué hace? | ¿Por qué es importante? |
|--------------|------------|-------------------------|
| `setAllowedOrigins` | Define qué URLs pueden acceder al API | Sin esto, el navegador bloquea peticiones desde Angular |
| `setAllowedMethods` | Define qué métodos HTTP están permitidos | `OPTIONS` es crítico para preflight requests |
| `setAllowedHeaders` | Define qué headers puede enviar el cliente | `Authorization` es necesario para JWT |
| `setExposedHeaders` | Define qué headers puede leer el cliente | Permite leer el token de respuesta |
| `setAllowCredentials(true)` | Permite enviar cookies y auth headers | Necesario para JWT en header Authorization |
| `setMaxAge(3600L)` | Tiempo de caché de preflight (1 hora) | Reduce peticiones OPTIONS repetitivas |

### 2️⃣ SecurityConfig.java - Habilitar CORS en Spring Security

**Ubicación**: `src/main/java/com/renteasy/config/SecurityConfig.java`

✅ **Ya está configurado correctamente**:

```java
.cors(cors -> cors.configurationSource(corsConfigurationSource()))
```

**🔑 Punto clave**: Sin esta línea, aunque tengas `CorsConfig.java`, Spring Security bloqueará las peticiones CORS.

---

## 🅰️ Frontend - Angular

### 3️⃣ url.interceptor.ts - Interceptor de URL Base

**Ubicación**: `src/app/interceptors/url.interceptor.ts`

```typescript
import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

export const urlInterceptor: HttpInterceptorFn = (req, next) => {
  // Solo modificar URLs relativas (que no empiezan con http)
  if (!req.url.startsWith('http')) {
    const apiUrl = environment.url || 'http://localhost:8080';
    const modifiedReq = req.clone({
      url: `${apiUrl}${req.url}`
    });
    return next(modifiedReq);
  }
  return next(req);
};
```

#### 📝 Explicación:

- **¿Qué hace?** Agrega `http://localhost:8080` antes de rutas relativas
- **¿Por qué?** Para no escribir la URL completa en cada servicio
- **Ventaja**: Cambias el `environment.url` y toda la app se actualiza

**Ejemplo de uso en servicios**:

```typescript
// ❌ Sin interceptor (tienes que escribir la URL completa)
this.http.post('http://localhost:8080/api/auth/login', data)

// ✅ Con interceptor (solo escribes la ruta)
this.http.post('/api/auth/login', data)
```

### 4️⃣ token.interceptor.ts - Interceptor de Token JWT

**Ubicación**: `src/app/interceptors/token.interceptor.ts`

```typescript
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const tokenInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const token = authService.getToken();

  if (token) {
    const clonedRequest = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    return next(clonedRequest);
  }

  return next(req);
};
```

#### 📝 Explicación:

- **¿Qué hace?** Agrega el token JWT a **TODAS** las peticiones HTTP automáticamente
- **¿Cuándo se ejecuta?** En cada petición que haga `HttpClient`
- **Formato**: `Authorization: Bearer <token>`
- **Ventaja**: No tienes que agregar el header manualmente en cada servicio

**Ejemplo**:

```typescript
// Sin interceptor (tienes que agregar el header manualmente)
this.http.get('/api/usuarios', {
  headers: { Authorization: `Bearer ${token}` }
})

// Con interceptor (se agrega automáticamente)
this.http.get('/api/usuarios') // ✅ Ya incluye el token
```

### 5️⃣ error.interceptor.ts - Interceptor de Manejo de Errores

**Ubicación**: `src/app/interceptors/error.interceptor.ts`

```typescript
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = '';

      if (error.error instanceof ErrorEvent) {
        // Error del cliente
        errorMessage = `Error: ${error.error.message}`;
      } else {
        // Error del servidor
        switch (error.status) {
          case 401:
            errorMessage = 'No autorizado. Por favor inicia sesión.';
            // Limpiar token y redirigir al login
            localStorage.removeItem('token');
            localStorage.removeItem('currentUser');
            router.navigate(['/login']);
            break;

          case 403:
            errorMessage = 'Acceso prohibido. No tienes permisos para esta acción.';
            break;

          case 404:
            errorMessage = 'Recurso no encontrado.';
            break;

          case 500:
            errorMessage = 'Error interno del servidor. Por favor intenta más tarde.';
            break;

          default:
            errorMessage = `Error ${error.status}: ${error.message}`;
        }
      }

      console.error('Error capturado por interceptor:', errorMessage);
      
      // Mostrar mensaje al usuario (opcional)
      // alert(errorMessage);

      return throwError(() => new Error(errorMessage));
    })
  );
};
```

#### 📝 Explicación:

- **¿Qué hace?** Captura todos los errores HTTP y los maneja de forma centralizada
- **401**: Token inválido o expirado → Limpia token y redirige a `/login`
- **403**: Usuario sin permisos → Muestra mensaje
- **404/500**: Errores del servidor → Log y mensaje
- **Ventaja**: No necesitas `try-catch` en cada servicio

### 6️⃣ app.config.ts - Configuración de Interceptores (Angular 17+)

**Ubicación**: `src/app/app.config.ts`

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';

// Importar interceptores
import { urlInterceptor } from './interceptors/url.interceptor';
import { tokenInterceptor } from './interceptors/token.interceptor';
import { errorInterceptor } from './interceptors/error.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(
      withInterceptors([
        urlInterceptor,      // 1. Primero modifica la URL
        tokenInterceptor,    // 2. Luego agrega el token
        errorInterceptor     // 3. Finalmente maneja errores
      ])
    ),
    // ... otros providers
  ],
};
```

### 7️⃣ app.module.ts - Configuración de Interceptores (Angular < 17)

**Ubicación**: `src/app/app.module.ts`

```typescript
import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Importar interceptores (si usas clases en lugar de funciones)
import { UrlInterceptor } from './interceptors/url.interceptor';
import { TokenInterceptor } from './interceptors/token.interceptor';
import { ErrorInterceptor } from './interceptors/error.interceptor';

@NgModule({
  declarations: [
    AppComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: UrlInterceptor,
      multi: true
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: TokenInterceptor,
      multi: true
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ErrorInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
```

---

## 📋 Checklist de Implementación

### ✅ Backend (Spring Boot)

- [x] **CORS configurado** en `SecurityConfig.java`
- [x] **CORS habilitado** en Spring Security (`.cors(cors -> ...)`)
- [x] **Orígenes permitidos** especificados (localhost:4200, etc.)
- [x] **Headers permitidos** incluyen `Authorization`
- [x] **Credentials permitidos** (`allowCredentials: true`)

### ⚠️ Frontend (Angular) - **A implementar**

- [ ] **url.interceptor.ts** creado y configurado
- [ ] **token.interceptor.ts** creado y configurado
- [ ] **error.interceptor.ts** creado y configurado
- [ ] **Interceptores registrados** en `app.config.ts` o `app.module.ts`
- [ ] **AuthService** con método `getToken()` implementado
- [ ] **environment.ts** con `url: 'http://localhost:8080'` configurado

---

## 🔍 Verificación

### 1. Verificar CORS en el navegador:

1. Abre **DevTools (F12)** → **Network**
2. Haz una petición al backend
3. Verifica los headers de respuesta:
   - `Access-Control-Allow-Origin: http://localhost:4200`
   - `Access-Control-Allow-Credentials: true`
   - `Access-Control-Allow-Headers: Authorization`

### 2. Verificar Token JWT:

1. Haz login desde el frontend
2. Verifica que el token se guarda en `localStorage`
3. Haz una petición protegida
4. Verifica en **Network** que el header `Authorization: Bearer <token>` se envía

### 3. Verificar Manejo de Errores:

1. Intenta acceder sin token → Debe redirigir a `/login`
2. Intenta acceder con token inválido → Debe mostrar mensaje y redirigir
3. Intenta acceder sin permisos → Debe mostrar mensaje 403

---

## 📚 Archivos de Referencia

### Backend:
- ✅ `src/main/java/com/renteasy/config/SecurityConfig.java` - Configuración de CORS y Security
- ✅ `src/main/java/com/renteasy/security/jwt/JwtAuthenticationFilter.java` - Filtro JWT

### Frontend (a crear):
- ⚠️ `src/app/interceptors/url.interceptor.ts`
- ⚠️ `src/app/interceptors/token.interceptor.ts`
- ⚠️ `src/app/interceptors/error.interceptor.ts`
- ⚠️ `src/app/services/auth.service.ts` (con método `getToken()`)
- ⚠️ `src/environments/environment.ts` (con `url: 'http://localhost:8080'`)

---

## 🎯 Orden de Ejecución de Interceptores

Los interceptores se ejecutan en este orden:

1. **url.interceptor** → Agrega la URL base (`http://localhost:8080`)
2. **token.interceptor** → Agrega el token JWT (`Authorization: Bearer <token>`)
3. **error.interceptor** → Maneja errores de respuesta

**Ejemplo de flujo**:

```
Petición: /api/propiedades
    ↓
1. url.interceptor → http://localhost:8080/api/propiedades
    ↓
2. token.interceptor → Authorization: Bearer eyJhbGciOi...
    ↓
3. Se envía al backend
    ↓
4. error.interceptor → Maneja respuesta/errores
```

---

## ✅ Resumen

- ✅ **Backend**: CORS ya está configurado correctamente en `SecurityConfig.java`
- ⚠️ **Frontend**: Necesitas crear los 3 interceptores y registrarlos
- ✅ **JWT**: Ya está implementado en el backend
- ⚠️ **AuthService**: Necesitas implementar `getToken()` que retorne el token del `localStorage`

Una vez implementados los interceptores en el frontend, toda la comunicación entre Angular y Spring Boot funcionará correctamente con autenticación JWT automática.



