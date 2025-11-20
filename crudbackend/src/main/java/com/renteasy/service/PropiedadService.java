package com.renteasy.service;

import com.renteasy.dto.PropiedadCreateDTO;
import com.renteasy.dto.PropiedadDTO;
import com.renteasy.model.TipoPropiedad;
import org.springframework.data.domain.Page;

import java.util.List;

public interface PropiedadService {
    
    // Operaciones básicas CRUD
    Page<PropiedadDTO> listarPaginado(int page, int size);
    List<PropiedadDTO> listarTodas();
    PropiedadDTO obtenerPorId(Long id);
    PropiedadDTO crear(PropiedadCreateDTO dto);
    PropiedadDTO actualizar(Long id, PropiedadCreateDTO dto);
    void eliminar(Long id);
    
    // Búsquedas y filtros
    List<PropiedadDTO> buscarPorCiudad(String ciudad);
    Page<PropiedadDTO> buscarPorCiudadPaginado(String ciudad, int page, int size);
    List<PropiedadDTO> buscarPorTipoPropiedad(TipoPropiedad tipo);
    List<PropiedadDTO> buscarPorPrecioRango(Double precioMin, Double precioMax);
    Page<PropiedadDTO> buscarPorPrecioRangoPaginado(Double precioMin, Double precioMax, int page, int size);
    List<PropiedadDTO> buscarPorNumHabitaciones(Integer habitaciones);
    List<PropiedadDTO> buscarPorPropietario(Long propietarioId);
    Page<PropiedadDTO> buscarPorPropietarioPaginado(Long propietarioId, int page, int size);
    
    // Búsquedas avanzadas
    Page<PropiedadDTO> buscarAvanzada(String ciudad, Double precioMin, Double precioMax, 
                                     Integer habitaciones, TipoPropiedad tipo, int page, int size);
    List<PropiedadDTO> buscarPorTexto(String texto);
    
    // Filtros de disponibilidad
    List<PropiedadDTO> listarDisponibles();
    Page<PropiedadDTO> listarDisponiblesPaginado(int page, int size);
    List<PropiedadDTO> buscarDisponiblesPorCiudad(String ciudad);
    Page<PropiedadDTO> buscarDisponiblesPorCiudadPaginado(String ciudad, int page, int size);
    
    // Gestión de imágenes
    PropiedadDTO agregarImagenes(Long propiedadId, List<String> imagenUrls);
    PropiedadDTO eliminarImagenes(Long propiedadId);
    PropiedadDTO establecerImagenPrincipal(Long propiedadId, Long imagenId);
    
    // Estadísticas
    Long contarTotal();
    Long contarPorPropietario(Long propietarioId);
    Long contarDisponibles();
    Long contarPorCiudad(String ciudad);
    Long contarPorTipo(TipoPropiedad tipo);
    
    // Validaciones
    boolean existe(Long id);
    boolean esPropietario(Long propiedadId, Long usuarioId);
    boolean estaDisponible(Long propiedadId);
}
