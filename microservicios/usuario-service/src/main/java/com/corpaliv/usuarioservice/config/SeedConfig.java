package com.corpaliv.usuarioservice.config;

import com.corpaliv.usuarioservice.model.RolUsuario;
import com.corpaliv.usuarioservice.model.Usuario;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SeedConfig implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:false}")
    private boolean seedEnabled;

    @Value("${app.seed.admin-email:}")
    private String adminEmail;

    @Value("${app.seed.admin-password:}")
    private String adminPassword;

    @Value("${app.seed.coordinador-email:}")
    private String coordinadorEmail;

    @Value("${app.seed.coordinador-password:}")
    private String coordinadorPassword;

    public SeedConfig(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        crearSiNoExiste(adminEmail, adminPassword, "Administrador CORPALIV", "Sede Central CORPALIV", RolUsuario.ADMIN);
        crearSiNoExiste(coordinadorEmail, coordinadorPassword, "Coordinación Alba Lab", "Alba Lab CORPALIV", RolUsuario.COORDINADOR);
    }

    private void crearSiNoExiste(String correo, String clave, String nombre, String direccion, RolUsuario rol) {
        if (correo == null || correo.isBlank() || clave == null || clave.isBlank()) {
            return;
        }
        String normalizado = correo.trim().toLowerCase();
        if (usuarioRepository.existsByCorreoIgnoreCase(normalizado)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(normalizado);
        usuario.setClaveHash(passwordEncoder.encode(clave));
        usuario.setDireccion(direccion);
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }
}

