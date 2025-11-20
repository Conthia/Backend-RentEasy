package com.renteasy.controller;

import com.renteasy.dto.ContactoDTO;
import com.renteasy.service.ContactoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contactos")
@CrossOrigin(origins = "http://localhost:4200")
public class ContactoController {

    @Autowired
    private ContactoService contactoService;

    // Crear un nuevo mensaje de contacto (público - sin autenticación)
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearContacto(@Valid @RequestBody ContactoDTO contactoDTO) {
        ContactoDTO contacto = contactoService.crearContacto(contactoDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "mensaje", "Mensaje enviado exitosamente. Nos pondremos en contacto contigo pronto.",
            "contacto", contacto
        ));
    }

    // Obtener todos los mensajes (solo administradores)
    @GetMapping
    public ResponseEntity<List<ContactoDTO>> listarTodos() {
        return ResponseEntity.ok(contactoService.listarTodos());
    }

    // Obtener mensajes paginados (solo administradores)
    @GetMapping("/paginado")
    public ResponseEntity<Page<ContactoDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(contactoService.listarPaginado(page, size));
    }

    // Obtener mensaje por ID (solo administradores)
    @GetMapping("/{id}")
    public ResponseEntity<ContactoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(contactoService.obtenerPorId(id));
    }

    // Marcar como leído (solo administradores)
    @PutMapping("/{id}/leido")
    public ResponseEntity<ContactoDTO> marcarComoLeido(@PathVariable Long id) {
        return ResponseEntity.ok(contactoService.marcarComoLeido(id));
    }

    // Marcar como respondido (solo administradores)
    @PutMapping("/{id}/respondido")
    public ResponseEntity<ContactoDTO> marcarComoRespondido(@PathVariable Long id) {
        return ResponseEntity.ok(contactoService.marcarComoRespondido(id));
    }

    // Obtener mensajes no leídos (solo administradores)
    @GetMapping("/no-leidos")
    public ResponseEntity<List<ContactoDTO>> obtenerNoLeidos() {
        return ResponseEntity.ok(contactoService.obtenerNoLeidos());
    }

    // Obtener mensajes no respondidos (solo administradores)
    @GetMapping("/no-respondidos")
    public ResponseEntity<List<ContactoDTO>> obtenerNoRespondidos() {
        return ResponseEntity.ok(contactoService.obtenerNoRespondidos());
    }

    // Contar mensajes no leídos (solo administradores)
    @GetMapping("/estadisticas/no-leidos")
    public ResponseEntity<Map<String, Long>> contarNoLeidos() {
        return ResponseEntity.ok(Map.of("total", contactoService.contarNoLeidos()));
    }

    // Contar mensajes no respondidos (solo administradores)
    @GetMapping("/estadisticas/no-respondidos")
    public ResponseEntity<Map<String, Long>> contarNoRespondidos() {
        return ResponseEntity.ok(Map.of("total", contactoService.contarNoRespondidos()));
    }

    // Eliminar mensaje (solo administradores)
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        contactoService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Mensaje eliminado exitosamente"));
    }
}










