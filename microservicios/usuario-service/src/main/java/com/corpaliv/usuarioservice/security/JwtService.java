package com.corpaliv.usuarioservice.security;

import com.corpaliv.usuarioservice.exception.CredencialesInvalidasException;
import com.corpaliv.usuarioservice.model.RolUsuario;
import com.corpaliv.usuarioservice.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final byte[] secretBytes;
    private final long expiracionMs;

    public JwtService(
            ObjectMapper objectMapper,
            @Value("${app.jwt.secret:}") String secret,
            @Value("${app.jwt.expiracion-ms:86400000}") long expiracionMs) {
        this.objectMapper = objectMapper;
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "La variable de entorno JWT_SECRET (app.jwt.secret) es obligatoria para iniciar usuario-service.");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expiracionMs = expiracionMs;
    }

    public String generarToken(Usuario usuario) {
        try {
            long ahora = System.currentTimeMillis();
            long expira = ahora + expiracionMs;

            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", String.valueOf(usuario.getId()));
            payload.put("correo", usuario.getCorreo());
            payload.put("rol", usuario.getRol().name());
            payload.put("empresaId", usuario.getEmpresa() == null ? null : usuario.getEmpresa().getId());
            payload.put("iat", ahora / 1000);
            payload.put("exp", expira / 1000);

            String headerB64 = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadB64 = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String contenido = headerB64 + "." + payloadB64;
            String firma = firmar(contenido);

            return contenido + "." + firma;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el token JWT.", e);
        }
    }

    public AuthUsuario validarToken(String token) {
        if (token == null || token.isBlank()) {
            throw new CredencialesInvalidasException("Token de autenticación requerido.");
        }

        String[] partes = token.split("\\.");
        if (partes.length != 3) {
            throw new CredencialesInvalidasException("Formato de token inválido.");
        }

        String contenido = partes[0] + "." + partes[1];
        String firmaEsperada = firmar(contenido);

        if (!MessageDigest.isEqual(
                firmaEsperada.getBytes(StandardCharsets.UTF_8),
                partes[2].getBytes(StandardCharsets.UTF_8))) {
            throw new CredencialesInvalidasException("Token de autenticación inválido.");
        }

        try {
            byte[] payloadBytes = BASE64_URL_DECODER.decode(partes[1]);
            Map<String, Object> claims = objectMapper.readValue(payloadBytes, new TypeReference<>() {});

            long expSegundos = Long.parseLong(String.valueOf(claims.get("exp")));
            if (System.currentTimeMillis() / 1000 > expSegundos) {
                throw new CredencialesInvalidasException("La sesión ha expirado. Vuelve a iniciar sesión.");
            }

            Long id = Long.parseLong(String.valueOf(claims.get("sub")));
            String correo = String.valueOf(claims.get("correo"));
            RolUsuario rol = RolUsuario.desdeTexto(String.valueOf(claims.get("rol")));
            Object empresaClaim = claims.get("empresaId");
            Long empresaId = empresaClaim == null ? null : Long.valueOf(String.valueOf(empresaClaim));

            return new AuthUsuario(id, correo, rol, empresaId);
        } catch (CredencialesInvalidasException e) {
            throw e;
        } catch (Exception e) {
            throw new CredencialesInvalidasException("Token de autenticación corrupto.");
        }
    }

    private String firmar(String contenido) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
            byte[] rawFirma = mac.doFinal(contenido.getBytes(StandardCharsets.UTF_8));
            return BASE64_URL_ENCODER.encodeToString(rawFirma);
        } catch (Exception e) {
            throw new IllegalStateException("Error al firmar JWT con HmacSHA256.", e);
        }
    }
}

