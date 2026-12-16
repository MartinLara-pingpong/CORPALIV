package com.corpaliv.usuarioservice.repository;

import com.corpaliv.usuarioservice.model.InvitacionCuenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InvitacionCuentaRepository extends JpaRepository<InvitacionCuenta, Long> {
    Optional<InvitacionCuenta> findByTokenHashAndUsadaFalseAndVenceEnAfter(
            String tokenHash, LocalDateTime ahora);
    List<InvitacionCuenta> findByCorreoIgnoreCaseAndUsadaFalse(String correo);
}
