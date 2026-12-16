package com.corpaliv.usuarioservice.repository;

import com.corpaliv.usuarioservice.model.TokenRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {

    Optional<TokenRecuperacion> findTopByCorreoIgnoreCaseAndUsadoFalseOrderByCreadoEnDesc(String correo);

    List<TokenRecuperacion> findByCorreoIgnoreCaseAndUsadoFalse(String correo);
}

