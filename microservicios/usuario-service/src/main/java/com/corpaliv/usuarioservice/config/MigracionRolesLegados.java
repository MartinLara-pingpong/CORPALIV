package com.corpaliv.usuarioservice.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Conserva las cuentas existentes al consolidar voluntario/aliado bajo el rol público DONANTE. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MigracionRolesLegados implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public MigracionRolesLegados(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.update("UPDATE usuarios SET rol = 'DONANTE' WHERE UPPER(rol) IN ('VOLUNTARIO', 'ALIADO')");
    }
}
