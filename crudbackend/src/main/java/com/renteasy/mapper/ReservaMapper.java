package com.renteasy.mapper;

import com.renteasy.dto.ReservaCreateDTO;
import com.renteasy.dto.ReservaDTO;
import com.renteasy.model.Reserva;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

@Component
public class ReservaMapper {

    public ReservaDTO toDto(Reserva reserva) {
        ReservaDTO dto = new ReservaDTO();
        dto.setId(reserva.getId());
        dto.setFechaInicio(reserva.getFechaInicio());
        dto.setFechaFin(reserva.getFechaFin());
        dto.setMontoTotal(reserva.getMontoTotal());
        dto.setEstado(reserva.getEstado());
        dto.setFechaCreacion(reserva.getFechaCreacion());
        dto.setComentarios(reserva.getComentarios());
        dto.setFechaConfirmacion(reserva.getFechaConfirmacion());
        dto.setFechaCancelacion(reserva.getFechaCancelacion());
        dto.setMotivoCancelacion(reserva.getMotivoCancelacion());

        // Información del usuario
        if (reserva.getUsuario() != null) {
            dto.setUsuarioId(reserva.getUsuario().getId());
            dto.setUsuarioNombre(reserva.getUsuario().getNombre());
            dto.setUsuarioEmail(reserva.getUsuario().getEmail());
        }

        // Información de la propiedad
        if (reserva.getPropiedad() != null) {
            dto.setPropiedadId(reserva.getPropiedad().getId());
            dto.setPropiedadTitulo(reserva.getPropiedad().getTitulo());
            dto.setPropiedadCiudad(reserva.getPropiedad().getCiudad());
            dto.setPropiedadDireccion(reserva.getPropiedad().getDireccion());
            dto.setPropiedadPrecioMensual(reserva.getPropiedad().getPrecioMensual());
        }

        // Calcular días de estadía
        if (reserva.getFechaInicio() != null && reserva.getFechaFin() != null) {
            dto.setDiasEstadia(ChronoUnit.DAYS.between(reserva.getFechaInicio(), reserva.getFechaFin()) + 1);
        }

        return dto;
    }

    public Reserva toEntity(ReservaCreateDTO dto) {
        Reserva reserva = new Reserva();
        reserva.setFechaInicio(dto.getFechaInicio());
        reserva.setFechaFin(dto.getFechaFin());
        reserva.setComentarios(dto.getComentarios());
        // usuario, propiedad y montoTotal se asignan en el servicio
        return reserva;
    }

    public void updateEntity(Reserva existing, ReservaCreateDTO dto) {
        existing.setFechaInicio(dto.getFechaInicio());
        existing.setFechaFin(dto.getFechaFin());
        existing.setComentarios(dto.getComentarios());
        // El monto total se recalcula en el servicio si cambian las fechas
    }
}
