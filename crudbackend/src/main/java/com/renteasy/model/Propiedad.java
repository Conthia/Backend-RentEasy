package com.renteasy.model;

import com.renteasy.util.AuditoriaUtil;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "propiedades")
public class Propiedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 5, max = 200, message = "El título debe tener entre 5 y 200 caracteres")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 2000, message = "La descripción debe tener entre 10 y 2000 caracteres")
    @Column(columnDefinition = "TEXT")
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

    @Column(name = "disponible")
    private Boolean disponible = true;

    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // 🧑‍💻 Campos de auditoría
    @Column(name = "creado_por", updatable = false, length = 100)
    private String creadoPor;

    @Column(name = "modificado_por", length = 100)
    private String modificadoPor;

    // Campos adicionales para mejorar la funcionalidad
    @Column(name = "metros_cuadrados")
    private Integer metrosCuadrados;

    @Column(name = "tipo_propiedad")
    @Enumerated(EnumType.STRING)
    private TipoPropiedad tipoPropiedad;

    @Column(name = "mascotas_permitidas")
    private Boolean mascotasPermitidas = false;

    @Column(name = "fumadores_permitidos")
    private Boolean fumadoresPermitidos = false;

    @Column(name = "garaje_incluido")
    private Boolean garajeIncluido = false;

    @Column(name = "ascensor")
    private Boolean ascensor = false;

    @Column(name = "balcon_terraza")
    private Boolean balconTerraza = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario propietario;

    @OneToMany(mappedBy = "propiedad", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Imagen> imagenes;

    @OneToMany(mappedBy = "propiedad", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reserva> reservas;

    @OneToMany(mappedBy = "propiedad", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Resena> resenas;

    // Constructor por defecto
    public Propiedad() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        this.fechaPublicacion = LocalDate.now();
    }

    @PrePersist
    private void beforePersist() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        this.fechaPublicacion = LocalDate.now();
        this.creadoPor = AuditoriaUtil.obtenerUsuarioActual();
        this.modificadoPor = this.creadoPor;
    }

    @PreUpdate
    private void beforeUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
        this.modificadoPor = AuditoriaUtil.obtenerUsuarioActual();
    }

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

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public String getModificadoPor() {
        return modificadoPor;
    }

    public void setModificadoPor(String modificadoPor) {
        this.modificadoPor = modificadoPor;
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

    public Usuario getPropietario() {
        return propietario;
    }

    public void setPropietario(Usuario propietario) {
        this.propietario = propietario;
    }

    public List<Imagen> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<Imagen> imagenes) {
        this.imagenes = imagenes;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }

    public List<Resena> getResenas() {
        return resenas;
    }

    public void setResenas(List<Resena> resenas) {
        this.resenas = resenas;
    }

    @Override
    public String toString() {
        return "Propiedad{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", ciudad='" + ciudad + '\'' +
                ", precioMensual=" + precioMensual +
                ", disponible=" + disponible +
                '}';
    }
}
