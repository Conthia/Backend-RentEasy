package com.renteasy.controller;

import com.renteasy.dto.UsuarioCreateDTO;
import com.renteasy.dto.UsuarioDTO;
import com.renteasy.model.Rol;
import com.renteasy.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:4200")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // Operaciones básicas CRUD
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<UsuarioDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(usuarioService.listarPaginado(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody UsuarioCreateDTO dto) {
        UsuarioDTO nuevoUsuario = usuarioService.registrarUsuario(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioCreateDTO dto) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    // Búsquedas y filtros
    @GetMapping("/buscar/rol")
    public ResponseEntity<List<UsuarioDTO>> buscarPorRol(@RequestParam Rol rol) {
        return ResponseEntity.ok(usuarioService.buscarPorRol(rol));
    }

    @GetMapping("/buscar/rol/paginado")
    public ResponseEntity<Page<UsuarioDTO>> buscarPorRolPaginado(
            @RequestParam Rol rol,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(usuarioService.buscarPorRolPaginado(rol, page, size));
    }

    @GetMapping("/buscar/nombre")
    public ResponseEntity<List<UsuarioDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(usuarioService.buscarPorNombre(nombre));
    }

    @GetMapping("/buscar/email")
    public ResponseEntity<List<UsuarioDTO>> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(email));
    }

    @GetMapping("/activos")
    public ResponseEntity<List<UsuarioDTO>> buscarActivos() {
        return ResponseEntity.ok(usuarioService.buscarActivos());
    }

    @GetMapping("/inactivos")
    public ResponseEntity<List<UsuarioDTO>> buscarInactivos() {
        return ResponseEntity.ok(usuarioService.buscarInactivos());
    }

    @GetMapping("/activos/paginado")
    public ResponseEntity<Page<UsuarioDTO>> buscarActivosPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(usuarioService.buscarActivosPaginado(page, size));
    }

    // Gestión de cuentas
    @PutMapping("/{id}/activar")
    public ResponseEntity<UsuarioDTO> activar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.activarUsuario(id));
    }

    @PutMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioDTO> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.desactivarUsuario(id));
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<UsuarioDTO> cambiarRol(@PathVariable Long id, @RequestParam Rol nuevoRol) {
        return ResponseEntity.ok(usuarioService.cambiarRol(id, nuevoRol));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Boolean> cambiarPassword(
            @PathVariable Long id,
            @RequestParam String passwordActual,
            @RequestParam String passwordNueva) {
        return ResponseEntity.ok(usuarioService.cambiarPassword(id, passwordActual, passwordNueva));
    }

    // Validaciones
    @GetMapping("/{id}/existe")
    public ResponseEntity<Boolean> existe(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.existe(id));
    }

    @GetMapping("/email/{email}/existe")
    public ResponseEntity<Boolean> existeEmail(@PathVariable String email) {
        return ResponseEntity.ok(usuarioService.existeEmail(email));
    }

    @GetMapping("/email/{email}/unico")
    public ResponseEntity<Boolean> esEmailUnico(
            @PathVariable String email,
            @RequestParam(required = false) Long idExcluir) {
        return ResponseEntity.ok(usuarioService.esEmailUnico(email, idExcluir));
    }

    @PostMapping("/{id}/validar-password")
    public ResponseEntity<Boolean> validarPassword(@PathVariable Long id, @RequestParam String password) {
        return ResponseEntity.ok(usuarioService.validarPassword(id, password));
    }

    // Estadísticas
    @GetMapping("/estadisticas/total")
    public ResponseEntity<Long> contarTotal() {
        return ResponseEntity.ok(usuarioService.contarTotal());
    }

    @GetMapping("/estadisticas/rol")
    public ResponseEntity<Long> contarPorRol(@RequestParam Rol rol) {
        return ResponseEntity.ok(usuarioService.contarPorRol(rol));
    }

    @GetMapping("/estadisticas/activos")
    public ResponseEntity<Long> contarActivos() {
        return ResponseEntity.ok(usuarioService.contarActivos());
    }

    @GetMapping("/estadisticas/inactivos")
    public ResponseEntity<Long> contarInactivos() {
        return ResponseEntity.ok(usuarioService.contarInactivos());
    }

    // Autenticación
    @PostMapping("/login")
    public ResponseEntity<UsuarioDTO> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        return ResponseEntity.ok(usuarioService.login(email, password));
    }

    @PostMapping("/verificar-password")
    public ResponseEntity<Boolean> verificarPassword(
            @RequestParam String password,
            @RequestParam String passwordHash) {
        return ResponseEntity.ok(usuarioService.verificarPassword(password, passwordHash));
    }
}
