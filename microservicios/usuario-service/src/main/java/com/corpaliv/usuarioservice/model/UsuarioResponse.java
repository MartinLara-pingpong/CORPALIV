
package com.corpaliv.usuarioservice.model;

public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String correo;
    private String direccion;

    public UsuarioResponse() {
    }

    public UsuarioResponse(
            Long id,
            String nombre,
            String correo,
            String direccion) {

        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.direccion = direccion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }
}
