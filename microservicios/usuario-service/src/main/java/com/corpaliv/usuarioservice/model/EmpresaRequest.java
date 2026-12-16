package com.corpaliv.usuarioservice.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmpresaRequest {
    @NotBlank(message = "El nombre de la empresa es obligatorio.")
    @Size(min = 2, max = 150)
    private String nombre;

    @Email(message = "El correo de contacto no tiene un formato válido.")
    @Size(max = 150)
    private String correoContacto;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreoContacto() { return correoContacto; }
    public void setCorreoContacto(String correoContacto) { this.correoContacto = correoContacto; }
}
