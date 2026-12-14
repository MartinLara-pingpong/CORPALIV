package com.corpaliv.usuarioservice.controller;

import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import com.corpaliv.usuarioservice.security.JwtAuthInterceptor;
import com.corpaliv.usuarioservice.security.JwtService;
import com.corpaliv.usuarioservice.service.ProvisioningService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/invitaciones")
@CrossOrigin(origins = "*")
public class InvitacionController {
    private final ProvisioningService provisioningService;
    private final JwtService jwtService;

    public InvitacionController(ProvisioningService provisioningService, JwtService jwtService) {
        this.provisioningService = provisioningService;
        this.jwtService = jwtService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvitacionResponse invitar(
            @Valid @RequestBody InvitarCuentaRequest solicitud,
            HttpServletRequest request) {
        AuthUsuario actor = (AuthUsuario) request.getAttribute(JwtAuthInterceptor.ATTR_AUTH_USUARIO);
        return provisioningService.invitar(solicitud, actor);
    }

    @PostMapping("/aceptar")
    public UsuarioResponse aceptar(@Valid @RequestBody AceptarInvitacionRequest solicitud) {
        Usuario usuario = provisioningService.aceptar(solicitud);
        return new UsuarioResponse(
                usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getDireccion(),
                usuario.getRol().name(), usuario.getActivo(), jwtService.generarToken(usuario),
                usuario.getEmpresa() == null ? null : usuario.getEmpresa().getId(),
                usuario.getEmpresa() == null ? null : usuario.getEmpresa().getNombre()
        );
    }
}
