package com.renteasy.controller;

import com.renteasy.dto.ReservaCreateDTO;
import com.renteasy.dto.ReservaDTO;
import com.renteasy.model.EstadoReserva;
import com.renteasy.service.ReservaService;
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
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // Operaciones básicas CRUD
    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listarTodas(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long propiedadId) {
        if (usuarioId != null) {
            return ResponseEntity.ok(reservaService.buscarPorUsuario(usuarioId));
        }
        if (propiedadId != null) {
            return ResponseEntity.ok(reservaService.buscarPorPropiedad(propiedadId));
        }
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<ReservaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.listarPaginado(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> crear(@Valid @RequestBody ReservaCreateDTO dto) {
        ReservaDTO nuevaReserva = reservaService.crearReserva(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ReservaCreateDTO dto) {
        return ResponseEntity.ok(reservaService.actualizarReserva(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reservaService.eliminarReserva(id);
        return ResponseEntity.noContent().build();
    }

    // Búsquedas por usuario y propiedad
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(reservaService.buscarPorUsuario(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/paginado")
    public ResponseEntity<Page<ReservaDTO>> buscarPorUsuarioPaginado(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.buscarPorUsuarioPaginado(usuarioId, page, size));
    }

    @GetMapping("/propiedad/{propiedadId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorPropiedad(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(reservaService.buscarPorPropiedad(propiedadId));
    }

    @GetMapping("/propiedad/{propiedadId}/paginado")
    public ResponseEntity<Page<ReservaDTO>> buscarPorPropiedadPaginado(
            @PathVariable Long propiedadId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.buscarPorPropiedadPaginado(propiedadId, page, size));
    }

    // Gestión de estados
    @PutMapping("/{id}/confirmar")
    public ResponseEntity<ReservaDTO> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.confirmarReserva(id));
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ReservaDTO> cancelar(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo) {
        return ResponseEntity.ok(reservaService.cancelarReserva(id, motivo));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<ReservaDTO> actualizarEstado(
            @PathVariable Long id,
            @RequestParam EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.actualizarEstadoReserva(id, estado));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ReservaDTO>> buscarPorEstado(@PathVariable EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.buscarPorEstado(estado));
    }

    @GetMapping("/estado/{estado}/paginado")
    public ResponseEntity<Page<ReservaDTO>> buscarPorEstadoPaginado(
            @PathVariable EstadoReserva estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.buscarPorEstadoPaginado(estado, page, size));
    }

    // Búsquedas por fechas
    @GetMapping("/fechas")
    public ResponseEntity<List<ReservaDTO>> buscarPorFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.buscarPorFechas(fechaInicio, fechaFin));
    }

    @GetMapping("/fecha-creacion")
    public ResponseEntity<List<ReservaDTO>> buscarPorFechaCreacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.buscarPorFechaCreacion(fechaInicio, fechaFin));
    }

    @GetMapping("/activas")
    public ResponseEntity<List<ReservaDTO>> buscarReservasActivas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(reservaService.buscarReservasActivasPorFecha(fecha));
    }

    // Validaciones de disponibilidad
    @GetMapping("/disponibilidad")
    public ResponseEntity<Boolean> verificarDisponibilidad(
            @RequestParam Long propiedadId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.verificarDisponibilidad(propiedadId, fechaInicio, fechaFin));
    }

    @GetMapping("/conflictos")
    public ResponseEntity<List<ReservaDTO>> buscarConflictos(
            @RequestParam Long propiedadId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.buscarConflictos(propiedadId, fechaInicio, fechaFin));
    }

    @GetMapping("/fechas-validas")
    public ResponseEntity<Boolean> validarFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.esFechaValida(fechaInicio, fechaFin));
    }

    // Cálculos
    @GetMapping("/calcular-monto")
    public ResponseEntity<Double> calcularMonto(
            @RequestParam Long propiedadId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.calcularMontoTotal(propiedadId, fechaInicio, fechaFin));
    }

    @GetMapping("/calcular-dias")
    public ResponseEntity<Long> calcularDias(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reservaService.calcularDiasEstadia(fechaInicio, fechaFin));
    }

    // Estadísticas
    @GetMapping("/estadisticas/total")
    public ResponseEntity<Long> contarTotal() {
        return ResponseEntity.ok(reservaService.contarTotal());
    }

    @GetMapping("/estadisticas/usuario/{usuarioId}")
    public ResponseEntity<Long> contarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(reservaService.contarPorUsuario(usuarioId));
    }

    @GetMapping("/estadisticas/propiedad/{propiedadId}")
    public ResponseEntity<Long> contarPorPropiedad(@PathVariable Long propiedadId) {
        return ResponseEntity.ok(reservaService.contarPorPropiedad(propiedadId));
    }

    @GetMapping("/estadisticas/estado/{estado}")
    public ResponseEntity<Long> contarPorEstado(@PathVariable EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.contarPorEstado(estado));
    }

    @GetMapping("/estadisticas/monto/propiedad/{propiedadId}")
    public ResponseEntity<Double> sumarMontoPorPropiedad(
            @PathVariable Long propiedadId,
            @RequestParam EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.sumarMontoTotalPorPropiedad(propiedadId, estado));
    }

    @GetMapping("/estadisticas/monto/usuario/{usuarioId}")
    public ResponseEntity<Double> sumarMontoPorUsuario(
            @PathVariable Long usuarioId,
            @RequestParam EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.sumarMontoTotalPorUsuario(usuarioId, estado));
    }

    // Historial de reservas
    @GetMapping("/historial")
    public ResponseEntity<List<ReservaDTO>> buscarHistorial() {
        return ResponseEntity.ok(reservaService.buscarHistorial());
    }

    @GetMapping("/historial/paginado")
    public ResponseEntity<Page<ReservaDTO>> buscarHistorialPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.buscarHistorialPaginado(page, size));
    }

    @GetMapping("/historial/usuario/{usuarioId}")
    public ResponseEntity<List<ReservaDTO>> buscarHistorialPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(reservaService.buscarHistorialPorUsuario(usuarioId));
    }

    @GetMapping("/historial/usuario/{usuarioId}/paginado")
    public ResponseEntity<Page<ReservaDTO>> buscarHistorialPorUsuarioPaginado(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservaService.buscarHistorialPorUsuarioPaginado(usuarioId, page, size));
    }

    @GetMapping("/estadisticas/historial")
    public ResponseEntity<Long> contarHistorial() {
        return ResponseEntity.ok(reservaService.contarHistorial());
    }

    @GetMapping("/estadisticas/historial/usuario/{usuarioId}")
    public ResponseEntity<Long> contarHistorialPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(reservaService.contarHistorialPorUsuario(usuarioId));
    }

    // Validaciones
    @GetMapping("/{id}/existe")
    public ResponseEntity<Boolean> existe(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.existe(id));
    }

    @GetMapping("/{id}/puede-cancelar")
    public ResponseEntity<Boolean> puedeCancelar(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(reservaService.puedeCancelar(id, usuarioId));
    }

    @GetMapping("/{id}/puede-confirmar")
    public ResponseEntity<Boolean> puedeConfirmar(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(reservaService.puedeConfirmar(id, usuarioId));
    }

    @GetMapping("/{id}/contrato")
    public ResponseEntity<byte[]> descargarContrato(@PathVariable Long id) {
        byte[] pdfBytes = reservaService.generarContratoReservaPdf(id);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=contrato_reserva_" + id + ".pdf")
                .body(pdfBytes);
    }
}
