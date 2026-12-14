package com.corpaliv.colaboracionservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.UUID;

@Entity
@Table(name = "solicitudes_colaboracion")
public class SolicitudColaboracion extends EntidadAuditable {

    @Id
    @Column(length = 36)
    private String id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El correo electrónico no tiene un formato válido.")
    @Column(nullable = false, length = 150)
    private String correo;

    @NotNull(message = "La edad es obligatoria.")
    @Min(value = 18, message = "La edad mínima es 18 años.")
    @Max(value = 120, message = "La edad máxima es 120 años.")
    @Column(nullable = false)
    private Integer edad;

    @NotBlank(message = "La fecha de disponibilidad es obligatoria.")
    @Column(nullable = false, length = 20)
    private String fechaDisponibilidad;

    @NotBlank(message = "El motivo de colaboración es obligatorio.")
    @Size(min = 10, max = 1000, message = "El motivo debe tener entre 10 y 1000 caracteres.")
    @Column(nullable = false, length = 1000)
    private String motivo;

    @NotNull(message = "Debes indicar si aceptas contacto.")
    @Column(nullable = false)
    private Boolean aceptaContacto;

    @Column(length = 20)
    private String telefono;

    @NotNull(message = "Debes indicar tu disponibilidad regular.")
    @Column(nullable = false)
    private Boolean disponibilidadRegular;

    @NotNull(message = "Debes indicar si deseas recibir novedades.")
    @Column(nullable = false)
    private Boolean recibirNovedades;

    @Column(length = 255)
    private String rutaFotografia;

    @Column(nullable = false, length = 150)
    private String propietarioCorreo;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_colaboracion", length = 30)
    private TipoColaboracion tipoColaboracion;

    @Column(name = "comentario_gestion", length = 500)
    private String comentarioGestion;

    @Column(name = "empresa_asignada_id")
    private Long empresaAsignadaId;

    @Column(name = "gestion_empresa", length = 500)
    private String gestionEmpresa;

    public SolicitudColaboracion() {
    }

    @Override
    protected void inicializarCamposPorDefecto() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.estado == null) {
            this.estado = EstadoSolicitud.PENDIENTE;
        }
        if (this.tipoColaboracion == null) {
            this.tipoColaboracion = TipoColaboracion.VOLUNTARIADO;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public String getFechaDisponibilidad() {
        return fechaDisponibilidad;
    }

    public void setFechaDisponibilidad(String fechaDisponibilidad) {
        this.fechaDisponibilidad = fechaDisponibilidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Boolean getAceptaContacto() {
        return aceptaContacto;
    }

    public void setAceptaContacto(Boolean aceptaContacto) {
        this.aceptaContacto = aceptaContacto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Boolean getDisponibilidadRegular() {
        return disponibilidadRegular;
    }

    public void setDisponibilidadRegular(Boolean disponibilidadRegular) {
        this.disponibilidadRegular = disponibilidadRegular;
    }

    public Boolean getRecibirNovedades() {
        return recibirNovedades;
    }

    public void setRecibirNovedades(Boolean recibirNovedades) {
        this.recibirNovedades = recibirNovedades;
    }

    public String getRutaFotografia() {
        return rutaFotografia;
    }

    public void setRutaFotografia(String rutaFotografia) {
        this.rutaFotografia = rutaFotografia;
    }

    public String getPropietarioCorreo() {
        return propietarioCorreo;
    }

    public void setPropietarioCorreo(String propietarioCorreo) {
        this.propietarioCorreo = propietarioCorreo;
    }

    public EstadoSolicitud getEstado() {
        return estado != null ? estado : EstadoSolicitud.PENDIENTE;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado != null ? estado : EstadoSolicitud.PENDIENTE;
    }

    public TipoColaboracion getTipoColaboracion() {
        return tipoColaboracion;
    }

    public void setTipoColaboracion(TipoColaboracion tipoColaboracion) {
        this.tipoColaboracion = tipoColaboracion;
    }

    public String getComentarioGestion() {
        return comentarioGestion;
    }

    public void setComentarioGestion(String comentarioGestion) {
        this.comentarioGestion = comentarioGestion;
    }

    public Long getEmpresaAsignadaId() { return empresaAsignadaId; }
    public void setEmpresaAsignadaId(Long empresaAsignadaId) { this.empresaAsignadaId = empresaAsignadaId; }
    public String getGestionEmpresa() { return gestionEmpresa; }
    public void setGestionEmpresa(String gestionEmpresa) { this.gestionEmpresa = gestionEmpresa; }
}
