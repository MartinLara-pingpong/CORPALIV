package com.corpaliv.usuarioservice.model;

public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String correo;
    private String direccion;
    private String rol;
    private Boolean activo;
    private String token;
    private Long empresaId;
    private String empresaNombre;

    public UsuarioResponse() {
    }

    public UsuarioResponse(
            Long id,
            String nombre,
            String correo,
            String direccion,
            String rol,
            Boolean activo,
            String token) {
        this(id, nombre, correo, direccion, rol, activo, token, null, null);
    }

    public UsuarioResponse(
            Long id,
            String nombre,
            String correo,
            String direccion,
            String rol,
            Boolean activo,
            String token,
            Long empresaId,
            String empresaNombre) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.direccion = direccion;
        this.rol = rol;
        this.activo = activo;
        this.token = token;
        this.empresaId = empresaId;
        this.empresaNombre = empresaNombre;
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

    public String getRol() {
        return rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public String getToken() {
        return token;
    }

    public Long getEmpresaId() { return empresaId; }

    public String getEmpresaNombre() { return empresaNombre; }
}
