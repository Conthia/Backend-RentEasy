package com.renteasy.mapper;

import com.renteasy.dto.UsuarioCreateDTO;
import com.renteasy.dto.UsuarioDTO;
import com.renteasy.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioDTO toDto(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setUsername(usuario.getUsername());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setEmail(usuario.getEmail());
        dto.setTelefono(usuario.getTelefono());
        dto.setRol(usuario.getRol());
        dto.setFechaCreacion(usuario.getFechaCreacion());
        dto.setActivo(usuario.getActivo());

        // Contar totales
        dto.setTotalPropiedades(usuario.getPropiedades() != null ? usuario.getPropiedades().size() : 0);
        dto.setTotalReservas(usuario.getReservas() != null ? usuario.getReservas().size() : 0);
        dto.setTotalResenas(usuario.getResenas() != null ? usuario.getResenas().size() : 0);

        return dto;
    }

    public Usuario toEntity(UsuarioCreateDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setUsername(dto.getUsername());
        usuario.setNombre(dto.getNombre());
        usuario.setApellido(dto.getApellido());
        usuario.setEmail(dto.getEmail());
        usuario.setTelefono(dto.getTelefono());
        usuario.setRol(dto.getRol());
        usuario.setActivo(true);
        // passwordHash se asigna en el servicio después del hashing
        return usuario;
    }

    public void updateEntity(Usuario existing, UsuarioCreateDTO dto) {
        // No actualizar username (debe ser único e inmutable)
        existing.setNombre(dto.getNombre());
        existing.setApellido(dto.getApellido());
        existing.setTelefono(dto.getTelefono());
        existing.setRol(dto.getRol());
        
        // Solo actualizar email si es diferente
        if (!existing.getEmail().equals(dto.getEmail())) {
            existing.setEmail(dto.getEmail());
        }
        
        // Solo actualizar contraseña si se proporciona una nueva
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            // El hashing se hace en el servicio
            // existing.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
    }
}
