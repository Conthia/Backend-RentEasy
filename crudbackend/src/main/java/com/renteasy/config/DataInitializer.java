package com.renteasy.config;

import com.renteasy.model.Rol;
import com.renteasy.model.RolEntity;
import com.renteasy.model.Usuario;
import com.renteasy.repository.RolRepository;
import com.renteasy.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Carga los roles por defecto y datos iniciales al iniciar la aplicación
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        // Cargar roles primero
        createRoles();
        
        // Solo crear datos de prueba si no existen usuarios
        if (usuarioRepository.count() == 0) {
            createInitialData();
        }
    }

    /**
     * Crea los roles por defecto si no existen
     */
    private void createRoles() {
        createRoleIfNotExists("ROLE_ADMIN", "Administrador del sistema");
        createRoleIfNotExists("ROLE_PROPIETARIO", "Usuario con permisos de propietario");
        createRoleIfNotExists("ROLE_INQUILINO", "Usuario con permisos de inquilino");
    }

    /**
     * Crea un rol si no existe
     */
    private void createRoleIfNotExists(String nombre, String descripcion) {
        rolRepository.findByNombre(nombre).orElseGet(() -> {
            RolEntity rol = new RolEntity();
            rol.setNombre(nombre);
            rol.setDescripcion(descripcion);
            rolRepository.save(rol);
            System.out.println("✅ Rol creado: " + nombre);
            return rol;
        });
    }

    /**
     * Crea usuarios iniciales con roles asignados
     */
    private void createInitialData() {
        // Obtener roles
        RolEntity adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Rol ADMIN no encontrado"));
        RolEntity propietarioRole = rolRepository.findByNombre("ROLE_PROPIETARIO")
                .orElseThrow(() -> new RuntimeException("Rol PROPIETARIO no encontrado"));
        RolEntity inquilinoRole = rolRepository.findByNombre("ROLE_INQUILINO")
                .orElseThrow(() -> new RuntimeException("Rol INQUILINO no encontrado"));

        // Crear usuario administrador
        Usuario admin = new Usuario();
        admin.setUsername("admin");
        admin.setNombre("Administrador");
        admin.setApellido("Sistema");
        admin.setEmail("admin@renteasy.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setTelefono("123456789");
        admin.setRol(Rol.ADMIN); // Mantener compatibilidad
        admin.setActivo(true);
        Set<RolEntity> adminRoles = new HashSet<>();
        adminRoles.add(adminRole);
        admin.setRoles(adminRoles);
        usuarioRepository.save(admin);

        // Crear usuario propietario de ejemplo
        Usuario propietario = new Usuario();
        propietario.setUsername("maria");
        propietario.setNombre("María");
        propietario.setApellido("García");
        propietario.setEmail("maria@example.com");
        propietario.setPassword(passwordEncoder.encode("123456"));
        propietario.setTelefono("987654321");
        propietario.setRol(Rol.PROPIETARIO); // Mantener compatibilidad
        propietario.setActivo(true);
        Set<RolEntity> propietarioRoles = new HashSet<>();
        propietarioRoles.add(propietarioRole);
        propietario.setRoles(propietarioRoles);
        usuarioRepository.save(propietario);

        // Crear usuario inquilino de ejemplo
        Usuario inquilino = new Usuario();
        inquilino.setUsername("carlos");
        inquilino.setNombre("Carlos");
        inquilino.setApellido("López");
        inquilino.setEmail("carlos@example.com");
        inquilino.setPassword(passwordEncoder.encode("123456"));
        inquilino.setTelefono("555666777");
        inquilino.setRol(Rol.INQUILINO); // Mantener compatibilidad
        inquilino.setActivo(true);
        Set<RolEntity> inquilinoRoles = new HashSet<>();
        inquilinoRoles.add(inquilinoRole);
        inquilino.setRoles(inquilinoRoles);
        usuarioRepository.save(inquilino);

        System.out.println("✅ Datos iniciales creados:");
        System.out.println("   👤 Admin: admin@renteasy.com / admin123");
        System.out.println("   🏠 Propietario: maria@example.com / 123456");
        System.out.println("   🏠 Inquilino: carlos@example.com / 123456");
    }
}
