package com.renteasy.dto;

import jakarta.validation.constraints.*;

public class ResenaCreateDTO {

    @NotBlank(message = "El comentario es obligatorio")
    @Size(min = 10, max = 1000, message = "El comentario debe tener entre 10 y 1000 caracteres")
    private String comentario;

    @NotNull(message = "La puntuación es obligatoria")
    @Min(value = 1, message = "La puntuación mínima es 1")
    @Max(value = 5, message = "La puntuación máxima es 5")
    private Integer puntuacion;

    @NotNull(message = "El ID del usuario es obligatorio")
    private Long usuarioId;

    @NotNull(message = "El ID de la propiedad es obligatorio")
    private Long propiedadId;

    // Constructor por defecto
    public ResenaCreateDTO() {}

    // Getters y Setters
    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(Integer puntuacion) {
        this.puntuacion = puntuacion;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getPropiedadId() {
        return propiedadId;
    }

    public void setPropiedadId(Long propiedadId) {
        this.propiedadId = propiedadId;
    }

    @Override
    public String toString() {
        return "ResenaCreateDTO{" +
                "puntuacion=" + puntuacion +
                ", usuarioId=" + usuarioId +
                ", propiedadId=" + propiedadId +
                '}';
    }
}
