package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.exception.*;
import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.repository.TokenRecuperacionRepository;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    public static final int MINUTOS_EXPIRACION_RECUPERACION = 15;
    private static final int MAX_INTENTOS_RECUPERACION = 5;

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRecuperacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificadorRecuperacion notificadorRecuperacion;
    private final SecureRandom secureRandom = new SecureRandom();

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            TokenRecuperacionRepository tokenRecuperacionRepository,
            PasswordEncoder passwordEncoder,
            NotificadorRecuperacion notificadorRecuperacion) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRecuperacionRepository = tokenRecuperacionRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificadorRecuperacion = notificadorRecuperacion;
    }

    public List<Usuario> listarUsuarios(AuthUsuario actor) {
        if (!actor.esAdmin()) {
            throw new AccesoDenegadoException("Solo un administrador puede listar todos los usuarios.");
        }
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    public Usuario buscarUsuarioAutorizado(Long id, AuthUsuario actor) {
        if (!actor.esAdmin() && !actor.id().equals(id)) {
            throw new AccesoDenegadoException("No tienes permiso para consultar este perfil.");
        }
        return buscarUsuario(id);
    }

    public Usuario registrarUsuario(RegistroRequest solicitud) {
        String correoNormalizado = normalizarCorreo(solicitud.getCorreo());

        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new ConflictoException("El correo electrónico ya está registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(solicitud.getNombre().trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setClaveHash(passwordEncoder.encode(solicitud.getClave()));
        usuario.setDireccion(solicitud.getDireccion().trim());
        // El rol público nunca se toma del cuerpo de la petición.
        usuario.setRol(RolUsuario.DONANTE);
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    public Usuario iniciarSesion(String correo, String clave) {
        String correoNormalizado = normalizarCorreo(correo);

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AccesoDenegadoException("Esta cuenta se encuentra desactivada. Contacta al administrador.");
        }

        if (!passwordEncoder.matches(clave, usuario.getClaveHash())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos.");
        }

        return usuario;
    }

    public Usuario actualizarPerfil(Long id, ActualizarPerfilRequest datos, AuthUsuario actor) {
        if (!actor.esAdmin() && !actor.id().equals(id)) {
            throw new AccesoDenegadoException("No tienes permiso para modificar el perfil de otro usuario.");
        }

        Usuario usuario = buscarUsuario(id);
        String nuevoCorreo = normalizarCorreo(datos.getCorreo());

        if (!usuario.getCorreo().equalsIgnoreCase(nuevoCorreo)
                && usuarioRepository.existsByCorreoIgnoreCase(nuevoCorreo)) {
            throw new ConflictoException("El correo electrónico ya está registrado por otro usuario.");
        }

        if (datos.getNuevaClave() != null && !datos.getNuevaClave().isBlank()) {
            if (!actor.esAdmin()) {
                if (datos.getClaveActual() == null || datos.getClaveActual().isBlank()
                        || !passwordEncoder.matches(datos.getClaveActual(), usuario.getClaveHash())) {
                    throw new CredencialesInvalidasException("La contraseña actual es incorrecta.");
                }
            }
            usuario.setClaveHash(passwordEncoder.encode(datos.getNuevaClave()));
        }

        usuario.setNombre(datos.getNombre().trim());
        usuario.setCorreo(nuevoCorreo);
        usuario.setDireccion(datos.getDireccion().trim());

        return usuarioRepository.save(usuario);
    }

    public Usuario cambiarRolYEstado(Long id, CambiarRolRequest datos, AuthUsuario actor) {
        if (!actor.esAdmin()) {
            throw new AccesoDenegadoException("Solo un administrador puede modificar roles o estado de cuentas.");
        }

        Usuario usuario = buscarUsuario(id);
        RolUsuario nuevoRol;
        try {
            nuevoRol = RolUsuario.desdeTexto(datos.getRol());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException("El rol especificado no es válido.");
        }

        if (nuevoRol != RolUsuario.DONANTE && usuario.getRol() == RolUsuario.DONANTE) {
            throw new DatosInvalidosException(
                    "Las cuentas internas se crean mediante invitación para validar empresa y activar contraseña.");
        }
        if (nuevoRol == RolUsuario.ENCARGADO_EMPRESA && usuario.getEmpresa() == null) {
            throw new DatosInvalidosException(
                    "Asigna la empresa mediante una invitación; no se puede crear un encargado sin empresa.");
        }

        if (actor.id().equals(id) && Boolean.FALSE.equals(datos.getActivo())) {
            throw new DatosInvalidosException("No puedes desactivar tu propia cuenta de administrador.");
        }

        usuario.setRol(nuevoRol);
        if (nuevoRol != RolUsuario.ENCARGADO_EMPRESA) {
            usuario.setEmpresa(null);
        }
        if (datos.getActivo() != null) {
            usuario.setActivo(datos.getActivo());
        }

        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Long id, AuthUsuario actor) {
        if (!actor.esAdmin()) {
            throw new AccesoDenegadoException("Solo un administrador puede eliminar usuarios.");
        }
        if (actor.id().equals(id)) {
            throw new DatosInvalidosException("No puedes eliminar tu propia cuenta activa.");
        }
        Usuario usuario = buscarUsuario(id);
        usuarioRepository.delete(usuario);
    }

    @Transactional
    public void solicitarRecuperacion(String correo, String nombreVerificacion) {
        String correoNormalizado = normalizarCorreo(correo);
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new CredencialesInvalidasException(
                        "Los datos ingresados no coinciden con una cuenta registrada."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AccesoDenegadoException("La cuenta se encuentra desactivada.");
        }

        if (!usuario.getNombre().trim().equalsIgnoreCase(nombreVerificacion.trim())) {
            throw new CredencialesInvalidasException(
                    "Los datos de verificación no coinciden con el titular de la cuenta.");
        }

        List<TokenRecuperacion> anteriores =
                tokenRecuperacionRepository.findByCorreoIgnoreCaseAndUsadoFalse(correoNormalizado);
        for (TokenRecuperacion anterior : anteriores) {
            anterior.setUsado(true);
        }
        if (!anteriores.isEmpty()) {
            tokenRecuperacionRepository.saveAll(anteriores);
        }

        String codigo = String.format("%06d", 100_000 + secureRandom.nextInt(900_000));
        LocalDateTime expiraEn = LocalDateTime.now().plusMinutes(MINUTOS_EXPIRACION_RECUPERACION);

        TokenRecuperacion token = new TokenRecuperacion();
        token.setUsuarioId(usuario.getId());
        token.setCorreo(correoNormalizado);
        token.setCodigoHash(passwordEncoder.encode(codigo));
        token.setExpiraEn(expiraEn);
        token.setUsado(false);
        token.setIntentosFallidos(0);
        tokenRecuperacionRepository.save(token);

        notificadorRecuperacion.enviarCodigoRecuperacion(
                correoNormalizado,
                usuario.getNombre(),
                codigo,
                expiraEn
        );
    }

    @Transactional(noRollbackFor = CorpalivException.class)
    public void confirmarRecuperacion(String correo, String codigo, String nuevaClave) {
        String correoNormalizado = normalizarCorreo(correo);
        TokenRecuperacion token = tokenRecuperacionRepository
                .findTopByCorreoIgnoreCaseAndUsadoFalseOrderByCreadoEnDesc(correoNormalizado)
                .orElseThrow(() -> new DatosInvalidosException(
                        "No hay una solicitud de recuperación vigente para este correo."));

        if (LocalDateTime.now().isAfter(token.getExpiraEn())) {
            token.setUsado(true);
            tokenRecuperacionRepository.save(token);
            throw new DatosInvalidosException("El código de recuperación ha expirado. Solicita uno nuevo.");
        }

        if (token.getIntentosFallidos() >= MAX_INTENTOS_RECUPERACION) {
            token.setUsado(true);
            tokenRecuperacionRepository.save(token);
            throw new AccesoDenegadoException(
                    "Se superó el máximo de intentos permitidos. Solicita un nuevo código.");
        }

        if (!passwordEncoder.matches(codigo.trim(), token.getCodigoHash())) {
            token.setIntentosFallidos(token.getIntentosFallidos() + 1);
            if (token.getIntentosFallidos() >= MAX_INTENTOS_RECUPERACION) {
                token.setUsado(true);
            }
            tokenRecuperacionRepository.save(token);
            throw new CredencialesInvalidasException("El código de recuperación es incorrecto.");
        }

        Usuario usuario = buscarUsuario(token.getUsuarioId());
        usuario.setClaveHash(passwordEncoder.encode(nuevaClave));
        usuarioRepository.save(usuario);

        token.setUsado(true);
        tokenRecuperacionRepository.save(token);
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
