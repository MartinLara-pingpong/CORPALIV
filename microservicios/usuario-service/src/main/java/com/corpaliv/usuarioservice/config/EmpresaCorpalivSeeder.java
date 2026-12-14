package com.corpaliv.usuarioservice.config;

import com.corpaliv.usuarioservice.model.Empresa;
import com.corpaliv.usuarioservice.repository.EmpresaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Crea la empresa interna una vez; los encargados invitados quedan vinculados a ella. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class EmpresaCorpalivSeeder implements ApplicationRunner {
    private final EmpresaRepository empresaRepository;

    public EmpresaCorpalivSeeder(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (empresaRepository.findByNombreIgnoreCase("CORPALIV").isEmpty()) {
            Empresa corpaliv = new Empresa();
            corpaliv.setNombre("CORPALIV");
            corpaliv.setActiva(true);
            empresaRepository.save(corpaliv);
        }
    }
}
