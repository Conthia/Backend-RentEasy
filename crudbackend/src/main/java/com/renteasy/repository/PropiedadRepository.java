package com.renteasy.repository;

import com.renteasy.model.Propiedad;
import com.renteasy.model.TipoPropiedad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropiedadRepository extends JpaRepository<Propiedad, Long> {
    
    List<Propiedad> findByCiudadContainingIgnoreCase(String ciudad);
    
    List<Propiedad> findByDisponible(Boolean disponible);
    
    List<Propiedad> findByTipoPropiedad(TipoPropiedad tipoPropiedad);
    
    List<Propiedad> findByPropietarioId(Long propietarioId);
    
    Page<Propiedad> findAll(Pageable pageable);
    
    Page<Propiedad> findByDisponible(Boolean disponible, Pageable pageable);
    
    Page<Propiedad> findByCiudadContainingIgnoreCase(String ciudad, Pageable pageable);
    
    @Query("SELECT p FROM Propiedad p WHERE p.ciudad LIKE %:ciudad% AND p.disponible = :disponible")
    Page<Propiedad> findByCiudadAndDisponible(@Param("ciudad") String ciudad, 
                                            @Param("disponible") Boolean disponible, 
                                            Pageable pageable);
    
    @Query("SELECT p FROM Propiedad p WHERE p.precioMensual BETWEEN :precioMin AND :precioMax")
    List<Propiedad> findByPrecioMensualBetween(@Param("precioMin") Double precioMin, 
                                             @Param("precioMax") Double precioMax);
    
    @Query("SELECT p FROM Propiedad p WHERE p.precioMensual BETWEEN :precioMin AND :precioMax AND p.disponible = :disponible")
    Page<Propiedad> findByPrecioMensualBetweenAndDisponible(@Param("precioMin") Double precioMin, 
                                                           @Param("precioMax") Double precioMax, 
                                                           @Param("disponible") Boolean disponible, 
                                                           Pageable pageable);
    
    @Query("SELECT p FROM Propiedad p WHERE p.numHabitaciones >= :habitaciones AND p.disponible = :disponible")
    List<Propiedad> findByNumHabitacionesGreaterThanEqualAndDisponible(@Param("habitaciones") Integer habitaciones, 
                                                                      @Param("disponible") Boolean disponible);
    
    @Query("SELECT p FROM Propiedad p WHERE p.tipoPropiedad = :tipo AND p.disponible = :disponible")
    List<Propiedad> findByTipoPropiedadAndDisponible(@Param("tipo") TipoPropiedad tipo, 
                                                    @Param("disponible") Boolean disponible);
    
    @Query("SELECT p FROM Propiedad p WHERE p.ciudad LIKE %:ciudad% AND p.precioMensual BETWEEN :precioMin AND :precioMax AND p.disponible = :disponible")
    Page<Propiedad> findByCiudadAndPrecioMensualBetweenAndDisponible(@Param("ciudad") String ciudad,
                                                                    @Param("precioMin") Double precioMin,
                                                                    @Param("precioMax") Double precioMax,
                                                                    @Param("disponible") Boolean disponible,
                                                                    Pageable pageable);
    
    @Query("SELECT p FROM Propiedad p WHERE p.ciudad LIKE %:ciudad% AND p.numHabitaciones >= :habitaciones AND p.disponible = :disponible")
    Page<Propiedad> findByCiudadAndNumHabitacionesGreaterThanEqualAndDisponible(@Param("ciudad") String ciudad,
                                                                               @Param("habitaciones") Integer habitaciones,
                                                                               @Param("disponible") Boolean disponible,
                                                                               Pageable pageable);
    
    @Query("SELECT p FROM Propiedad p WHERE p.ciudad LIKE %:ciudad% AND p.tipoPropiedad = :tipo AND p.disponible = :disponible")
    Page<Propiedad> findByCiudadAndTipoPropiedadAndDisponible(@Param("ciudad") String ciudad,
                                                             @Param("tipo") TipoPropiedad tipo,
                                                             @Param("disponible") Boolean disponible,
                                                             Pageable pageable);
    
    @Query("SELECT COUNT(p) FROM Propiedad p WHERE p.propietario.id = :propietarioId")
    Long countByPropietarioId(@Param("propietarioId") Long propietarioId);
    
    @Query("SELECT COUNT(p) FROM Propiedad p WHERE p.disponible = :disponible")
    Long countByDisponible(@Param("disponible") Boolean disponible);
    
    @Query("SELECT p FROM Propiedad p WHERE p.titulo LIKE %:titulo% OR p.descripcion LIKE %:descripcion%")
    List<Propiedad> findByTituloContainingOrDescripcionContaining(@Param("titulo") String titulo, 
                                                                 @Param("descripcion") String descripcion);
    
    @Query("SELECT DISTINCT p FROM Propiedad p " +
           "LEFT JOIN FETCH p.propietario " +
           "LEFT JOIN FETCH p.imagenes " +
           "WHERE p.id = :id")
    java.util.Optional<Propiedad> findByIdWithRelations(@Param("id") Long id);
}
