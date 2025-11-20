package com.renteasy.repository;

import com.renteasy.model.Rol;
import com.renteasy.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByUsername(String username);
    
    Optional<Usuario> findByEmail(String email);
    
    List<Usuario> findByRol(Rol rol);
    
    List<Usuario> findByActivo(Boolean activo);
    
    Page<Usuario> findByActivo(Boolean activo, Pageable pageable);
    
    @Query("SELECT u FROM Usuario u WHERE u.nombre LIKE %:nombre%")
    List<Usuario> findByNombreContaining(@Param("nombre") String nombre);
    
    @Query("SELECT u FROM Usuario u WHERE u.email LIKE %:email%")
    List<Usuario> findByEmailContaining(@Param("email") String email);
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.rol = :rol")
    Long countByRol(@Param("rol") Rol rol);
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.activo = :activo")
    Long countByActivo(@Param("activo") Boolean activo);
    
    @Query("SELECT u FROM Usuario u WHERE u.rol = :rol AND u.activo = :activo")
    List<Usuario> findByRolAndActivo(@Param("rol") Rol rol, @Param("activo") Boolean activo);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.nombre = :rolNombre")
    Optional<Usuario> findByRolNombre(@Param("rolNombre") String rolNombre);
}
