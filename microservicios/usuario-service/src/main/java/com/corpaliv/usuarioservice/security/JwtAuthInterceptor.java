package com.corpaliv.usuarioservice.security;

import com.corpaliv.usuarioservice.exception.CredencialesInvalidasException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_AUTH_USUARIO = "authUsuario";

    private final JwtService jwtService;

    public JwtAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new CredencialesInvalidasException("Debes iniciar sesión para acceder a este recurso.");
        }

        String token = header.substring(7).trim();
        AuthUsuario authUsuario = jwtService.validarToken(token);
        request.setAttribute(ATTR_AUTH_USUARIO, authUsuario);
        return true;
    }
}

