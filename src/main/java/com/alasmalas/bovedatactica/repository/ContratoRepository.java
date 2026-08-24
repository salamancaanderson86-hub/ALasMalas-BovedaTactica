package com.alasmalas.bovedatactica.repository;

import com.alasmalas.bovedatactica.model.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    Optional<Contrato> findByUsuarioId(Long usuarioId);

    /**
     * En esta aplicacion solo existe un contrato activo (el del operativo),
     * asi que este metodo es la forma mas simple de recuperarlo sin importar
     * si quien pregunta es el usuario operativo o el administrador.
     */
    Optional<Contrato> findFirstByOrderByIdAsc();
}
