    package com.renteasy.dto;

    import java.time.LocalDate;
    import java.time.LocalDateTime;

    public class ResenaDTO {

        private Long id;
        private String comentario;
        private Integer puntuacion;
        private LocalDate fecha;
        private LocalDateTime fechaCreacion;
        private Boolean verificada;
        private Boolean visible;
        private Long usuarioId;
        private String usuarioNombre;
        private Long propiedadId;
        private String propiedadTitulo;
        private String propiedadCiudad;

        // Constructor por defecto
        public ResenaDTO() {}

        // Getters y Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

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

        public LocalDate getFecha() {
            return fecha;
        }

        public void setFecha(LocalDate fecha) {
            this.fecha = fecha;
        }

        public LocalDateTime getFechaCreacion() {
            return fechaCreacion;
        }

        public void setFechaCreacion(LocalDateTime fechaCreacion) {
            this.fechaCreacion = fechaCreacion;
        }

        public Boolean getVerificada() {
            return verificada;
        }

        public void setVerificada(Boolean verificada) {
            this.verificada = verificada;
        }

        public Boolean getVisible() {
            return visible;
        }

        public void setVisible(Boolean visible) {
            this.visible = visible;
        }

        public Long getUsuarioId() {
            return usuarioId;
        }

        public void setUsuarioId(Long usuarioId) {
            this.usuarioId = usuarioId;
        }

        public String getUsuarioNombre() {
            return usuarioNombre;
        }

        public void setUsuarioNombre(String usuarioNombre) {
            this.usuarioNombre = usuarioNombre;
        }

        public Long getPropiedadId() {
            return propiedadId;
        }

        public void setPropiedadId(Long propiedadId) {
            this.propiedadId = propiedadId;
        }

        public String getPropiedadTitulo() {
            return propiedadTitulo;
        }

        public void setPropiedadTitulo(String propiedadTitulo) {
            this.propiedadTitulo = propiedadTitulo;
        }

        public String getPropiedadCiudad() {
            return propiedadCiudad;
        }

        public void setPropiedadCiudad(String propiedadCiudad) {
            this.propiedadCiudad = propiedadCiudad;
        }

        @Override
        public String toString() {
            return "ResenaDTO{" +
                    "id=" + id +
                    ", puntuacion=" + puntuacion +
                    ", fecha=" + fecha +
                    ", verificada=" + verificada +
                    '}';
        }
    }
