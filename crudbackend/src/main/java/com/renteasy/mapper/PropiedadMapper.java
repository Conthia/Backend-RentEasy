package com.renteasy.mapper;

import com.renteasy.dto.PropiedadCreateDTO;
import com.renteasy.dto.PropiedadDTO;
import com.renteasy.model.Imagen;
import com.renteasy.model.Propiedad;
import com.renteasy.model.Resena;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PropiedadMapper {

    public PropiedadDTO toDto(Propiedad p) {
        PropiedadDTO dto = new PropiedadDTO();
        dto.setId(p.getId());
        dto.setTitulo(p.getTitulo());
        dto.setDescripcion(p.getDescripcion());
        dto.setCiudad(p.getCiudad());
        dto.setDireccion(p.getDireccion());
        dto.setPrecioMensual(p.getPrecioMensual());
        dto.setNumHabitaciones(p.getNumHabitaciones());
        dto.setNumBanos(p.getNumBanos());
        dto.setDisponible(p.getDisponible());
        dto.setFechaPublicacion(p.getFechaPublicacion());
        dto.setMetrosCuadrados(p.getMetrosCuadrados());
        dto.setTipoPropiedad(p.getTipoPropiedad());
        dto.setMascotasPermitidas(p.getMascotasPermitidas());
        dto.setFumadoresPermitidos(p.getFumadoresPermitidos());
        dto.setGarajeIncluido(p.getGarajeIncluido());
        dto.setAscensor(p.getAscensor());
        dto.setBalconTerraza(p.getBalconTerraza());

        // Información del propietario
        try {
            if (p.getPropietario() != null) {
                dto.setPropietarioNombre(p.getPropietario().getNombre());
                dto.setPropietarioEmail(p.getPropietario().getEmail());
                dto.setPropietarioTelefono(p.getPropietario().getTelefono());
            }
        } catch (Exception e) {
            // Si hay un error al acceder al propietario (lazy loading fuera de sesión),
            // dejar los campos vacíos
            dto.setPropietarioNombre(null);
            dto.setPropietarioEmail(null);
            dto.setPropietarioTelefono(null);
        }

        // URLs de imágenes
        try {
            if (p.getImagenes() != null && !p.getImagenes().isEmpty()) {
                dto.setImagenUrls(p.getImagenes().stream()
                        .filter(img -> img != null && img.getUrl() != null)
                        .sorted((i1, i2) -> {
                            // Ordenar por orden, luego por esPrincipal
                            int orderCompare = Integer.compare(
                                    i1.getOrden() != null ? i1.getOrden() : 0,
                                    i2.getOrden() != null ? i2.getOrden() : 0
                            );
                            if (orderCompare != 0) return orderCompare;
                            return Boolean.compare(i2.getEsPrincipal() != null ? i2.getEsPrincipal() : false,
                                    i1.getEsPrincipal() != null ? i1.getEsPrincipal() : false);
                        })
                        .map(Imagen::getUrl)
                        .collect(Collectors.toList()));
            } else {
                dto.setImagenUrls(Collections.emptyList());
            }
        } catch (Exception e) {
            // Si hay un error al acceder a las imágenes (lazy loading fuera de sesión),
            // establecer lista vacía
            dto.setImagenUrls(Collections.emptyList());
        }

        // Calcular puntuación promedio y total de reseñas
        try {
            List<Resena> resenas = p.getResenas();
            if (resenas != null && !resenas.isEmpty()) {
                List<Integer> puntuaciones = resenas.stream()
                        .filter(resena -> resena != null && resena.getVisible() != null && resena.getVisible())
                        .map(resena -> resena.getPuntuacion())
                        .filter(puntuacion -> puntuacion != null)
                        .collect(Collectors.toList());

                if (!puntuaciones.isEmpty()) {
                    double promedio = puntuaciones.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                    dto.setPuntuacionPromedio(Math.round(promedio * 10.0) / 10.0); // Redondear a 1 decimal
                    dto.setTotalResenas(puntuaciones.size());
                } else {
                    dto.setPuntuacionPromedio(0.0);
                    dto.setTotalResenas(0);
                }
            } else {
                dto.setPuntuacionPromedio(0.0);
                dto.setTotalResenas(0);
            }
        } catch (Exception e) {
            // Si hay un error al acceder a las reseñas (por ejemplo, lazy loading fuera de sesión),
            // establecer valores por defecto
            dto.setPuntuacionPromedio(0.0);
            dto.setTotalResenas(0);
        }

        return dto;
    }

    public Propiedad toEntity(PropiedadCreateDTO dto) {
        Propiedad p = new Propiedad();
        p.setTitulo(dto.getTitulo());
        p.setDescripcion(dto.getDescripcion());
        p.setCiudad(dto.getCiudad());
        p.setDireccion(dto.getDireccion());
        p.setPrecioMensual(dto.getPrecioMensual());
        p.setNumHabitaciones(dto.getNumHabitaciones());
        p.setNumBanos(dto.getNumBanos());
        p.setDisponible(dto.getDisponible() == null ? true : dto.getDisponible());
        p.setMetrosCuadrados(dto.getMetrosCuadrados());
        p.setTipoPropiedad(dto.getTipoPropiedad());
        p.setMascotasPermitidas(dto.getMascotasPermitidas() != null ? dto.getMascotasPermitidas() : false);
        p.setFumadoresPermitidos(dto.getFumadoresPermitidos() != null ? dto.getFumadoresPermitidos() : false);
        p.setGarajeIncluido(dto.getGarajeIncluido() != null ? dto.getGarajeIncluido() : false);
        p.setAscensor(dto.getAscensor() != null ? dto.getAscensor() : false);
        p.setBalconTerraza(dto.getBalconTerraza() != null ? dto.getBalconTerraza() : false);
        // imágenes y propietario se asignan en el servicio para manejar relaciones
        return p;
    }

    public void updateEntity(Propiedad existing, PropiedadCreateDTO dto) {
        existing.setTitulo(dto.getTitulo());
        existing.setDescripcion(dto.getDescripcion());
        existing.setCiudad(dto.getCiudad());
        existing.setDireccion(dto.getDireccion());
        existing.setPrecioMensual(dto.getPrecioMensual());
        existing.setNumHabitaciones(dto.getNumHabitaciones());
        existing.setNumBanos(dto.getNumBanos());
        existing.setDisponible(dto.getDisponible() != null ? dto.getDisponible() : existing.getDisponible());
        existing.setMetrosCuadrados(dto.getMetrosCuadrados());
        existing.setTipoPropiedad(dto.getTipoPropiedad());
        existing.setMascotasPermitidas(dto.getMascotasPermitidas() != null ? dto.getMascotasPermitidas() : existing.getMascotasPermitidas());
        existing.setFumadoresPermitidos(dto.getFumadoresPermitidos() != null ? dto.getFumadoresPermitidos() : existing.getFumadoresPermitidos());
        existing.setGarajeIncluido(dto.getGarajeIncluido() != null ? dto.getGarajeIncluido() : existing.getGarajeIncluido());
        existing.setAscensor(dto.getAscensor() != null ? dto.getAscensor() : existing.getAscensor());
        existing.setBalconTerraza(dto.getBalconTerraza() != null ? dto.getBalconTerraza() : existing.getBalconTerraza());
    }
}
