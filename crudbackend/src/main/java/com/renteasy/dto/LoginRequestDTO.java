package com.renteasy.dto;

/**
 * DTO para las solicitudes de inicio de sesión
 * Se utiliza en /api/auth/login
 * Ahora usa email en lugar de username
 */
public class LoginRequestDTO {
    private String email;
    private String password;

    // Constructor por defecto
    public LoginRequestDTO() {
    }

    // Constructor con parámetros
    public LoginRequestDTO(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getters y Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}



