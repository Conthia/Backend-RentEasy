package com.renteasy.service;

import com.renteasy.dto.ResenaCreateDTO;
import com.renteasy.dto.ResenaDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface ResenaService {
    
    // Operaciones básicas CRUD
    List<ResenaDTO> listarTodas();
    Page<ResenaDTO> listarPaginado(int page, int size);
    ResenaDTO obtenerPorId(Long id);
    ResenaDTO crearResena(ResenaCreateDTO dto);
    ResenaDTO actualizarResena(Long id, ResenaCreateDTO dto);
    void eliminarResena(Long id);
    
    // Búsquedas por propiedad y usuario
    List<ResenaDTO> buscarPorPropiedad(Long propiedadId);
    Page<ResenaDTO> buscarPorPropiedadPaginado(Long propiedadId, int page, int size);
    List<ResenaDTO> buscarPorUsuario(Long usuarioId);
    Page<ResenaDTO> buscarPorUsuarioPaginado(Long usuarioId, int page, int size);
    
    // Filtros de visibilidad y verificación
    List<ResenaDTO> buscarVisibles();
    List<ResenaDTO> buscarNoVisibles();
    List<ResenaDTO> buscarVerificadas();
    List<ResenaDTO> buscarNoVerificadas();
    Page<ResenaDTO> buscarVisiblesPaginado(int page, int size);
    
    // Búsquedas por puntuación
    List<ResenaDTO> buscarPorPuntuacion(Integer puntuacion);
    List<ResenaDTO> buscarPorPuntuacionRango(Integer puntuacionMin, Integer puntuacionMax);
    List<ResenaDTO> buscarPorPuntuacionMinima(Integer puntuacionMin);
    List<ResenaDTO> buscarPorPuntuacionMaxima(Integer puntuacionMax);
    
    // Búsquedas por fechas
    List<ResenaDTO> buscarPorFecha(LocalDate fechaInicio, LocalDate fechaFin);
    List<ResenaDTO> buscarPorFechaCreacion(LocalDate fechaInicio, LocalDate fechaFin);
    
    // Búsquedas de texto
    List<ResenaDTO> buscarPorTexto(String texto);
    
    // Gestión de visibilidad y verificación
    ResenaDTO marcarComoVisible(Long id);
    ResenaDTO marcarComoNoVisible(Long id);
    ResenaDTO marcarComoVerificada(Long id);
    ResenaDTO marcarComoNoVerificada(Long id);
    
    // Cálculos y estadísticas
    Double calcularPuntuacionPromedio(Long propiedadId);
    Long contarPorPropiedad(Long propiedadId);
    Long contarVisiblesPorPropiedad(Long propiedadId);
    Long contarPorUsuario(Long usuarioId);
    Long contarVisibles();
    Long contarVerificadas();
    Long contarPorPuntuacion(Integer puntuacion);
    
    // Validaciones
    boolean existe(Long id);
    boolean puedeCrearResena(Long usuarioId, Long propiedadId);
    boolean yaExisteResena(Long usuarioId, Long propiedadId);
    boolean esPropietarioResena(Long resenaId, Long usuarioId);
    
    // Ordenamiento
    List<ResenaDTO> buscarPorPropiedadOrdenadasPorFecha(Long propiedadId, boolean descendente);
    List<ResenaDTO> buscarPorPropiedadOrdenadasPorPuntuacion(Long propiedadId, boolean descendente);
    List<ResenaDTO> buscarVisiblesPorPropiedadOrdenadas(Long propiedadId, String orden, boolean descendente);
}
