package com.renteasy.repository;

import com.renteasy.model.EstadoReserva;
import com.renteasy.model.Reserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
    List<Reserva> findByUsuarioId(Long usuarioId);
    
    List<Reserva> findByPropiedadId(Long propiedadId);
    
    List<Reserva> findByEstado(EstadoReserva estado);
    
    Page<Reserva> findByUsuarioId(Long usuarioId, Pageable pageable);
    
    Page<Reserva> findByPropiedadId(Long propiedadId, Pageable pageable);
    
    Page<Reserva> findByEstado(EstadoReserva estado, Pageable pageable);
    
    @Query("SELECT r FROM Reserva r WHERE r.propiedad.id = :propiedadId AND r.estado = :estado")
    List<Reserva> findByPropiedadIdAndEstado(@Param("propiedadId") Long propiedadId, @Param("estado") EstadoReserva estado);
    
    @Query("SELECT r FROM Reserva r WHERE r.usuario.id = :usuarioId AND r.propiedad.id = :propiedadId")
    List<Reserva> findByUsuarioIdAndPropiedadId(@Param("usuarioId") Long usuarioId, @Param("propiedadId") Long propiedadId);
    
    @Query("SELECT r FROM Reserva r WHERE r.propiedad.id = :propiedadId AND r.estado IN :estados")
    List<Reserva> findByPropiedadIdAndEstadoIn(@Param("propiedadId") Long propiedadId, @Param("estados") List<EstadoReserva> estados);
    
    @Query("SELECT r FROM Reserva r WHERE r.fechaInicio <= :fecha AND r.fechaFin >= :fecha AND r.estado = :estado")
    List<Reserva> findActiveReservationsByDate(@Param("fecha") LocalDate fecha, @Param("estado") EstadoReserva estado);
    
    @Query("SELECT r FROM Reserva r WHERE r.propiedad.id = :propiedadId AND r.fechaInicio <= :fechaFin AND r.fechaFin >= :fechaInicio AND r.estado IN :estados")
    List<Reserva> findConflictingReservations(@Param("propiedadId") Long propiedadId, 
                                            @Param("fechaInicio") LocalDate fechaInicio, 
                                            @Param("fechaFin") LocalDate fechaFin, 
                                            @Param("estados") List<EstadoReserva> estados);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.usuario.id = :usuarioId")
    Long countByUsuarioId(@Param("usuarioId") Long usuarioId);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.propiedad.id = :propiedadId")
    Long countByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.estado = :estado")
    Long countByEstado(@Param("estado") EstadoReserva estado);
    
    @Query("SELECT r FROM Reserva r WHERE r.fechaCreacion >= :fechaInicio AND r.fechaCreacion <= :fechaFin")
    List<Reserva> findByFechaCreacionBetween(@Param("fechaInicio") LocalDate fechaInicio, @Param("fechaFin") LocalDate fechaFin);
    
    @Query("SELECT r FROM Reserva r WHERE r.fechaInicio >= :fechaInicio AND r.fechaInicio <= :fechaFin")
    List<Reserva> findByFechaInicioBetween(@Param("fechaInicio") LocalDate fechaInicio, @Param("fechaFin") LocalDate fechaFin);
    
    @Query("SELECT SUM(r.montoTotal) FROM Reserva r WHERE r.propiedad.id = :propiedadId AND r.estado = :estado")
    Double sumMontoTotalByPropiedadIdAndEstado(@Param("propiedadId") Long propiedadId, @Param("estado") EstadoReserva estado);
    
    @Query("SELECT SUM(r.montoTotal) FROM Reserva r WHERE r.usuario.id = :usuarioId AND r.estado = :estado")
    Double sumMontoTotalByUsuarioIdAndEstado(@Param("usuarioId") Long usuarioId, @Param("estado") EstadoReserva estado);
    
    // Historial: reservas canceladas o con fecha fin pasada
    @Query("SELECT r FROM Reserva r WHERE r.estado = :estadoCancelada OR r.fechaFin < :fechaActual")
    List<Reserva> findHistorialReservas(@Param("estadoCancelada") EstadoReserva estadoCancelada, 
                                        @Param("fechaActual") LocalDate fechaActual);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.estado = :estadoCancelada OR r.fechaFin < :fechaActual")
    Long countHistorialReservas(@Param("estadoCancelada") EstadoReserva estadoCancelada, 
                                @Param("fechaActual") LocalDate fechaActual);
    
    // Historial por usuario
    @Query("SELECT r FROM Reserva r WHERE r.usuario.id = :usuarioId AND (r.estado = :estadoCancelada OR r.fechaFin < :fechaActual)")
    List<Reserva> findHistorialReservasByUsuario(@Param("usuarioId") Long usuarioId,
                                                  @Param("estadoCancelada") EstadoReserva estadoCancelada,
                                                  @Param("fechaActual") LocalDate fechaActual);
    
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.usuario.id = :usuarioId AND (r.estado = :estadoCancelada OR r.fechaFin < :fechaActual)")
    Long countHistorialReservasByUsuario(@Param("usuarioId") Long usuarioId,
                                          @Param("estadoCancelada") EstadoReserva estadoCancelada,
                                          @Param("fechaActual") LocalDate fechaActual);
}