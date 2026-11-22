
package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.model.Usuario;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));
    }

    public Usuario registrarUsuario(Usuario usuario) {

        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        usuario.setClaveHash(
                passwordEncoder.encode(usuario.getClaveHash())
        );

        return usuarioRepository.save(usuario);
    }

    public Usuario iniciarSesion(String correo, String clave) {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(clave, usuario.getClaveHash())) {
            throw new IllegalArgumentException(
                    "Correo o contraseña incorrectos");
        }

        return usuario;
    }

    public Usuario actualizarUsuario(Long id, Usuario datos) {

        Usuario usuario = buscarUsuario(id);

        if (!usuario.getCorreo().equals(datos.getCorreo())
                && usuarioRepository.existsByCorreo(datos.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        usuario.setNombre(datos.getNombre());
        usuario.setCorreo(datos.getCorreo());
        usuario.setDireccion(datos.getDireccion());

        if (datos.getClaveHash() != null
                && !datos.getClaveHash().isBlank()) {

            usuario.setClaveHash(
                    passwordEncoder.encode(datos.getClaveHash())
            );
        }

        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuarioRepository.delete(usuario);
    }
}
