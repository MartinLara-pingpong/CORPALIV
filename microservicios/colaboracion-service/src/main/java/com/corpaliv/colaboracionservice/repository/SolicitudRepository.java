
package com.corpaliv.colaboracionservice.repository;

import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitudRepository extends JpaRepository<SolicitudColaboracion, String> {

    List<SolicitudColaboracion> findByPropietarioCorreo(String propietarioCorreo);

    List<SolicitudColaboracion> findByEmpresaAsignadaId(Long empresaAsignadaId);

}
