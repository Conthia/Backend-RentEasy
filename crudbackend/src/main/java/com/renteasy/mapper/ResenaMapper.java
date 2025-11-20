package com.renteasy.mapper;

import com.renteasy.dto.ResenaCreateDTO;
import com.renteasy.dto.ResenaDTO;
import com.renteasy.model.Resena;
import org.springframework.stereotype.Component;

@Component
public class ResenaMapper {

    public ResenaDTO toDto(Resena resena) {
        ResenaDTO dto = new ResenaDTO();
        dto.setId(resena.getId());
        dto.setComentario(resena.getComentario());
        dto.setPuntuacion(resena.getPuntuacion());
        dto.setFecha(resena.getFecha());
        dto.setFechaCreacion(resena.getFechaCreacion());
        dto.setVerificada(resena.getVerificada());
        dto.setVisible(resena.getVisible());

        // Información del usuario
        if (resena.getUsuario() != null) {
            dto.setUsuarioId(resena.getUsuario().getId());
            dto.setUsuarioNombre(resena.getUsuario().getNombre());
        }

        // Información de la propiedad
        if (resena.getPropiedad() != null) {
            dto.setPropiedadId(resena.getPropiedad().getId());
            dto.setPropiedadTitulo(resena.getPropiedad().getTitulo());
            dto.setPropiedadCiudad(resena.getPropiedad().getCiudad());
        }

        return dto;
    }

    public Resena toEntity(ResenaCreateDTO dto) {
        Resena resena = new Resena();
        resena.setComentario(dto.getComentario());
        resena.setPuntuacion(dto.getPuntuacion());
        // usuario y propiedad se asignan en el servicio
        return resena;
    }

    public void updateEntity(Resena existing, ResenaCreateDTO dto) {
        existing.setComentario(dto.getComentario());
        existing.setPuntuacion(dto.getPuntuacion());
    }
}
