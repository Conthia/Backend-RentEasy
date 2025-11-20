package com.renteasy.repository;

import com.renteasy.model.Resena;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    
    List<Resena> findByPropiedadId(Long propiedadId);
    
    List<Resena> findByUsuarioId(Long usuarioId);
    
    List<Resena> findByVisible(Boolean visible);
    
    List<Resena> findByVerificada(Boolean verificada);
    
    Page<Resena> findByPropiedadId(Long propiedadId, Pageable pageable);
    
    Page<Resena> findByUsuarioId(Long usuarioId, Pageable pageable);
    
    Page<Resena> findByVisible(Boolean visible, Pageable pageable);
    
    @Query("SELECT r FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.visible = true ORDER BY r.fecha DESC")
    List<Resena> findVisibleByPropiedadIdOrderByFechaDesc(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT r FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.visible = true ORDER BY r.puntuacion DESC")
    List<Resena> findVisibleByPropiedadIdOrderByPuntuacionDesc(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT r FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.visible = true ORDER BY r.puntuacion ASC")
    List<Resena> findVisibleByPropiedadIdOrderByPuntuacionAsc(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT AVG(r.puntuacion) FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.visible = true")
    Double findAveragePuntuacionByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.visible = true")
    Long countVisibleByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.usuario.id = :usuarioId")
    Long countByUsuarioId(@Param("usuarioId") Long usuarioId);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.visible = :visible")
    Long countByVisible(@Param("visible") Boolean visible);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.verificada = :verificada")
    Long countByVerificada(@Param("verificada") Boolean verificada);
    
    @Query("SELECT r FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.usuario.id = :usuarioId")
    List<Resena> findByPropiedadIdAndUsuarioId(@Param("propiedadId") Long propiedadId, @Param("usuarioId") Long usuarioId);
    
    @Query("SELECT r FROM Resena r WHERE r.usuario.id = :usuarioId AND r.propiedad.id = :propiedadId")
    List<Resena> findByUsuarioIdAndPropiedadId(@Param("usuarioId") Long usuarioId, @Param("propiedadId") Long propiedadId);
    
    @Query("SELECT r FROM Resena r WHERE r.puntuacion = :puntuacion AND r.visible = :visible")
    List<Resena> findByPuntuacionAndVisible(@Param("puntuacion") Integer puntuacion, @Param("visible") Boolean visible);
    
    @Query("SELECT r FROM Resena r WHERE r.puntuacion >= :puntuacionMin AND r.visible = :visible")
    List<Resena> findByPuntuacionGreaterThanEqualAndVisible(@Param("puntuacionMin") Integer puntuacionMin, @Param("visible") Boolean visible);
    
    @Query("SELECT r FROM Resena r WHERE r.puntuacion <= :puntuacionMax AND r.visible = :visible")
    List<Resena> findByPuntuacionLessThanEqualAndVisible(@Param("puntuacionMax") Integer puntuacionMax, @Param("visible") Boolean visible);
    
    @Query("SELECT r FROM Resena r WHERE r.fecha >= :fechaInicio AND r.fecha <= :fechaFin")
    List<Resena> findByFechaBetween(@Param("fechaInicio") LocalDate fechaInicio, @Param("fechaFin") LocalDate fechaFin);
    
    @Query("SELECT r FROM Resena r WHERE r.propiedad.id = :propiedadId AND r.puntuacion = :puntuacion AND r.visible = true")
    List<Resena> findByPropiedadIdAndPuntuacionAndVisible(@Param("propiedadId") Long propiedadId, 
                                                         @Param("puntuacion") Integer puntuacion);
    
    @Query("SELECT r FROM Resena r WHERE r.comentario LIKE %:texto% AND r.visible = :visible")
    List<Resena> findByComentarioContainingAndVisible(@Param("texto") String texto, @Param("visible") Boolean visible);
    
    @Query("SELECT r FROM Resena r WHERE r.fechaCreacion >= :fechaInicio AND r.fechaCreacion <= :fechaFin")
    List<Resena> findByFechaCreacionBetween(@Param("fechaInicio") LocalDate fechaInicio, @Param("fechaFin") LocalDate fechaFin);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.propiedad.id = :propiedadId")
    Long countByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.puntuacion = :puntuacion")
    Long countByPuntuacion(@Param("puntuacion") Integer puntuacion);
}
