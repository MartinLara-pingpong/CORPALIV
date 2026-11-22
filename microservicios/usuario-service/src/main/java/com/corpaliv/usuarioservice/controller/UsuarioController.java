
package com.corpaliv.usuarioservice.controller;

import com.corpaliv.usuarioservice.model.Usuario;
import com.corpaliv.usuarioservice.model.LoginRequest;
import com.corpaliv.usuarioservice.model.UsuarioResponse;
import com.corpaliv.usuarioservice.service.UsuarioService;
import com.corpaliv.usuarioservice.model.RegistroRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getDireccion()
        );
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                convertirRespuesta(usuarioService.buscarUsuario(id))
        );
    }


    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @RequestBody RegistroRequest solicitud) {

        Usuario usuario = new Usuario();

        usuario.setNombre(solicitud.getNombre());
        usuario.setCorreo(solicitud.getCorreo());
        usuario.setClaveHash(solicitud.getClave());
        usuario.setDireccion(solicitud.getDireccion());

        Usuario registrado = usuarioService.registrarUsuario(usuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(registrado));
    }


    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> iniciarSesion(
            @RequestBody LoginRequest solicitud) {

        Usuario usuario = usuarioService.iniciarSesion(
                solicitud.getCorreo(),
                solicitud.getClave()
        );

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @RequestBody Usuario usuario) {

        Usuario actualizado =
                usuarioService.actualizarUsuario(id, usuario);

        return ResponseEntity.ok(convertirRespuesta(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id) {

        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
