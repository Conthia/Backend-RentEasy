package com.renteasy.service.impl;

import com.renteasy.dto.ResenaCreateDTO;
import com.renteasy.dto.ResenaDTO;
import com.renteasy.exception.BusinessException;
import com.renteasy.exception.ResourceNotFoundException;
import com.renteasy.exception.ValidationException;
import com.renteasy.mapper.ResenaMapper;
import com.renteasy.model.*;
import com.renteasy.repository.PropiedadRepository;
import com.renteasy.repository.ResenaRepository;
import com.renteasy.repository.ReservaRepository;
import com.renteasy.repository.UsuarioRepository;
import com.renteasy.service.ResenaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResenaServiceImpl implements ResenaService {

    @Autowired
    private ResenaRepository resenaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PropiedadRepository propiedadRepo;

    @Autowired
    private ReservaRepository reservaRepo;

    @Autowired
    private ResenaMapper mapper;

    @Override
    public List<ResenaDTO> listarTodas() {
        return resenaRepo.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ResenaDTO> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return resenaRepo.findAll(pageable).map(mapper::toDto);
    }

    @Override
    public ResenaDTO obtenerPorId(Long id) {
        Resena resena = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));
        return mapper.toDto(resena);
    }

    @Override
    @Transactional
    public ResenaDTO crearResena(ResenaCreateDTO dto) {
        // Validar que el usuario existe
        Usuario usuario = usuarioRepo.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", dto.getUsuarioId()));

        // Validar que la propiedad existe
        Propiedad propiedad = propiedadRepo.findById(dto.getPropiedadId())
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", dto.getPropiedadId()));

        // Validar que el usuario puede crear una reseña
        if (!puedeCrearResena(dto.getUsuarioId(), dto.getPropiedadId())) {
            throw new BusinessException("El usuario no puede crear una reseña para esta propiedad. Debe haber tenido una reserva confirmada.");
        }

        // Validar que no existe ya una reseña del mismo usuario para la misma propiedad
        if (yaExisteResena(dto.getUsuarioId(), dto.getPropiedadId())) {
            throw new BusinessException("Ya existe una reseña de este usuario para esta propiedad");
        }

        // Crear reseña
        Resena resena = mapper.toEntity(dto);
        resena.setUsuario(usuario);
        resena.setPropiedad(propiedad);

        Resena guardada = resenaRepo.save(resena);
        return mapper.toDto(guardada);
    }

    @Override
    @Transactional
    public ResenaDTO actualizarResena(Long id, ResenaCreateDTO dto) {
        Resena existente = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));

        // Validar que el usuario puede actualizar esta reseña
        if (!esPropietarioResena(id, dto.getUsuarioId())) {
            throw new BusinessException("No tienes permisos para actualizar esta reseña");
        }

        // Actualizar campos
        mapper.updateEntity(existente, dto);

        Resena actualizada = resenaRepo.save(existente);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public void eliminarResena(Long id) {
        if (!resenaRepo.existsById(id)) {
            throw new ResourceNotFoundException("Reseña", "id", id);
        }
        resenaRepo.deleteById(id);
    }

    @Override
    public List<ResenaDTO> buscarPorPropiedad(Long propiedadId) {
        return resenaRepo.findByPropiedadId(propiedadId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ResenaDTO> buscarPorPropiedadPaginado(Long propiedadId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return resenaRepo.findByPropiedadId(propiedadId, pageable).map(mapper::toDto);
    }

    @Override
    public List<ResenaDTO> buscarPorUsuario(Long usuarioId) {
        return resenaRepo.findByUsuarioId(usuarioId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ResenaDTO> buscarPorUsuarioPaginado(Long usuarioId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return resenaRepo.findByUsuarioId(usuarioId, pageable).map(mapper::toDto);
    }

    @Override
    public List<ResenaDTO> buscarVisibles() {
        return resenaRepo.findByVisible(true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarNoVisibles() {
        return resenaRepo.findByVisible(false).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarVerificadas() {
        return resenaRepo.findByVerificada(true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarNoVerificadas() {
        return resenaRepo.findByVerificada(false).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ResenaDTO> buscarVisiblesPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return resenaRepo.findByVisible(true, pageable).map(mapper::toDto);
    }

    @Override
    public List<ResenaDTO> buscarPorPuntuacion(Integer puntuacion) {
        return resenaRepo.findByPuntuacionAndVisible(puntuacion, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorPuntuacionRango(Integer puntuacionMin, Integer puntuacionMax) {
        List<ResenaDTO> resenasMin = buscarPorPuntuacionMinima(puntuacionMin);
        return resenasMin.stream()
                .filter(r -> r.getPuntuacion() <= puntuacionMax)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorPuntuacionMinima(Integer puntuacionMin) {
        return resenaRepo.findByPuntuacionGreaterThanEqualAndVisible(puntuacionMin, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorPuntuacionMaxima(Integer puntuacionMax) {
        return resenaRepo.findByPuntuacionLessThanEqualAndVisible(puntuacionMax, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorFecha(LocalDate fechaInicio, LocalDate fechaFin) {
        return resenaRepo.findByFechaBetween(fechaInicio, fechaFin).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorFechaCreacion(LocalDate fechaInicio, LocalDate fechaFin) {
        return resenaRepo.findByFechaCreacionBetween(fechaInicio, fechaFin).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorTexto(String texto) {
        return resenaRepo.findByComentarioContainingAndVisible(texto, true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ResenaDTO marcarComoVisible(Long id) {
        Resena resena = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));
        resena.setVisible(true);
        Resena actualizada = resenaRepo.save(resena);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public ResenaDTO marcarComoNoVisible(Long id) {
        Resena resena = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));
        resena.setVisible(false);
        Resena actualizada = resenaRepo.save(resena);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public ResenaDTO marcarComoVerificada(Long id) {
        Resena resena = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));
        resena.setVerificada(true);
        Resena actualizada = resenaRepo.save(resena);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public ResenaDTO marcarComoNoVerificada(Long id) {
        Resena resena = resenaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", id));
        resena.setVerificada(false);
        Resena actualizada = resenaRepo.save(resena);
        return mapper.toDto(actualizada);
    }

    @Override
    public Double calcularPuntuacionPromedio(Long propiedadId) {
        Double promedio = resenaRepo.findAveragePuntuacionByPropiedadId(propiedadId);
        return promedio != null ? Math.round(promedio * 10.0) / 10.0 : 0.0;
    }

    @Override
    public Long contarPorPropiedad(Long propiedadId) {
        return resenaRepo.countByPropiedadId(propiedadId);
    }

    @Override
    public Long contarVisiblesPorPropiedad(Long propiedadId) {
        return resenaRepo.countVisibleByPropiedadId(propiedadId);
    }

    @Override
    public Long contarPorUsuario(Long usuarioId) {
        return resenaRepo.countByUsuarioId(usuarioId);
    }

    @Override
    public Long contarVisibles() {
        return resenaRepo.countByVisible(true);
    }

    @Override
    public Long contarVerificadas() {
        return resenaRepo.countByVerificada(true);
    }

    @Override
    public Long contarPorPuntuacion(Integer puntuacion) {
        return resenaRepo.countByPuntuacion(puntuacion);
    }

    @Override
    public boolean existe(Long id) {
        return resenaRepo.existsById(id);
    }

    @Override
    public boolean puedeCrearResena(Long usuarioId, Long propiedadId) {
        // Verificar que el usuario ha tenido una reserva confirmada para esta propiedad
        List<Reserva> reservas = reservaRepo.findByUsuarioIdAndPropiedadId(usuarioId, propiedadId);
        return reservas.stream()
                .anyMatch(r -> r.getEstado() == EstadoReserva.CONFIRMADA);
    }

    @Override
    public boolean yaExisteResena(Long usuarioId, Long propiedadId) {
        return !resenaRepo.findByUsuarioIdAndPropiedadId(usuarioId, propiedadId).isEmpty();
    }

    @Override
    public boolean esPropietarioResena(Long resenaId, Long usuarioId) {
        Resena resena = resenaRepo.findById(resenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña", "id", resenaId));
        return resena.getUsuario().getId().equals(usuarioId);
    }

    @Override
    public List<ResenaDTO> buscarPorPropiedadOrdenadasPorFecha(Long propiedadId, boolean descendente) {
        List<Resena> resenas = descendente ? 
                resenaRepo.findVisibleByPropiedadIdOrderByFechaDesc(propiedadId) :
                resenaRepo.findVisibleByPropiedadIdOrderByFechaDesc(propiedadId).stream()
                        .sorted((r1, r2) -> r1.getFecha().compareTo(r2.getFecha()))
                        .collect(Collectors.toList());
        
        return resenas.stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarPorPropiedadOrdenadasPorPuntuacion(Long propiedadId, boolean descendente) {
        List<Resena> resenas = descendente ?
                resenaRepo.findVisibleByPropiedadIdOrderByPuntuacionDesc(propiedadId) :
                resenaRepo.findVisibleByPropiedadIdOrderByPuntuacionAsc(propiedadId);
        
        return resenas.stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResenaDTO> buscarVisiblesPorPropiedadOrdenadas(Long propiedadId, String orden, boolean descendente) {
        switch (orden.toLowerCase()) {
            case "fecha":
                return buscarPorPropiedadOrdenadasPorFecha(propiedadId, descendente);
            case "puntuacion":
                return buscarPorPropiedadOrdenadasPorPuntuacion(propiedadId, descendente);
            default:
                return buscarPorPropiedad(propiedadId);
        }
    }
}
