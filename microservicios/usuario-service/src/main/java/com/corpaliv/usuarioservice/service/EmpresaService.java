package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.exception.AccesoDenegadoException;
import com.corpaliv.usuarioservice.exception.ConflictoException;
import com.corpaliv.usuarioservice.exception.RecursoNoEncontradoException;
import com.corpaliv.usuarioservice.model.Empresa;
import com.corpaliv.usuarioservice.model.EmpresaRequest;
import com.corpaliv.usuarioservice.repository.EmpresaRepository;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpresaService {
    private final EmpresaRepository empresaRepository;

    public EmpresaService(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    public List<Empresa> listar(AuthUsuario actor) {
        if (!actor.esAdmin() && !actor.esCoordinadorOAdmin()) {
            throw new AccesoDenegadoException("Solo el equipo CORPALIV puede consultar empresas.");
        }
        return empresaRepository.findAll();
    }

    public Empresa crear(EmpresaRequest solicitud, AuthUsuario actor) {
        if (!actor.esAdmin()) {
            throw new AccesoDenegadoException("Solo un administrador puede crear empresas.");
        }
        String nombre = solicitud.getNombre().trim();
        if (empresaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe una empresa con ese nombre.");
        }
        Empresa empresa = new Empresa();
        empresa.setNombre(nombre);
        empresa.setCorreoContacto(solicitud.getCorreoContacto() == null
                ? null : solicitud.getCorreoContacto().trim().toLowerCase());
        return empresaRepository.save(empresa);
    }

    public Empresa buscar(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada."));
    }
}
