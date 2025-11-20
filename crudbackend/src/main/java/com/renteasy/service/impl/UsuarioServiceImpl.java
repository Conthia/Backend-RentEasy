package com.renteasy.service.impl;

import com.renteasy.dto.UsuarioCreateDTO;
import com.renteasy.dto.UsuarioDTO;
import com.renteasy.exception.BusinessException;
import com.renteasy.exception.ResourceNotFoundException;
import com.renteasy.exception.ValidationException;
import com.renteasy.mapper.UsuarioMapper;
import com.renteasy.model.Rol;
import com.renteasy.model.Usuario;
import com.renteasy.repository.UsuarioRepository;
import com.renteasy.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private UsuarioMapper mapper;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepo.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<UsuarioDTO> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return usuarioRepo.findAll(pageable).map(mapper::toDto);
    }

    @Override
    public UsuarioDTO obtenerPorId(Long id) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        return mapper.toDto(usuario);
    }

    @Override
    @Transactional
    public UsuarioDTO registrarUsuario(UsuarioCreateDTO dto) {
        // Validar que el email no esté en uso
        if (usuarioRepo.existsByEmail(dto.getEmail())) {
            throw new BusinessException("El email ya está registrado");
        }

        // Validar que el rol sea válido
        if (dto.getRol() == null) {
            throw new ValidationException("El rol es obligatorio");
        }

        // Crear usuario
        Usuario usuario = mapper.toEntity(dto);
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        Usuario guardado = usuarioRepo.save(usuario);
        return mapper.toDto(guardado);
    }

    @Override
    @Transactional
    public UsuarioDTO actualizarUsuario(Long id, UsuarioCreateDTO dto) {
        Usuario existente = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        // Validar que el email no esté en uso por otro usuario
        if (!existente.getEmail().equals(dto.getEmail()) && usuarioRepo.existsByEmail(dto.getEmail())) {
            throw new BusinessException("El email ya está registrado por otro usuario");
        }

        // Actualizar campos
        mapper.updateEntity(existente, dto);

        // Actualizar contraseña si se proporciona
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            existente.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        Usuario actualizado = usuarioRepo.save(existente);
        return mapper.toDto(actualizado);
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {
        if (!usuarioRepo.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }
        usuarioRepo.deleteById(id);
    }

    @Override
    public List<UsuarioDTO> buscarPorRol(Rol rol) {
        return usuarioRepo.findByRol(rol).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<UsuarioDTO> buscarPorRolPaginado(Rol rol, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Usuario> usuarios = usuarioRepo.findByRol(rol);
        List<UsuarioDTO> dtos = usuarios.stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        List<UsuarioDTO> pageContent = dtos.subList(start, end);
        
        return new PageImpl<>(pageContent, pageable, dtos.size());
    }

    @Override
    public List<UsuarioDTO> buscarPorNombre(String nombre) {
        return usuarioRepo.findByNombreContaining(nombre).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UsuarioDTO> buscarPorEmail(String email) {
        return usuarioRepo.findByEmailContaining(email).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UsuarioDTO> buscarActivos() {
        return usuarioRepo.findByActivo(true).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UsuarioDTO> buscarInactivos() {
        return usuarioRepo.findByActivo(false).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<UsuarioDTO> buscarActivosPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return usuarioRepo.findByActivo(true, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional
    public UsuarioDTO activarUsuario(Long id) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuario.setActivo(true);
        Usuario actualizado = usuarioRepo.save(usuario);
        return mapper.toDto(actualizado);
    }

    @Override
    @Transactional
    public UsuarioDTO desactivarUsuario(Long id) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuario.setActivo(false);
        Usuario actualizado = usuarioRepo.save(usuario);
        return mapper.toDto(actualizado);
    }

    @Override
    @Transactional
    public UsuarioDTO cambiarRol(Long id, Rol nuevoRol) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuario.setRol(nuevoRol);
        Usuario actualizado = usuarioRepo.save(usuario);
        return mapper.toDto(actualizado);
    }

    @Override
    @Transactional
    public boolean cambiarPassword(Long id, String passwordActual, String passwordNueva) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
            throw new BusinessException("La contraseña actual es incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioRepo.save(usuario);
        return true;
    }

    @Override
    public boolean existe(Long id) {
        return usuarioRepo.existsById(id);
    }

    @Override
    public boolean existeEmail(String email) {
        return usuarioRepo.existsByEmail(email);
    }

    @Override
    public boolean esEmailUnico(String email, Long idExcluir) {
        return !usuarioRepo.existsByEmail(email) || 
               usuarioRepo.findById(idExcluir)
                       .map(u -> u.getEmail().equals(email))
                       .orElse(false);
    }

    @Override
    public boolean validarPassword(Long id, String password) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        return passwordEncoder.matches(password, usuario.getPassword());
    }

    @Override
    public Long contarTotal() {
        return usuarioRepo.count();
    }

    @Override
    public Long contarPorRol(Rol rol) {
        return usuarioRepo.countByRol(rol);
    }

    @Override
    public Long contarActivos() {
        return usuarioRepo.countByActivo(true);
    }

    @Override
    public Long contarInactivos() {
        return usuarioRepo.countByActivo(false);
    }

    @Override
    public UsuarioDTO login(String email, String password) {
        Usuario usuario = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Credenciales inválidas"));

        if (!usuario.getActivo()) {
            throw new BusinessException("La cuenta está desactivada");
        }

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new BusinessException("Credenciales inválidas");
        }

        return mapper.toDto(usuario);
    }

    @Override
    public boolean verificarPassword(String password, String passwordHash) {
        return passwordEncoder.matches(password, passwordHash);
    }
}
