package com.renteasy.dto;

import com.renteasy.model.TipoPropiedad;

import java.time.LocalDate;
import java.util.List;

public class PropiedadDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private String ciudad;
    private String direccion;
    private Double precioMensual;
    private Integer numHabitaciones;
    private Integer numBanos;
    private Boolean disponible;
    private LocalDate fechaPublicacion;
    private Integer metrosCuadrados;
    private TipoPropiedad tipoPropiedad;
    private Boolean mascotasPermitidas;
    private Boolean fumadoresPermitidos;
    private Boolean garajeIncluido;
    private Boolean ascensor;
    private Boolean balconTerraza;
    private String propietarioNombre; // info mínima del propietario
    private String propietarioEmail;
    private String propietarioTelefono;
    private List<String> imagenUrls;
    private Double puntuacionPromedio;
    private Integer totalResenas;

    // Constructor por defecto
    public PropiedadDTO() {}

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Double getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(Double precioMensual) {
        this.precioMensual = precioMensual;
    }

    public Integer getNumHabitaciones() {
        return numHabitaciones;
    }

    public void setNumHabitaciones(Integer numHabitaciones) {
        this.numHabitaciones = numHabitaciones;
    }

    public Integer getNumBanos() {
        return numBanos;
    }

    public void setNumBanos(Integer numBanos) {
        this.numBanos = numBanos;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Integer getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(Integer metrosCuadrados) {
        this.metrosCuadrados = metrosCuadrados;
    }

    public TipoPropiedad getTipoPropiedad() {
        return tipoPropiedad;
    }

    public void setTipoPropiedad(TipoPropiedad tipoPropiedad) {
        this.tipoPropiedad = tipoPropiedad;
    }

    public Boolean getMascotasPermitidas() {
        return mascotasPermitidas;
    }

    public void setMascotasPermitidas(Boolean mascotasPermitidas) {
        this.mascotasPermitidas = mascotasPermitidas;
    }

    public Boolean getFumadoresPermitidos() {
        return fumadoresPermitidos;
    }

    public void setFumadoresPermitidos(Boolean fumadoresPermitidos) {
        this.fumadoresPermitidos = fumadoresPermitidos;
    }

    public Boolean getGarajeIncluido() {
        return garajeIncluido;
    }

    public void setGarajeIncluido(Boolean garajeIncluido) {
        this.garajeIncluido = garajeIncluido;
    }

    public Boolean getAscensor() {
        return ascensor;
    }

    public void setAscensor(Boolean ascensor) {
        this.ascensor = ascensor;
    }

    public Boolean getBalconTerraza() {
        return balconTerraza;
    }

    public void setBalconTerraza(Boolean balconTerraza) {
        this.balconTerraza = balconTerraza;
    }

    public String getPropietarioNombre() {
        return propietarioNombre;
    }

    public void setPropietarioNombre(String propietarioNombre) {
        this.propietarioNombre = propietarioNombre;
    }

    public String getPropietarioEmail() {
        return propietarioEmail;
    }

    public void setPropietarioEmail(String propietarioEmail) {
        this.propietarioEmail = propietarioEmail;
    }

    public String getPropietarioTelefono() {
        return propietarioTelefono;
    }

    public void setPropietarioTelefono(String propietarioTelefono) {
        this.propietarioTelefono = propietarioTelefono;
    }

    public List<String> getImagenUrls() {
        return imagenUrls;
    }

    public void setImagenUrls(List<String> imagenUrls) {
        this.imagenUrls = imagenUrls;
    }

    public Double getPuntuacionPromedio() {
        return puntuacionPromedio;
    }

    public void setPuntuacionPromedio(Double puntuacionPromedio) {
        this.puntuacionPromedio = puntuacionPromedio;
    }

    public Integer getTotalResenas() {
        return totalResenas;
    }

    public void setTotalResenas(Integer totalResenas) {
        this.totalResenas = totalResenas;
    }

    @Override
    public String toString() {
        return "PropiedadDTO{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", ciudad='" + ciudad + '\'' +
                ", precioMensual=" + precioMensual +
                ", disponible=" + disponible +
                '}';
    }
}
