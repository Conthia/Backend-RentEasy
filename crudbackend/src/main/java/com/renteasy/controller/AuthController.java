package com.renteasy.controller;

import com.renteasy.dto.JwtResponseDTO;
import com.renteasy.dto.LoginRequestDTO;
import com.renteasy.dto.MessageResponseDTO;
import com.renteasy.dto.RegisterRequestDTO;
import com.renteasy.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para manejo de autenticación (login y registro)
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(originPatterns = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Endpoint de inicio de sesión
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        // 🔍 Logging para debug: ver qué está recibiendo el backend
        System.out.println("📥 LoginRequestDTO recibido:");
        System.out.println("   - email: " + (loginRequest.getEmail() != null ? loginRequest.getEmail() : "NULL"));
        System.out.println("   - password: " + (loginRequest.getPassword() != null ? "***" : "NULL"));
        
        // Validar que email no sea null
        if (loginRequest.getEmail() == null || loginRequest.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El campo 'email' es requerido");
        }
        
        JwtResponseDTO jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    /**
     * Endpoint de registro de usuario
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody RegisterRequestDTO registerRequest) {
        try {
            // 🔍 Logging para debug: ver qué está recibiendo el backend
            System.out.println("📥 RegisterRequestDTO recibido:");
            System.out.println("   - username: " + (registerRequest.getUsername() != null ? registerRequest.getUsername() : "NULL"));
            System.out.println("   - email: " + (registerRequest.getEmail() != null ? registerRequest.getEmail() : "NULL"));
            System.out.println("   - nombre: " + (registerRequest.getNombre() != null ? registerRequest.getNombre() : "NULL"));
            System.out.println("   - apellido: " + (registerRequest.getApellido() != null ? registerRequest.getApellido() : "NULL"));
            System.out.println("   - telefono: " + (registerRequest.getTelefono() != null ? registerRequest.getTelefono() : "NULL"));
            System.out.println("   - password: " + (registerRequest.getPassword() != null ? "***" : "NULL"));
            
            // Validar campos requeridos
            if (registerRequest.getEmail() == null || registerRequest.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("El campo 'email' es requerido");
            }
            if (registerRequest.getPassword() == null || registerRequest.getPassword().trim().isEmpty()) {
                throw new IllegalArgumentException("El campo 'password' es requerido");
            }
            if (registerRequest.getNombre() == null || registerRequest.getNombre().trim().isEmpty()) {
                throw new IllegalArgumentException("El campo 'nombre' es requerido");
            }
            
            String message = authService.registerUser(registerRequest);
            System.out.println("✅ Registro exitoso: " + message);
            return ResponseEntity.ok(new MessageResponseDTO(message));
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Error de validación: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.out.println("❌ Error en registro: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Verificar disponibilidad de username
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Boolean> checkUsername(@PathVariable String username) {
        boolean available = authService.isUsernameAvailable(username);
        return ResponseEntity.ok(available);
    }

    /**
     * Verificar disponibilidad de email
     */
    @GetMapping("/check-email/{email}")
    public ResponseEntity<Boolean> checkEmail(@PathVariable String email) {
        boolean available = authService.isEmailAvailable(email);
        return ResponseEntity.ok(available);
    }
}



