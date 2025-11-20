package com.renteasy.service;

import com.renteasy.dto.ReservaCreateDTO;
import com.renteasy.dto.ReservaDTO;
import com.renteasy.model.EstadoReserva;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface ReservaService {
    
    // Operaciones básicas CRUD
    List<ReservaDTO> listarTodas();
    Page<ReservaDTO> listarPaginado(int page, int size);
    ReservaDTO obtenerPorId(Long id);
    ReservaDTO crearReserva(ReservaCreateDTO dto);
    ReservaDTO actualizarReserva(Long id, ReservaCreateDTO dto);
    void eliminarReserva(Long id);
    
    // Búsquedas por usuario y propiedad
    List<ReservaDTO> buscarPorUsuario(Long usuarioId);
    Page<ReservaDTO> buscarPorUsuarioPaginado(Long usuarioId, int page, int size);
    List<ReservaDTO> buscarPorPropiedad(Long propiedadId);
    Page<ReservaDTO> buscarPorPropiedadPaginado(Long propiedadId, int page, int size);
    
    // Gestión de estados
    ReservaDTO confirmarReserva(Long id);
    ReservaDTO cancelarReserva(Long id, String motivo);
    ReservaDTO actualizarEstadoReserva(Long id, EstadoReserva nuevoEstado);
    List<ReservaDTO> buscarPorEstado(EstadoReserva estado);
    Page<ReservaDTO> buscarPorEstadoPaginado(EstadoReserva estado, int page, int size);
    
    // Búsquedas por fechas
    List<ReservaDTO> buscarPorFechas(LocalDate fechaInicio, LocalDate fechaFin);
    List<ReservaDTO> buscarPorFechaCreacion(LocalDate fechaInicio, LocalDate fechaFin);
    List<ReservaDTO> buscarReservasActivasPorFecha(LocalDate fecha);
    
    // Validaciones de disponibilidad
    boolean verificarDisponibilidad(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin);
    List<ReservaDTO> buscarConflictos(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin);
    boolean esFechaValida(LocalDate fechaInicio, LocalDate fechaFin);
    
    // Cálculos
    Double calcularMontoTotal(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin);
    Long calcularDiasEstadia(LocalDate fechaInicio, LocalDate fechaFin);
    
    // Estadísticas
    Long contarTotal();
    Long contarPorUsuario(Long usuarioId);
    Long contarPorPropiedad(Long propiedadId);
    Long contarPorEstado(EstadoReserva estado);
    Double sumarMontoTotalPorPropiedad(Long propiedadId, EstadoReserva estado);
    Double sumarMontoTotalPorUsuario(Long usuarioId, EstadoReserva estado);
    
    // Validaciones
    boolean existe(Long id);
    boolean puedeCancelar(Long id, Long usuarioId);
    boolean puedeConfirmar(Long id, Long usuarioId);
    
    // Historial de reservas (canceladas o con fecha fin pasada)
    List<ReservaDTO> buscarHistorial();
    Page<ReservaDTO> buscarHistorialPaginado(int page, int size);
    List<ReservaDTO> buscarHistorialPorUsuario(Long usuarioId);
    Page<ReservaDTO> buscarHistorialPorUsuarioPaginado(Long usuarioId, int page, int size);
    Long contarHistorial();
    Long contarHistorialPorUsuario(Long usuarioId);
    
    // Genera un contrato en PDF para una reserva
    byte[] generarContratoReservaPdf(Long reservaId);
}
