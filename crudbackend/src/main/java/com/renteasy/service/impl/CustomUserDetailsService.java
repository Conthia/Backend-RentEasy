package com.renteasy.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.renteasy.model.Usuario;
import com.renteasy.repository.UsuarioRepository;

/**
 * Servicio que carga los detalles del usuario desde la base de datos
 * para la autenticación de Spring Security.
 * Ahora busca por email en lugar de username
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        logger.info("🔍 CustomUserDetailsService.loadUserByUsername() llamado con: {}", email);
        logger.info("🔍 Buscando usuario por EMAIL en la base de datos...");
        
        try {
            // Spring Security llama a este método con el primer parámetro del
            // UsernamePasswordAuthenticationToken, que ahora será el email
            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> {
                        logger.error("❌ Usuario no encontrado con email: {}", email);
                        return new UsernameNotFoundException("Usuario no encontrado con email: " + email);
                    });

            logger.info("✅ Usuario encontrado: {} (ID: {}), Username: {}, Email: {}, Roles: {}", 
                    usuario.getNombre(), 
                    usuario.getId(),
                    usuario.getUsername(),
                    usuario.getEmail(),
                    usuario.getRoles().size());
            
            return usuario; // Usuario implementa UserDetails
        } catch (UsernameNotFoundException e) {
            logger.error("❌ UsernameNotFoundException: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("❌ Error al cargar usuario con email: " + email, e);
            throw new UsernameNotFoundException("Error al cargar usuario: " + e.getMessage(), e);
        }
    }
}



