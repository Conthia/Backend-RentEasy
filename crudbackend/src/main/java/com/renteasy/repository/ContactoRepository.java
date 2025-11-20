package com.renteasy.repository;

import com.renteasy.model.Contacto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ContactoRepository extends JpaRepository<Contacto, Long> {

    // Buscar por email
    List<Contacto> findByEmail(String email);

    // Buscar por estado de lectura
    List<Contacto> findByLeido(Boolean leido);

    // Buscar por estado de respuesta
    List<Contacto> findByRespondido(Boolean respondido);

    // Buscar no leídos
    List<Contacto> findByLeidoFalse();

    // Buscar no respondidos
    List<Contacto> findByRespondidoFalse();

    // Buscar por rango de fechas
    List<Contacto> findByFechaCreacionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    // Paginación
    Page<Contacto> findAll(Pageable pageable);

    Page<Contacto> findByLeido(Boolean leido, Pageable pageable);

    Page<Contacto> findByRespondido(Boolean respondido, Pageable pageable);

    // Contar mensajes no leídos
    @Query("SELECT COUNT(c) FROM Contacto c WHERE c.leido = false")
    Long countByLeidoFalse();

    // Contar mensajes no respondidos
    @Query("SELECT COUNT(c) FROM Contacto c WHERE c.respondido = false")
    Long countByRespondidoFalse();
}










