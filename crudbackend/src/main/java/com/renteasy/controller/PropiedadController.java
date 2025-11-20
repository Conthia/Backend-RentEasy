package com.renteasy.controller;

import com.renteasy.dto.PropiedadCreateDTO;
import com.renteasy.dto.PropiedadDTO;
import com.renteasy.model.TipoPropiedad;
import com.renteasy.service.PropiedadService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/propiedades")
@CrossOrigin(origins = "http://localhost:4200")
public class PropiedadController {

    @Autowired
    private PropiedadService propiedadService;

    // Operaciones básicas CRUD
    // 🟢 Público para lectura (GET permitido en SecurityConfig)
    @GetMapping
    public ResponseEntity<Page<PropiedadDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.listarPaginado(page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<PropiedadDTO>> listarTodas() {
        return ResponseEntity.ok(propiedadService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropiedadDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(propiedadService.obtenerPorId(id));
    }

    // 🟡 Solo ADMIN o PROPIETARIO pueden crear propiedades
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPIETARIO')")
    public ResponseEntity<PropiedadDTO> crear(@Valid @RequestBody PropiedadCreateDTO dto) {
        PropiedadDTO creado = propiedadService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // 🟠 Solo ADMIN o PROPIETARIO pueden editar propiedades
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPIETARIO')")
    public ResponseEntity<PropiedadDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PropiedadCreateDTO dto) {
        return ResponseEntity.ok(propiedadService.actualizar(id, dto));
    }

    // 🔴 Solo ADMIN puede eliminar propiedades
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        propiedadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Búsquedas y filtros
    @GetMapping("/buscar/ciudad")
    public ResponseEntity<List<PropiedadDTO>> buscarPorCiudad(@RequestParam String ciudad) {
        return ResponseEntity.ok(propiedadService.buscarPorCiudad(ciudad));
    }

    @GetMapping("/buscar/ciudad/paginado")
    public ResponseEntity<Page<PropiedadDTO>> buscarPorCiudadPaginado(
            @RequestParam String ciudad,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.buscarPorCiudadPaginado(ciudad, page, size));
    }

    @GetMapping("/buscar/tipo")
    public ResponseEntity<List<PropiedadDTO>> buscarPorTipo(@RequestParam TipoPropiedad tipo) {
        return ResponseEntity.ok(propiedadService.buscarPorTipoPropiedad(tipo));
    }

    @GetMapping("/buscar/precio")
    public ResponseEntity<List<PropiedadDTO>> buscarPorPrecio(
            @RequestParam Double precioMin,
            @RequestParam Double precioMax) {
        return ResponseEntity.ok(propiedadService.buscarPorPrecioRango(precioMin, precioMax));
    }

    @GetMapping("/buscar/precio/paginado")
    public ResponseEntity<Page<PropiedadDTO>> buscarPorPrecioPaginado(
            @RequestParam Double precioMin,
            @RequestParam Double precioMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.buscarPorPrecioRangoPaginado(precioMin, precioMax, page, size));
    }

    @GetMapping("/buscar/habitaciones")
    public ResponseEntity<List<PropiedadDTO>> buscarPorHabitaciones(@RequestParam Integer habitaciones) {
        return ResponseEntity.ok(propiedadService.buscarPorNumHabitaciones(habitaciones));
    }

    @GetMapping("/buscar/propietario/{propietarioId}")
    public ResponseEntity<List<PropiedadDTO>> buscarPorPropietario(@PathVariable Long propietarioId) {
        return ResponseEntity.ok(propiedadService.buscarPorPropietario(propietarioId));
    }

    @GetMapping("/buscar/propietario/{propietarioId}/paginado")
    public ResponseEntity<Page<PropiedadDTO>> buscarPorPropietarioPaginado(
            @PathVariable Long propietarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.buscarPorPropietarioPaginado(propietarioId, page, size));
    }

    // Búsqueda avanzada
    @GetMapping("/buscar/avanzada")
    public ResponseEntity<Page<PropiedadDTO>> buscarAvanzada(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) Integer habitaciones,
            @RequestParam(required = false) TipoPropiedad tipo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.buscarAvanzada(ciudad, precioMin, precioMax, habitaciones, tipo, page, size));
    }

    @GetMapping("/buscar/texto")
    public ResponseEntity<List<PropiedadDTO>> buscarPorTexto(@RequestParam String texto) {
        return ResponseEntity.ok(propiedadService.buscarPorTexto(texto));
    }

    // Filtros de disponibilidad
    @GetMapping("/disponibles")
    public ResponseEntity<List<PropiedadDTO>> listarDisponibles() {
        return ResponseEntity.ok(propiedadService.listarDisponibles());
    }

    @GetMapping("/disponibles/paginado")
    public ResponseEntity<Page<PropiedadDTO>> listarDisponiblesPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.listarDisponiblesPaginado(page, size));
    }

    @GetMapping("/disponibles/ciudad")
    public ResponseEntity<List<PropiedadDTO>> buscarDisponiblesPorCiudad(@RequestParam String ciudad) {
        return ResponseEntity.ok(propiedadService.buscarDisponiblesPorCiudad(ciudad));
    }

    @GetMapping("/disponibles/ciudad/paginado")
    public ResponseEntity<Page<PropiedadDTO>> buscarDisponiblesPorCiudadPaginado(
            @RequestParam String ciudad,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(propiedadService.buscarDisponiblesPorCiudadPaginado(ciudad, page, size));
    }

    // Gestión de imágenes
    @PostMapping("/{id}/imagenes")
    public ResponseEntity<PropiedadDTO> agregarImagenes(
            @PathVariable Long id,
            @RequestBody List<String> imagenUrls) {
        return ResponseEntity.ok(propiedadService.agregarImagenes(id, imagenUrls));
    }

    @DeleteMapping("/{id}/imagenes")
    public ResponseEntity<PropiedadDTO> eliminarImagenes(@PathVariable Long id) {
        return ResponseEntity.ok(propiedadService.eliminarImagenes(id));
    }

    @PutMapping("/{id}/imagenes/{imagenId}/principal")
    public ResponseEntity<PropiedadDTO> establecerImagenPrincipal(
            @PathVariable Long id,
            @PathVariable Long imagenId) {
        return ResponseEntity.ok(propiedadService.establecerImagenPrincipal(id, imagenId));
    }

    // Estadísticas
    @GetMapping("/estadisticas/total")
    public ResponseEntity<Long> contarTotal() {
        return ResponseEntity.ok(propiedadService.contarTotal());
    }

    @GetMapping("/estadisticas/propietario/{propietarioId}")
    public ResponseEntity<Long> contarPorPropietario(@PathVariable Long propietarioId) {
        return ResponseEntity.ok(propiedadService.contarPorPropietario(propietarioId));
    }

    @GetMapping("/estadisticas/disponibles")
    public ResponseEntity<Long> contarDisponibles() {
        return ResponseEntity.ok(propiedadService.contarDisponibles());
    }

    @GetMapping("/estadisticas/ciudad")
    public ResponseEntity<Long> contarPorCiudad(@RequestParam String ciudad) {
        return ResponseEntity.ok(propiedadService.contarPorCiudad(ciudad));
    }

    @GetMapping("/estadisticas/tipo")
    public ResponseEntity<Long> contarPorTipo(@RequestParam TipoPropiedad tipo) {
        return ResponseEntity.ok(propiedadService.contarPorTipo(tipo));
    }

    // Validaciones
    @GetMapping("/{id}/existe")
    public ResponseEntity<Boolean> existe(@PathVariable Long id) {
        return ResponseEntity.ok(propiedadService.existe(id));
    }

    @GetMapping("/{id}/propietario/{usuarioId}")
    public ResponseEntity<Boolean> esPropietario(@PathVariable Long id, @PathVariable Long usuarioId) {
        return ResponseEntity.ok(propiedadService.esPropietario(id, usuarioId));
    }

    @GetMapping("/{id}/disponible")
    public ResponseEntity<Boolean> estaDisponible(@PathVariable Long id) {
        return ResponseEntity.ok(propiedadService.estaDisponible(id));
    }
}
