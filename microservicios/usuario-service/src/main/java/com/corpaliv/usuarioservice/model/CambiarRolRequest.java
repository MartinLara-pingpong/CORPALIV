package com.corpaliv.usuarioservice.model;

import jakarta.validation.constraints.NotBlank;

public class CambiarRolRequest {

    @NotBlank(message = "El rol es obligatorio.")
    private String rol;

    private Boolean activo;

    public CambiarRolRequest() {
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}

