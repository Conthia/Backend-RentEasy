# 📱 Ejemplos de Código Frontend - Angular

## 🎯 Interceptores para Angular

### 1️⃣ url.interceptor.ts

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

---

### 2️⃣ token.interceptor.ts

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

---

### 3️⃣ error.interceptor.ts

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

---

### 4️⃣ app.config.ts (Angular 17+)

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

---

### 5️⃣ app.module.ts (Angular < 17)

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

### 6️⃣ environment.ts

**Ubicación**: `src/environments/environment.ts`

```typescript
export const environment = {
  production: false,
  url: 'http://localhost:8080'  // URL del backend
};
```

---

### 7️⃣ auth.service.ts (Ejemplo)

**Ubicación**: `src/app/services/auth.service.ts`

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface JwtResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  nombre: string;
  apellido?: string;
  telefono?: string;
  roles: string[];
}

export interface MessageResponse {
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly TOKEN_KEY = 'token';
  private readonly USER_KEY = 'currentUser';

  constructor(private http: HttpClient) {}

  login(credentials: LoginRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>('/api/auth/login', credentials).pipe(
      tap(response => {
        // Guardar token y usuario en localStorage
        localStorage.setItem(this.TOKEN_KEY, response.token);
        localStorage.setItem(this.USER_KEY, JSON.stringify(response));
      })
    );
  }

  register(userData: any): Observable<MessageResponse> {
    return this.http.post<MessageResponse>('/api/auth/register', userData);
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  getCurrentUser(): JwtResponse | null {
    const userStr = localStorage.getItem(this.USER_KEY);
    return userStr ? JSON.parse(userStr) : null;
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  hasRole(role: string): boolean {
    const user = this.getCurrentUser();
    return user ? user.roles.includes(role) : false;
  }
}
```

---

## 📋 Checklist de Implementación Frontend

- [ ] Crear carpeta `src/app/interceptors/`
- [ ] Crear `url.interceptor.ts`
- [ ] Crear `token.interceptor.ts`
- [ ] Crear `error.interceptor.ts`
- [ ] Configurar `app.config.ts` o `app.module.ts` con los interceptores
- [ ] Configurar `environment.ts` con la URL del backend
- [ ] Implementar `AuthService` con método `getToken()`
- [ ] Probar que los interceptores funcionan correctamente

---

## 🔍 Verificación

1. **Verificar URL Interceptor**:
   - Haz una petición: `this.http.get('/api/propiedades')`
   - Verifica en Network que la URL completa es: `http://localhost:8080/api/propiedades`

2. **Verificar Token Interceptor**:
   - Haz login
   - Haz una petición protegida: `this.http.get('/api/usuarios')`
   - Verifica en Network que el header `Authorization: Bearer <token>` está presente

3. **Verificar Error Interceptor**:
   - Intenta acceder sin token → Debe redirigir a `/login`
   - Intenta acceder con token inválido → Debe mostrar mensaje y limpiar localStorage

---

## ✅ Resumen

Con estos interceptores configurados en Angular:
- ✅ Todas las peticiones usarán la URL base del backend automáticamente
- ✅ Todas las peticiones incluirán el token JWT automáticamente
- ✅ Todos los errores HTTP se manejarán de forma centralizada



