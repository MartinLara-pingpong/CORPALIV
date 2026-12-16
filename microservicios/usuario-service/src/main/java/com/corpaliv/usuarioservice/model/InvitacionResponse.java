package com.corpaliv.usuarioservice.model;

import java.time.LocalDateTime;

public record InvitacionResponse(
        String codigo,
        String correo,
        String nombre,
        String rol,
        Long empresaId,
        String empresaNombre,
        LocalDateTime venceEn) {
}
