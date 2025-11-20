package com.renteasy.dto;

import com.renteasy.model.TipoPropiedad;
import jakarta.validation.constraints.*;

import java.util.List;

public class PropiedadCreateDTO {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 5, max = 200, message = "El título debe tener entre 5 y 200 caracteres")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 2000, message = "La descripción debe tener entre 10 y 2000 caracteres")
    private String descripcion;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100, message = "La ciudad no puede tener más de 100 caracteres")
    private String ciudad;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 300, message = "La dirección no puede tener más de 300 caracteres")
    private String direccion;

    @NotNull(message = "El precio mensual es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio mensual debe ser mayor a 0")
    @DecimalMax(value = "999999.99", message = "El precio mensual no puede ser mayor a 999,999.99")
    private Double precioMensual;

    @NotNull(message = "El número de habitaciones es obligatorio")
    @Min(value = 0, message = "El número de habitaciones no puede ser negativo")
    @Max(value = 20, message = "El número de habitaciones no puede ser mayor a 20")
    private Integer numHabitaciones;

    @NotNull(message = "El número de baños es obligatorio")
    @Min(value = 0, message = "El número de baños no puede ser negativo")
    @Max(value = 10, message = "El número de baños no puede ser mayor a 10")
    private Integer numBanos;

    private Boolean disponible = true;

    @Min(value = 1, message = "Los metros cuadrados deben ser mayor a 0")
    @Max(value = 10000, message = "Los metros cuadrados no pueden ser mayores a 10,000")
    private Integer metrosCuadrados;

    private TipoPropiedad tipoPropiedad;

    private Boolean mascotasPermitidas = false;

    private Boolean fumadoresPermitidos = false;

    private Boolean garajeIncluido = false;

    private Boolean ascensor = false;

    private Boolean balconTerraza = false;

    @NotNull(message = "El ID del propietario es obligatorio")
    private Long propietarioId; // FK

    private List<String> imagenUrls; // si subes URLs

    // Constructor por defecto
    public PropiedadCreateDTO() {}

    // Getters y Setters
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

    public Long getPropietarioId() {
        return propietarioId;
    }

    public void setPropietarioId(Long propietarioId) {
        this.propietarioId = propietarioId;
    }

    public List<String> getImagenUrls() {
        return imagenUrls;
    }

    public void setImagenUrls(List<String> imagenUrls) {
        this.imagenUrls = imagenUrls;
    }

    @Override
    public String toString() {
        return "PropiedadCreateDTO{" +
                "titulo='" + titulo + '\'' +
                ", ciudad='" + ciudad + '\'' +
                ", precioMensual=" + precioMensual +
                ", propietarioId=" + propietarioId +
                '}';
    }
}
