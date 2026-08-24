package com.alasmalas.bovedatactica.repository;

import com.alasmalas.bovedatactica.model.LogEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogEventoRepository extends JpaRepository<LogEvento, Long> {

    List<LogEvento> findByContratoIdOrderByFechaDesc(Long contratoId);

    void deleteByContratoId(Long contratoId);
}
