package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.exception.AccesoDenegadoException;
import com.corpaliv.usuarioservice.exception.ConflictoException;
import com.corpaliv.usuarioservice.exception.CredencialesInvalidasException;
import com.corpaliv.usuarioservice.exception.DatosInvalidosException;
import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.repository.EmpresaRepository;
import com.corpaliv.usuarioservice.repository.InvitacionCuentaRepository;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class ProvisioningService {
    public static final int HORAS_VIGENCIA_INVITACION = 48;
    private static final String ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO_CODIGO = 8;

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final InvitacionCuentaRepository invitacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public ProvisioningService(
            UsuarioRepository usuarioRepository,
            EmpresaRepository empresaRepository,
            InvitacionCuentaRepository invitacionRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.invitacionRepository = invitacionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public InvitacionResponse invitar(InvitarCuentaRequest solicitud, AuthUsuario actor) {
        if (!actor.esAdmin()) {
            throw new AccesoDenegadoException("Solo un administrador puede invitar cuentas internas.");
        }

        RolUsuario rol;
        try {
            rol = RolUsuario.desdeTexto(solicitud.getRol());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException("El rol indicado no existe.");
        }
        if (rol == RolUsuario.DONANTE) {
            throw new DatosInvalidosException("Las cuentas Donante se crean desde el registro público.");
        }

        Empresa empresa = null;
        if (rol == RolUsuario.ENCARGADO_EMPRESA) {
            empresa = empresaRepository.findByNombreIgnoreCase("CORPALIV")
                    .orElseGet(this::crearEmpresaCorpaliv);
        } else if (solicitud.getEmpresaId() != null) {
            throw new DatosInvalidosException("Solo el encargado de empresa puede tener una empresa asociada.");
        }

        String correo = solicitud.getCorreo().trim().toLowerCase();
        usuarioRepository.findByCorreoIgnoreCase(correo).ifPresent(existente -> {
            if (existente.getRol() != RolUsuario.DONANTE) {
                throw new ConflictoException("Ya existe una cuenta interna con ese correo.");
            }
        });

        invitacionRepository.findByCorreoIgnoreCaseAndUsadaFalse(correo)
                .forEach(anterior -> anterior.setUsada(true));

        StringBuilder codigoGenerado = new StringBuilder(LARGO_CODIGO);
        for (int i = 0; i < LARGO_CODIGO; i++) {
            codigoGenerado.append(ALFABETO_CODIGO.charAt(secureRandom.nextInt(ALFABETO_CODIGO.length())));
        }
        String codigo = codigoGenerado.toString();
        LocalDateTime vence = LocalDateTime.now().plusHours(HORAS_VIGENCIA_INVITACION);

        InvitacionCuenta invitacion = new InvitacionCuenta();
        invitacion.setTokenHash(hash(codigo));
        invitacion.setCorreo(correo);
        String nombre = solicitud.getNombre() == null ? "" : solicitud.getNombre().trim();
        invitacion.setNombre(nombre);
        invitacion.setRol(rol);
        invitacion.setEmpresa(empresa);
        invitacion.setVenceEn(vence);
        invitacion.setUsada(false);
        invitacionRepository.save(invitacion);

        return new InvitacionResponse(
                codigo,
                correo,
                nombre,
                rol.name(),
                empresa == null ? null : empresa.getId(),
                empresa == null ? null : empresa.getNombre(),
                vence
        );
    }

    @Transactional
    public Usuario aceptar(AceptarInvitacionRequest solicitud) {
        String codigoOriginal = solicitud.getCodigo() == null ? "" : solicitud.getCodigo().trim();
        String codigo = normalizarCodigo(codigoOriginal);
        LocalDateTime ahora = LocalDateTime.now();
        var invitacionEncontrada = invitacionRepository
                .findByTokenHashAndUsadaFalseAndVenceEnAfter(hash(codigo), ahora);
        // Las invitaciones largas emitidas antes de esta versión eran sensibles a mayúsculas.
        if (invitacionEncontrada.isEmpty() && !codigoOriginal.equals(codigo)) {
            invitacionEncontrada = invitacionRepository
                    .findByTokenHashAndUsadaFalseAndVenceEnAfter(hash(codigoOriginal), ahora);
        }
        InvitacionCuenta invitacion = invitacionEncontrada
                .orElseThrow(() -> new CredencialesInvalidasException(
                        "La invitación no existe, ya fue usada o expiró."));

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(invitacion.getCorreo())
                .orElseGet(Usuario::new);
        if (usuario.getId() != null && usuario.getRol() != RolUsuario.DONANTE) {
            throw new ConflictoException("El correo ya pertenece a una cuenta interna.");
        }

        if (usuario.getId() == null) {
            usuario.setNombre(solicitud.getNombre().trim());
            usuario.setCorreo(invitacion.getCorreo());
        }
        usuario.setDireccion(solicitud.getDireccion().trim());
        usuario.setClaveHash(passwordEncoder.encode(solicitud.getClave()));
        usuario.setRol(invitacion.getRol());
        usuario.setEmpresa(invitacion.getEmpresa());
        usuario.setActivo(true);

        Usuario guardado = usuarioRepository.save(usuario);
        invitacion.setUsada(true);
        invitacionRepository.save(invitacion);
        return guardado;
    }

    private Empresa crearEmpresaCorpaliv() {
        Empresa empresa = new Empresa();
        empresa.setNombre("CORPALIV");
        empresa.setActiva(true);
        return empresaRepository.save(empresa);
    }

    private String hash(String texto) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo validar el código de invitación.", e);
        }
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.replaceAll("[\\s-]", "").toUpperCase(java.util.Locale.ROOT);
    }
}
