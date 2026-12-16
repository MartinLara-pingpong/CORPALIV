package com.corpaliv.usuarioservice.controller;

import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import com.corpaliv.usuarioservice.security.JwtAuthInterceptor;
import com.corpaliv.usuarioservice.security.JwtService;
import com.corpaliv.usuarioservice.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public UsuarioController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario, String token) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getDireccion(),
                usuario.getRol().name(),
                usuario.getActivo(),
                token,
                usuario.getEmpresa() == null ? null : usuario.getEmpresa().getId(),
                usuario.getEmpresa() == null ? null : usuario.getEmpresa().getNombre()
        );
    }

    private AuthUsuario obtenerActor(HttpServletRequest request) {
        return (AuthUsuario) request.getAttribute(JwtAuthInterceptor.ATTR_AUTH_USUARIO);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios(HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios(actor)
                .stream()
                .map(u -> convertirRespuesta(u, null))
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/perfil")
    public ResponseEntity<UsuarioResponse> miPerfil(HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        Usuario usuario = usuarioService.buscarUsuario(actor.id());
        return ResponseEntity.ok(convertirRespuesta(usuario, null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarUsuario(
            @PathVariable Long id,
            HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        return ResponseEntity.ok(
                convertirRespuesta(usuarioService.buscarUsuarioAutorizado(id, actor), null));
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @Valid @RequestBody RegistroRequest solicitud) {
        Usuario registrado = usuarioService.registrarUsuario(solicitud);
        String token = jwtService.generarToken(registrado);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(registrado, token));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest solicitud) {
        Usuario usuario = usuarioService.iniciarSesion(
                solicitud.getCorreo(),
                solicitud.getClave()
        );
        String token = jwtService.generarToken(usuario);
        return ResponseEntity.ok(convertirRespuesta(usuario, token));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPerfilRequest solicitud,
            HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        Usuario actualizado = usuarioService.actualizarPerfil(id, solicitud, actor);
        String token = actor.id().equals(id) ? jwtService.generarToken(actualizado) : null;
        return ResponseEntity.ok(convertirRespuesta(actualizado, token));
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody CambiarRolRequest solicitud,
            HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        Usuario actualizado = usuarioService.cambiarRolYEstado(id, solicitud, actor);
        return ResponseEntity.ok(convertirRespuesta(actualizado, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id,
            HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        usuarioService.eliminarUsuario(id, actor);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperacion/solicitar")
    public ResponseEntity<MensajeResponse> solicitarRecuperacion(
            @Valid @RequestBody SolicitudRecuperacionRequest solicitud) {
        usuarioService.solicitarRecuperacion(
                solicitud.getCorreo(),
                solicitud.getNombreVerificacion()
        );
        return ResponseEntity.ok(new MensajeResponse(
                "Código temporal generado. Revisa el canal de notificación configurado (consola del servidor en entorno local).",
                UsuarioService.MINUTOS_EXPIRACION_RECUPERACION
        ));
    }

    @PostMapping("/recuperacion/confirmar")
    public ResponseEntity<MensajeResponse> confirmarRecuperacion(
            @Valid @RequestBody ConfirmarRecuperacionRequest solicitud) {
        usuarioService.confirmarRecuperacion(
                solicitud.getCorreo(),
                solicitud.getCodigo(),
                solicitud.getNuevaClave()
        );
        return ResponseEntity.ok(new MensajeResponse(
                "Contraseña actualizada correctamente. Ya puedes iniciar sesión.",
                null
        ));
    }
}
