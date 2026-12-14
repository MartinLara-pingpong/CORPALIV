package com.corpaliv.usuarioservice.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class SolicitudRecuperacionRequest {

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El correo electrónico no tiene un formato válido.")
    private String correo;

    @NotBlank(message = "Debes confirmar tu nombre registrado para verificar identidad.")
    private String nombreVerificacion;

    public SolicitudRecuperacionRequest() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombreVerificacion() {
        return nombreVerificacion;
    }

    public void setNombreVerificacion(String nombreVerificacion) {
        this.nombreVerificacion = nombreVerificacion;
    }
}

