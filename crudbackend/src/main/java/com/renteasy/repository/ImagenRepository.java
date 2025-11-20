package com.renteasy.repository;

import com.renteasy.model.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ImagenRepository extends JpaRepository<Imagen, Long> {
    
    List<Imagen> findByPropiedadId(Long propiedadId);
    
    List<Imagen> findByPropiedadIdOrderByOrdenAsc(Long propiedadId);
    
    List<Imagen> findByPropiedadIdAndEsPrincipal(Long propiedadId, Boolean esPrincipal);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Imagen i WHERE i.propiedad.id = :propiedadId")
    void deleteAllByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT i FROM Imagen i WHERE i.propiedad.id = :propiedadId AND i.esPrincipal = true")
    Imagen findPrincipalByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Query("SELECT COUNT(i) FROM Imagen i WHERE i.propiedad.id = :propiedadId")
    Long countByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Imagen i SET i.esPrincipal = false WHERE i.propiedad.id = :propiedadId")
    void unsetAllPrincipalByPropiedadId(@Param("propiedadId") Long propiedadId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Imagen i SET i.esPrincipal = true WHERE i.id = :imagenId")
    void setPrincipalById(@Param("imagenId") Long imagenId);
}
