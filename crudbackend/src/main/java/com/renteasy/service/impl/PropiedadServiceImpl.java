package com.renteasy.service.impl;

import com.renteasy.dto.PropiedadCreateDTO;
import com.renteasy.dto.PropiedadDTO;
import com.renteasy.exception.BusinessException;
import com.renteasy.exception.ResourceNotFoundException;
import com.renteasy.exception.ValidationException;
import com.renteasy.mapper.PropiedadMapper;
import com.renteasy.model.*;
import com.renteasy.repository.ImagenRepository;
import com.renteasy.repository.PropiedadRepository;
import com.renteasy.repository.ResenaRepository;
import com.renteasy.repository.UsuarioRepository;
import com.renteasy.service.PropiedadService;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PropiedadServiceImpl implements PropiedadService {

    private static final Logger logger = LoggerFactory.getLogger(PropiedadServiceImpl.class);

    @Autowired
    private PropiedadRepository propiedadRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private ImagenRepository imagenRepo;

    @Autowired
    private ResenaRepository resenaRepo;

    @Autowired
    private PropiedadMapper mapper;

    @Override
    public Page<PropiedadDTO> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return propiedadRepo.findAll(pageable).map(mapper::toDto);
    }

    @Override
    public List<PropiedadDTO> listarTodas() {
        return propiedadRepo.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PropiedadDTO obtenerPorId(Long id) {
        Propiedad propiedad = propiedadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", id));
        return mapper.toDto(propiedad);
    }

    @Override
    @Transactional
    public PropiedadDTO crear(PropiedadCreateDTO dto) {
        try {
            // Validar que el propietario existe
            Usuario propietario = usuarioRepo.findById(dto.getPropietarioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", dto.getPropietarioId()));

            // Validar que el usuario tiene rol de PROPIETARIO o ADMIN
            if (propietario.getRol() != Rol.PROPIETARIO && propietario.getRol() != Rol.ADMIN) {
                throw new BusinessException("El usuario debe tener rol de PROPIETARIO o ADMIN para crear propiedades");
            }

            // Mapear DTO a entidad
            Propiedad propiedad = mapper.toEntity(dto);
            propiedad.setPropietario(propietario);
            propiedad.setFechaPublicacion(LocalDate.now());

            // Guardar la propiedad
            Propiedad guardada = propiedadRepo.save(propiedad);

            // Manejar imágenes si se proporcionan
            if (dto.getImagenUrls() != null && !dto.getImagenUrls().isEmpty()) {
                List<Imagen> imagenes = dto.getImagenUrls().stream()
                        .map(url -> {
                            Imagen img = new Imagen();
                            img.setUrl(url);
                            img.setPropiedad(guardada);
                            img.setOrden(0);
                            img.setEsPrincipal(false);
                            return img;
                        })
                        .collect(Collectors.toList());

                // Establecer la primera imagen como principal
                if (!imagenes.isEmpty()) {
                    imagenes.get(0).setEsPrincipal(true);
                }

                imagenRepo.saveAll(imagenes);
                imagenRepo.flush();
            }

            // Asegurar que todas las operaciones se completen antes de mapear
            propiedadRepo.flush();
            
            // Recargar la entidad y forzar la inicialización de las relaciones lazy dentro de la transacción
            Propiedad propiedadRecargada = propiedadRepo.findById(guardada.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", guardada.getId()));
            
            // Forzar la inicialización de las relaciones lazy dentro de la transacción
            Hibernate.initialize(propiedadRecargada.getPropietario());
            Hibernate.initialize(propiedadRecargada.getImagenes());
            // No inicializamos resenas ya que el mapper maneja el error si no están disponibles

            return mapper.toDto(propiedadRecargada);
        } catch (ResourceNotFoundException | BusinessException e) {
            // Re-lanzar excepciones de negocio sin modificar
            logger.warn("Error de negocio al crear propiedad: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            // Log del error completo para debugging
            logger.error("Error inesperado al crear propiedad: {}", e.getMessage(), e);
            // Re-lanzar la excepción para que el GlobalExceptionHandler la maneje
            throw new RuntimeException("Error al crear la propiedad: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public PropiedadDTO actualizar(Long id, PropiedadCreateDTO dto) {
        Propiedad existente = propiedadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", id));

        // Validar que el propietario existe
        Usuario propietario = usuarioRepo.findById(dto.getPropietarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", dto.getPropietarioId()));

        // Actualizar campos básicos
        mapper.updateEntity(existente, dto);
        existente.setPropietario(propietario);

        // Manejar imágenes: eliminar existentes y crear nuevas
        if (dto.getImagenUrls() != null) {
            // Eliminar imágenes existentes
            imagenRepo.deleteAllByPropiedadId(existente.getId());
            existente.getImagenes().clear();

            // Crear nuevas imágenes
            if (!dto.getImagenUrls().isEmpty()) {
                List<Imagen> nuevasImagenes = dto.getImagenUrls().stream()
                        .map(url -> {
                            Imagen img = new Imagen();
                            img.setUrl(url);
                            img.setPropiedad(existente);
                            img.setOrden(0);
                            img.setEsPrincipal(false);
                            return img;
                        })
                        .collect(Collectors.toList());

                // Establecer la primera imagen como principal
                if (!nuevasImagenes.isEmpty()) {
                    nuevasImagenes.get(0).setEsPrincipal(true);
                }

                imagenRepo.saveAll(nuevasImagenes);
                existente.setImagenes(nuevasImagenes);
            }
        }

        Propiedad actualizada = propiedadRepo.save(existente);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!propiedadRepo.existsById(id)) {
            throw new ResourceNotFoundException("Propiedad", "id", id);
        }
        propiedadRepo.deleteById(id);
    }

    @Override
    public List<PropiedadDTO> buscarPorCiudad(String ciudad) {
        return propiedadRepo.findByCiudadContainingIgnoreCase(ciudad).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropiedadDTO> buscarPorCiudadPaginado(String ciudad, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return propiedadRepo.findByCiudadContainingIgnoreCase(ciudad, pageable).map(mapper::toDto);
    }

    @Override
    public List<PropiedadDTO> buscarPorTipoPropiedad(TipoPropiedad tipo) {
        return propiedadRepo.findByTipoPropiedadAndDisponible(tipo, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropiedadDTO> buscarPorPrecioRango(Double precioMin, Double precioMax) {
        return propiedadRepo.findByPrecioMensualBetween(precioMin, precioMax).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropiedadDTO> buscarPorPrecioRangoPaginado(Double precioMin, Double precioMax, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return propiedadRepo.findByPrecioMensualBetweenAndDisponible(precioMin, precioMax, true, pageable)
                .map(mapper::toDto);
    }

    @Override
    public List<PropiedadDTO> buscarPorNumHabitaciones(Integer habitaciones) {
        return propiedadRepo.findByNumHabitacionesGreaterThanEqualAndDisponible(habitaciones, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropiedadDTO> buscarPorPropietario(Long propietarioId) {
        return propiedadRepo.findByPropietarioId(propietarioId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropiedadDTO> buscarPorPropietarioPaginado(Long propietarioId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Propiedad> propiedades = propiedadRepo.findByPropietarioId(propietarioId);
        List<PropiedadDTO> dtos = propiedades.stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        List<PropiedadDTO> pageContent = dtos.subList(start, end);
        
        return new PageImpl<>(pageContent, pageable, dtos.size());
    }

    @Override
    public Page<PropiedadDTO> buscarAvanzada(String ciudad, Double precioMin, Double precioMax, 
                                           Integer habitaciones, TipoPropiedad tipo, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        // Construir consulta dinámica basada en los parámetros proporcionados
        if (ciudad != null && precioMin != null && precioMax != null && habitaciones != null && tipo != null) {
            return propiedadRepo.findByCiudadAndPrecioMensualBetweenAndDisponible(ciudad, precioMin, precioMax, true, pageable)
                    .map(mapper::toDto);
        } else if (ciudad != null && habitaciones != null) {
            return propiedadRepo.findByCiudadAndNumHabitacionesGreaterThanEqualAndDisponible(ciudad, habitaciones, true, pageable)
                    .map(mapper::toDto);
        } else if (ciudad != null && tipo != null) {
            return propiedadRepo.findByCiudadAndTipoPropiedadAndDisponible(ciudad, tipo, true, pageable)
                    .map(mapper::toDto);
        } else if (ciudad != null) {
            return buscarPorCiudadPaginado(ciudad, page, size);
        } else if (precioMin != null && precioMax != null) {
            return buscarPorPrecioRangoPaginado(precioMin, precioMax, page, size);
        } else {
            return listarPaginado(page, size);
        }
    }

    @Override
    public List<PropiedadDTO> buscarPorTexto(String texto) {
        return propiedadRepo.findByTituloContainingOrDescripcionContaining(texto, texto).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropiedadDTO> listarDisponibles() {
        return propiedadRepo.findByDisponible(true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropiedadDTO> listarDisponiblesPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return propiedadRepo.findByDisponible(true, pageable).map(mapper::toDto);
    }

    @Override
    public List<PropiedadDTO> buscarDisponiblesPorCiudad(String ciudad) {
        return propiedadRepo.findByCiudadAndDisponible(ciudad, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PropiedadDTO> buscarDisponiblesPorCiudadPaginado(String ciudad, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return propiedadRepo.findByCiudadAndDisponible(ciudad, true, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional
    public PropiedadDTO agregarImagenes(Long propiedadId, List<String> imagenUrls) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));

        if (imagenUrls != null && !imagenUrls.isEmpty()) {
            List<Imagen> nuevasImagenes = imagenUrls.stream()
                    .map(url -> {
                        Imagen img = new Imagen();
                        img.setUrl(url);
                        img.setPropiedad(propiedad);
                        img.setOrden(0);
                        img.setEsPrincipal(false);
                        return img;
                    })
                    .collect(Collectors.toList());

            imagenRepo.saveAll(nuevasImagenes);
            propiedad.getImagenes().addAll(nuevasImagenes);
        }

        return mapper.toDto(propiedad);
    }

    @Override
    @Transactional
    public PropiedadDTO eliminarImagenes(Long propiedadId) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));

        imagenRepo.deleteAllByPropiedadId(propiedadId);
        propiedad.getImagenes().clear();

        return mapper.toDto(propiedad);
    }

    @Override
    @Transactional
    public PropiedadDTO establecerImagenPrincipal(Long propiedadId, Long imagenId) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));

        Imagen imagen = imagenRepo.findById(imagenId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagen", "id", imagenId));

        if (!imagen.getPropiedad().getId().equals(propiedadId)) {
            throw new BusinessException("La imagen no pertenece a esta propiedad");
        }

        // Desmarcar todas las imágenes como principales
        imagenRepo.unsetAllPrincipalByPropiedadId(propiedadId);

        // Marcar la imagen seleccionada como principal
        imagenRepo.setPrincipalById(imagenId);

        return mapper.toDto(propiedad);
    }

    @Override
    public Long contarTotal() {
        return propiedadRepo.count();
    }

    @Override
    public Long contarPorPropietario(Long propietarioId) {
        return propiedadRepo.countByPropietarioId(propietarioId);
    }

    @Override
    public Long contarDisponibles() {
        return propiedadRepo.countByDisponible(true);
    }

    @Override
    public Long contarPorCiudad(String ciudad) {
        return (long) propiedadRepo.findByCiudadContainingIgnoreCase(ciudad).size();
    }

    @Override
    public Long contarPorTipo(TipoPropiedad tipo) {
        return (long) propiedadRepo.findByTipoPropiedadAndDisponible(tipo, true).size();
    }

    @Override
    public boolean existe(Long id) {
        return propiedadRepo.existsById(id);
    }

    @Override
    public boolean esPropietario(Long propiedadId, Long usuarioId) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));
        return propiedad.getPropietario().getId().equals(usuarioId);
    }

    @Override
    public boolean estaDisponible(Long propiedadId) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));
        return propiedad.getDisponible();
    }
}
