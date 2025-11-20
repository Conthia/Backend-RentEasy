package com.renteasy.service.impl;

import com.renteasy.dto.JwtResponseDTO;
import com.renteasy.dto.LoginRequestDTO;
import com.renteasy.dto.RegisterRequestDTO;
import com.renteasy.model.Rol;
import com.renteasy.model.RolEntity;
import com.renteasy.model.Usuario;
import com.renteasy.repository.RolRepository;
import com.renteasy.repository.UsuarioRepository;
import com.renteasy.security.jwt.JwtUtils;
import com.renteasy.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementación del servicio de autenticación
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * Autentica un usuario y genera un token JWT
     * Ahora usa email en lugar de username para la autenticación
     */
    @Override
    public JwtResponseDTO authenticateUser(LoginRequestDTO loginRequest) {
        try {
            logger.info("🔐 Iniciando autenticación para email: {}", loginRequest.getEmail());
            logger.info("🔐 Password recibido (hash): {}", loginRequest.getPassword() != null ? "***" : "null");
            
            // Usar email en lugar de username para la autenticación
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            logger.info("✅ Autenticación exitosa para: {}", loginRequest.getEmail());

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String jwt = jwtUtils.generateJwtToken(authentication);

            Usuario userDetails = (Usuario) authentication.getPrincipal();

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .toList();

            return JwtResponseDTO.builder()
                    .token(jwt)
                    .type("Bearer")
                    .id(userDetails.getId())
                    .username(userDetails.getUsername())
                    .email(userDetails.getEmail())
                    .nombre(userDetails.getNombre())
                    .apellido(userDetails.getApellido())
                    .telefono(userDetails.getTelefono())
                    .roles(roles)
                    .build();

        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            logger.error("❌ Credenciales inválidas durante autenticación: " + e.getMessage());
            throw new org.springframework.security.authentication.BadCredentialsException("Email o contraseña incorrectos");
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            logger.error("❌ Usuario no encontrado durante autenticación: " + e.getMessage());
            throw new org.springframework.security.authentication.BadCredentialsException("Email o contraseña incorrectos");
        } catch (Exception e) {
            logger.error("❌ Error durante autenticación: " + e.getMessage(), e);
            e.printStackTrace();
            throw new RuntimeException("Error al autenticar usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Registra un nuevo usuario en el sistema
     */
    @Override
    public String registerUser(RegisterRequestDTO registerRequest) {
        logger.info("📝 Iniciando registro para email: {}", registerRequest.getEmail());
        
        // Generar username automáticamente desde email si no se proporciona
        // El username es solo para uso interno de Spring Security, el usuario no lo ve
        String username = registerRequest.getUsername();
        if (username == null || username.trim().isEmpty()) {
            // Generar username desde email (parte antes del @)
            if (registerRequest.getEmail() != null && registerRequest.getEmail().contains("@")) {
                username = registerRequest.getEmail().split("@")[0].trim();
                
                // Validar que el username no esté vacío después del trim
                if (username == null || username.isEmpty()) {
                    throw new IllegalArgumentException("No se puede generar username: email inválido (sin parte antes del @)");
                }
                
                // Asegurar que el username tenga al menos 4 caracteres (validación de Usuario)
                if (username.length() < 4) {
                    // Si es muy corto, agregar un sufijo numérico
                    String suffix = String.valueOf(System.currentTimeMillis() % 10000);
                    username = username + suffix.substring(Math.max(0, suffix.length() - (4 - username.length())));
                }
                
                logger.info("🔧 Username generado automáticamente desde email: {}", username);
            } else {
                throw new IllegalArgumentException("No se puede generar username: email inválido");
            }
        } else {
            username = username.trim();
        }

        // Validación final: asegurar que username no sea null o vacío
        if (username == null || username.trim().isEmpty()) {
            logger.error("❌ Error crítico: username es null o vacío después de generación");
            throw new IllegalArgumentException("Error: No se pudo generar un username válido");
        }

        // Verificar si el username ya existe
        if (usuarioRepository.existsByUsername(username)) {
            // Si el username generado ya existe, agregar número incremental
            int counter = 1;
            String originalUsername = username;
            while (usuarioRepository.existsByUsername(username)) {
                username = originalUsername + counter;
                counter++;
                // Prevenir bucle infinito
                if (counter > 1000) {
                    // Si hay muchos conflictos, usar timestamp
                    username = originalUsername + "_" + System.currentTimeMillis();
                    break;
                }
            }
            logger.info("🔧 Username ajustado a: {} (el original ya existía)", username);
        }

        // Verificar si el email ya existe
        if (usuarioRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Error: El email ya está en uso!");
        }

        // Validación final antes de crear el usuario
        if (username == null || username.trim().isEmpty()) {
            logger.error("❌ Error crítico: username es null o vacío justo antes de crear el usuario");
            throw new IllegalArgumentException("Error: El username no puede ser null o vacío");
        }

        // Crear nuevo usuario
        Usuario user = new Usuario();
        user.setUsername(username.trim()); // Asegurar trim final
        logger.info("🔍 Username asignado al usuario: '{}' (longitud: {})", username.trim(), username.trim().length());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(encoder.encode(registerRequest.getPassword()));
        user.setNombre(registerRequest.getNombre());
        user.setApellido(registerRequest.getApellido() != null ? registerRequest.getApellido() : null);
        user.setTelefono(registerRequest.getTelefono());
        user.setActivo(true);
        
        logger.info("✅ Usuario creado: username={}, email={}", username, registerRequest.getEmail());

        // Asignar roles
        Set<String> strRoles = registerRequest.getRoles();
        Set<RolEntity> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            // Si no se especifican roles, asignar rol INQUILINO por defecto
            RolEntity userRole = rolRepository.findByNombre("ROLE_INQUILINO")
                    .orElseThrow(() -> new RuntimeException("Error: Rol INQUILINO no encontrado."));
            roles.add(userRole);
            user.setRol(Rol.INQUILINO); // Mantener compatibilidad
        } else {
            // Asignar los roles especificados
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin":
                        RolEntity adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                                .orElseThrow(() -> new RuntimeException("Error: Rol ADMIN no encontrado."));
                        roles.add(adminRole);
                        user.setRol(Rol.ADMIN); // Mantener compatibilidad
                        break;
                    case "propietario":
                        RolEntity propietarioRole = rolRepository.findByNombre("ROLE_PROPIETARIO")
                                .orElseThrow(() -> new RuntimeException("Error: Rol PROPIETARIO no encontrado."));
                        roles.add(propietarioRole);
                        user.setRol(Rol.PROPIETARIO); // Mantener compatibilidad
                        break;
                    default:
                        RolEntity userRole = rolRepository.findByNombre("ROLE_INQUILINO")
                                .orElseThrow(() -> new RuntimeException("Error: Rol INQUILINO no encontrado."));
                        roles.add(userRole);
                        user.setRol(Rol.INQUILINO); // Mantener compatibilidad
                }
            });
        }

        user.setRoles(roles);
        
        // Validación final antes de guardar
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            logger.error("❌ Error crítico: username es null o vacío justo antes de guardar");
            throw new IllegalArgumentException("Error: El username no puede ser null o vacío al guardar");
        }
        
        logger.info("💾 Guardando usuario con username: '{}'", user.getUsername());
        usuarioRepository.save(user);
        logger.info("✅ Usuario guardado exitosamente con ID: {}", user.getId());

        return "Usuario registrado exitosamente!";
    }

    /**
     * Verifica si un username está disponible
     */
    @Override
    public boolean isUsernameAvailable(String username) {
        return !usuarioRepository.existsByUsername(username);
    }

    /**
     * Verifica si un email está disponible
     */
    @Override
    public boolean isEmailAvailable(String email) {
        return !usuarioRepository.existsByEmail(email);
    }
}

