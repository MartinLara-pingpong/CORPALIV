package com.corpaliv.usuarioservice.controller;

import com.corpaliv.usuarioservice.model.EmpresaRequest;
import com.corpaliv.usuarioservice.model.EmpresaResponse;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import com.corpaliv.usuarioservice.security.JwtAuthInterceptor;
import com.corpaliv.usuarioservice.service.EmpresaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empresas")
@CrossOrigin(origins = "*")
public class EmpresaController {
    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public List<EmpresaResponse> listar(HttpServletRequest request) {
        AuthUsuario actor = (AuthUsuario) request.getAttribute(JwtAuthInterceptor.ATTR_AUTH_USUARIO);
        return empresaService.listar(actor).stream().map(EmpresaResponse::desde).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaResponse crear(@Valid @RequestBody EmpresaRequest solicitud, HttpServletRequest request) {
        AuthUsuario actor = (AuthUsuario) request.getAttribute(JwtAuthInterceptor.ATTR_AUTH_USUARIO);
        return EmpresaResponse.desde(empresaService.crear(solicitud, actor));
    }
}
