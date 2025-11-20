package com.renteasy.service;

import com.renteasy.dto.UsuarioCreateDTO;
import com.renteasy.dto.UsuarioDTO;
import com.renteasy.model.Rol;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UsuarioService {
    

    List<UsuarioDTO> listarTodos();
    Page<UsuarioDTO> listarPaginado(int page, int size);
    UsuarioDTO obtenerPorId(Long id);
    UsuarioDTO registrarUsuario(UsuarioCreateDTO dto);
    UsuarioDTO actualizarUsuario(Long id, UsuarioCreateDTO dto);
    void eliminarUsuario(Long id);
    

    List<UsuarioDTO> buscarPorRol(Rol rol);
    Page<UsuarioDTO> buscarPorRolPaginado(Rol rol, int page, int size);
    List<UsuarioDTO> buscarPorNombre(String nombre);
    List<UsuarioDTO> buscarPorEmail(String email);
    List<UsuarioDTO> buscarActivos();
    List<UsuarioDTO> buscarInactivos();
    Page<UsuarioDTO> buscarActivosPaginado(int page, int size);
    

    UsuarioDTO activarUsuario(Long id);
    UsuarioDTO desactivarUsuario(Long id);
    UsuarioDTO cambiarRol(Long id, Rol nuevoRol);
    boolean cambiarPassword(Long id, String passwordActual, String passwordNueva);
    

    boolean existe(Long id);
    boolean existeEmail(String email);
    boolean esEmailUnico(String email, Long idExcluir);
    boolean validarPassword(Long id, String password);
    

    Long contarTotal();
    Long contarPorRol(Rol rol);
    Long contarActivos();
    Long contarInactivos();
    

    UsuarioDTO login(String email, String password);
    boolean verificarPassword(String password, String passwordHash);
}
