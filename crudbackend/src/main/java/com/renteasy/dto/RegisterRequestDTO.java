package com.renteasy.dto;

import java.util.Set;

/**
 * DTO para las solicitudes de registro de usuario
 * Se utiliza en /api/auth/register
 */
public class RegisterRequestDTO {
    private String username;
    private String email;
    private String password;
    private String nombre;
    private String apellido;
    private String telefono;
    
    // Lista de roles opcionales (ejemplo: ["admin", "propietario", "inquilino"])
    private Set<String> roles;

    // Constructor por defecto
    public RegisterRequestDTO() {
    }

    // Getters y Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}

