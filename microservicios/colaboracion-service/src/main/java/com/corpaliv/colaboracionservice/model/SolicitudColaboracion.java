
package com.corpaliv.colaboracionservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitudes_colaboracion")
public class SolicitudColaboracion {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String correo;

    @Column(nullable = false)
    private Integer edad;

    @Column(nullable = false, length = 20)
    private String fechaDisponibilidad;

    @Column(nullable = false, length = 1000)
    private String motivo;

    @Column(nullable = false)
    private Boolean aceptaContacto;

    @Column(length = 20)
    private String telefono;

    @Column(nullable = false)
    private Boolean disponibilidadRegular;

    @Column(nullable = false)
    private Boolean recibirNovedades;

    @Column(length = 255)
    private String rutaFotografia;

    @Column(nullable = false, length = 150)
    private String propietarioCorreo;

    public SolicitudColaboracion() {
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
}
