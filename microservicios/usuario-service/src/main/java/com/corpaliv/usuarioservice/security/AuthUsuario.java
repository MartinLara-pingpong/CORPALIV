package com.corpaliv.usuarioservice.security;

import com.corpaliv.usuarioservice.model.RolUsuario;

public record AuthUsuario(Long id, String correo, RolUsuario rol, Long empresaId) {

    public AuthUsuario(Long id, String correo, RolUsuario rol) {
        this(id, correo, rol, null);
    }

    public boolean esAdmin() {
        return rol == RolUsuario.ADMIN;
    }

    public boolean esCoordinadorOAdmin() {
        return rol == RolUsuario.COORDINADOR || rol == RolUsuario.ADMIN;
    }
}

