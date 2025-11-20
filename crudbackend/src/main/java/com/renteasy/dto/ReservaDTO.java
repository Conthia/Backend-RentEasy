package com.renteasy.dto;

import com.renteasy.model.EstadoReserva;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReservaDTO {

    private Long id;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Double montoTotal;
    private EstadoReserva estado;
    private LocalDateTime fechaCreacion;
    private String comentarios;
    private LocalDateTime fechaConfirmacion;
    private LocalDateTime fechaCancelacion;
    private String motivoCancelacion;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private Long propiedadId;
    private String propiedadTitulo;
    private String propiedadCiudad;
    private String propiedadDireccion;
    private Double propiedadPrecioMensual;
    private Long diasEstadia;
    private Integer numeroOrdenUsuario; // Número secuencial de la reserva para este usuario (1, 2, 3...)

    // Constructor por defecto
    public ReservaDTO() {}

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(Double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public LocalDateTime getFechaConfirmacion() {
        return fechaConfirmacion;
    }

    public void setFechaConfirmacion(LocalDateTime fechaConfirmacion) {
        this.fechaConfirmacion = fechaConfirmacion;
    }

    public LocalDateTime getFechaCancelacion() {
        return fechaCancelacion;
    }

    public void setFechaCancelacion(LocalDateTime fechaCancelacion) {
        this.fechaCancelacion = fechaCancelacion;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public void setMotivoCancelacion(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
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

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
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

    public String getPropiedadDireccion() {
        return propiedadDireccion;
    }

    public void setPropiedadDireccion(String propiedadDireccion) {
        this.propiedadDireccion = propiedadDireccion;
    }

    public Double getPropiedadPrecioMensual() {
        return propiedadPrecioMensual;
    }

    public void setPropiedadPrecioMensual(Double propiedadPrecioMensual) {
        this.propiedadPrecioMensual = propiedadPrecioMensual;
    }

    public Long getDiasEstadia() {
        return diasEstadia;
    }

    public void setDiasEstadia(Long diasEstadia) {
        this.diasEstadia = diasEstadia;
    }

    public Integer getNumeroOrdenUsuario() {
        return numeroOrdenUsuario;
    }

    public void setNumeroOrdenUsuario(Integer numeroOrdenUsuario) {
        this.numeroOrdenUsuario = numeroOrdenUsuario;
    }

    @Override
    public String toString() {
        return "ReservaDTO{" +
                "id=" + id +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", montoTotal=" + montoTotal +
                ", estado=" + estado +
                '}';
    }
}
