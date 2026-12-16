package com.corpaliv.usuarioservice.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ConfirmarRecuperacionRequest {

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El correo electrónico no tiene un formato válido.")
    private String correo;

    @NotBlank(message = "El código de recuperación es obligatorio.")
    @Size(min = 6, max = 12, message = "El código debe tener al menos 6 caracteres.")
    private String codigo;

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    @Size(min = 6, max = 100, message = "La nueva contraseña debe tener al menos 6 caracteres.")
    private String nuevaClave;

    public ConfirmarRecuperacionRequest() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNuevaClave() {
        return nuevaClave;
    }

    public void setNuevaClave(String nuevaClave) {
        this.nuevaClave = nuevaClave;
    }
}

