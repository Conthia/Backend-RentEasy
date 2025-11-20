package com.renteasy.controller;

import com.renteasy.dto.ResenaCreateDTO;
import com.renteasy.dto.ResenaDTO;
import com.renteasy.service.ResenaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@CrossOrigin(origins = "http://localhost:4200")
public class ResenaController {

    @Autowired
    private ResenaService resenaService;

    // Operaciones básicas CRUD
    @GetMapping
    public ResponseEntity<List<ResenaDTO>> listarTodas(
            @RequestParam(required = false) Long propiedadId,
            @RequestParam(required = false) Long usuarioId) {
        if (propiedadId != null) {
            return ResponseEntity.ok(resenaService.buscarPorPropiedad(propiedadId));
        }
        if (usuarioId != null) {
            return ResponseEntity.ok(resenaService.buscarPorUsuario(usuarioId));
        }
        return ResponseEntity.ok(resenaService.listarTodas());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<ResenaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resenaService.listarPaginado(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResenaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ResenaDTO> crear(@Valid @RequestBody ResenaCreateDTO dto) {
        ResenaDTO nuevaResena = resenaService.crearResena(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaResena);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResenaDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ResenaCreateDTO dto) {
        return ResponseEntity.ok(resenaService.actualizarResena(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        resenaService.eliminarResena(id);
        return ResponseEntity.noContent().build();
    }

    // Búsquedas por propiedad y usuario
    @GetMapping("/propiedad/{propiedadId}")
    public ResponseEntity<List<ResenaDTO>> buscarPorPropiedad(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(resenaService.buscarPorPropiedad(propiedadId));
    }

    @GetMapping("/propiedad/{propiedadId}/paginado")
    public ResponseEntity<Page<ResenaDTO>> buscarPorPropiedadPaginado(
            @PathVariable Long propiedadId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resenaService.buscarPorPropiedadPaginado(propiedadId, page, size));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ResenaDTO>> buscarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(resenaService.buscarPorUsuario(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/paginado")
    public ResponseEntity<Page<ResenaDTO>> buscarPorUsuarioPaginado(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resenaService.buscarPorUsuarioPaginado(usuarioId, page, size));
    }

    // Filtros de visibilidad y verificación
    @GetMapping("/visibles")
    public ResponseEntity<List<ResenaDTO>> buscarVisibles() {
        return ResponseEntity.ok(resenaService.buscarVisibles());
    }

    @GetMapping("/no-visibles")
    public ResponseEntity<List<ResenaDTO>> buscarNoVisibles() {
        return ResponseEntity.ok(resenaService.buscarNoVisibles());
    }

    @GetMapping("/verificadas")
    public ResponseEntity<List<ResenaDTO>> buscarVerificadas() {
        return ResponseEntity.ok(resenaService.buscarVerificadas());
    }

    @GetMapping("/no-verificadas")
    public ResponseEntity<List<ResenaDTO>> buscarNoVerificadas() {
        return ResponseEntity.ok(resenaService.buscarNoVerificadas());
    }

    @GetMapping("/visibles/paginado")
    public ResponseEntity<Page<ResenaDTO>> buscarVisiblesPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resenaService.buscarVisiblesPaginado(page, size));
    }

    // Búsquedas por puntuación
    @GetMapping("/puntuacion/{puntuacion}")
    public ResponseEntity<List<ResenaDTO>> buscarPorPuntuacion(@PathVariable Integer puntuacion) {
        return ResponseEntity.ok(resenaService.buscarPorPuntuacion(puntuacion));
    }

    @GetMapping("/puntuacion/rango")
    public ResponseEntity<List<ResenaDTO>> buscarPorPuntuacionRango(
            @RequestParam Integer puntuacionMin,
            @RequestParam Integer puntuacionMax) {
        return ResponseEntity.ok(resenaService.buscarPorPuntuacionRango(puntuacionMin, puntuacionMax));
    }

    @GetMapping("/puntuacion/minima/{puntuacionMin}")
    public ResponseEntity<List<ResenaDTO>> buscarPorPuntuacionMinima(@PathVariable Integer puntuacionMin) {
        return ResponseEntity.ok(resenaService.buscarPorPuntuacionMinima(puntuacionMin));
    }

    @GetMapping("/puntuacion/maxima/{puntuacionMax}")
    public ResponseEntity<List<ResenaDTO>> buscarPorPuntuacionMaxima(@PathVariable Integer puntuacionMax) {
        return ResponseEntity.ok(resenaService.buscarPorPuntuacionMaxima(puntuacionMax));
    }

    // Búsquedas por fechas
    @GetMapping("/fecha")
    public ResponseEntity<List<ResenaDTO>> buscarPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(resenaService.buscarPorFecha(fechaInicio, fechaFin));
    }

    @GetMapping("/fecha-creacion")
    public ResponseEntity<List<ResenaDTO>> buscarPorFechaCreacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(resenaService.buscarPorFechaCreacion(fechaInicio, fechaFin));
    }

    // Búsquedas de texto
    @GetMapping("/buscar/texto")
    public ResponseEntity<List<ResenaDTO>> buscarPorTexto(@RequestParam String texto) {
        return ResponseEntity.ok(resenaService.buscarPorTexto(texto));
    }

    // Gestión de visibilidad y verificación
    @PutMapping("/{id}/visible")
    public ResponseEntity<ResenaDTO> marcarComoVisible(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.marcarComoVisible(id));
    }

    @PutMapping("/{id}/no-visible")
    public ResponseEntity<ResenaDTO> marcarComoNoVisible(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.marcarComoNoVisible(id));
    }

    @PutMapping("/{id}/verificada")
    public ResponseEntity<ResenaDTO> marcarComoVerificada(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.marcarComoVerificada(id));
    }

    @PutMapping("/{id}/no-verificada")
    public ResponseEntity<ResenaDTO> marcarComoNoVerificada(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.marcarComoNoVerificada(id));
    }

    // Cálculos y estadísticas
    @GetMapping("/promedio/propiedad/{propiedadId}")
    public ResponseEntity<Double> calcularPuntuacionPromedio(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(resenaService.calcularPuntuacionPromedio(propiedadId));
    }

    @GetMapping("/estadisticas/propiedad/{propiedadId}")
    public ResponseEntity<Long> contarPorPropiedad(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(resenaService.contarPorPropiedad(propiedadId));
    }

    @GetMapping("/estadisticas/propiedad/{propiedadId}/visibles")
    public ResponseEntity<Long> contarVisiblesPorPropiedad(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(resenaService.contarVisiblesPorPropiedad(propiedadId));
    }

    @GetMapping("/estadisticas/usuario/{usuarioId}")
    public ResponseEntity<Long> contarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(resenaService.contarPorUsuario(usuarioId));
    }

    @GetMapping("/estadisticas/visibles")
    public ResponseEntity<Long> contarVisibles() {
        return ResponseEntity.ok(resenaService.contarVisibles());
    }

    @GetMapping("/estadisticas/verificadas")
    public ResponseEntity<Long> contarVerificadas() {
        return ResponseEntity.ok(resenaService.contarVerificadas());
    }

    @GetMapping("/estadisticas/puntuacion/{puntuacion}")
    public ResponseEntity<Long> contarPorPuntuacion(@PathVariable Integer puntuacion) {
        return ResponseEntity.ok(resenaService.contarPorPuntuacion(puntuacion));
    }

    // Ordenamiento
    @GetMapping("/propiedad/{propiedadId}/ordenadas/fecha")
    public ResponseEntity<List<ResenaDTO>> buscarPorPropiedadOrdenadasPorFecha(
            @PathVariable Long propiedadId,
            @RequestParam(defaultValue = "true") boolean descendente) {
        return ResponseEntity.ok(resenaService.buscarPorPropiedadOrdenadasPorFecha(propiedadId, descendente));
    }

    @GetMapping("/propiedad/{propiedadId}/ordenadas/puntuacion")
    public ResponseEntity<List<ResenaDTO>> buscarPorPropiedadOrdenadasPorPuntuacion(
            @PathVariable Long propiedadId,
            @RequestParam(defaultValue = "true") boolean descendente) {
        return ResponseEntity.ok(resenaService.buscarPorPropiedadOrdenadasPorPuntuacion(propiedadId, descendente));
    }

    @GetMapping("/propiedad/{propiedadId}/ordenadas")
    public ResponseEntity<List<ResenaDTO>> buscarVisiblesPorPropiedadOrdenadas(
            @PathVariable Long propiedadId,
            @RequestParam(defaultValue = "fecha") String orden,
            @RequestParam(defaultValue = "true") boolean descendente) {
        return ResponseEntity.ok(resenaService.buscarVisiblesPorPropiedadOrdenadas(propiedadId, orden, descendente));
    }

    // Validaciones
    @GetMapping("/{id}/existe")
    public ResponseEntity<Boolean> existe(@PathVariable Long id) {
        return ResponseEntity.ok(resenaService.existe(id));
    }

    @GetMapping("/puede-crear")
    public ResponseEntity<Boolean> puedeCrearResena(
            @RequestParam Long usuarioId,
            @RequestParam Long propiedadId) {
        return ResponseEntity.ok(resenaService.puedeCrearResena(usuarioId, propiedadId));
    }

    @GetMapping("/ya-existe")
    public ResponseEntity<Boolean> yaExisteResena(
            @RequestParam Long usuarioId,
            @RequestParam Long propiedadId) {
        return ResponseEntity.ok(resenaService.yaExisteResena(usuarioId, propiedadId));
    }

    @GetMapping("/{id}/es-propietario")
    public ResponseEntity<Boolean> esPropietarioResena(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(resenaService.esPropietarioResena(id, usuarioId));
    }
}
