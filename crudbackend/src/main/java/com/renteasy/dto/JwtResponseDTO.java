package com.renteasy.dto;

import java.util.List;

/**
 * DTO para la respuesta después de un login exitoso
 */
public class JwtResponseDTO {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private String nombre;
    private String apellido;
    private String telefono;
    private List<String> roles;

    // Constructor por defecto
    public JwtResponseDTO() {
    }

    // Constructor completo
    public JwtResponseDTO(String token, Long id, String username, String email,
                         String nombre, String apellido, List<String> roles) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.nombre = nombre;
        this.apellido = apellido;
        this.roles = roles;
    }

    // Builder pattern para facilitar la construcción
    public static JwtResponseDTOBuilder builder() {
        return new JwtResponseDTOBuilder();
    }

    // Getters y Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    // Builder class
    public static class JwtResponseDTOBuilder {
        private String token;
        private String type = "Bearer";
        private Long id;
        private String username;
        private String email;
        private String nombre;
        private String apellido;
        private String telefono;
        private List<String> roles;

        JwtResponseDTOBuilder() {
        }

        public JwtResponseDTOBuilder token(String token) {
            this.token = token;
            return this;
        }

        public JwtResponseDTOBuilder type(String type) {
            this.type = type;
            return this;
        }

        public JwtResponseDTOBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public JwtResponseDTOBuilder username(String username) {
            this.username = username;
            return this;
        }

        public JwtResponseDTOBuilder email(String email) {
            this.email = email;
            return this;
        }

        public JwtResponseDTOBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public JwtResponseDTOBuilder apellido(String apellido) {
            this.apellido = apellido;
            return this;
        }

        public JwtResponseDTOBuilder telefono(String telefono) {
            this.telefono = telefono;
            return this;
        }

        public JwtResponseDTOBuilder roles(List<String> roles) {
            this.roles = roles;
            return this;
        }

        public JwtResponseDTO build() {
            JwtResponseDTO response = new JwtResponseDTO();
            response.setToken(this.token);
            response.setType(this.type);
            response.setId(this.id);
            response.setUsername(this.username);
            response.setEmail(this.email);
            response.setNombre(this.nombre);
            response.setApellido(this.apellido);
            response.setTelefono(this.telefono);
            response.setRoles(this.roles);
            return response;
        }
    }
}

