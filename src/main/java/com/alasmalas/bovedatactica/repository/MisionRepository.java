package com.alasmalas.bovedatactica.repository;

import com.alasmalas.bovedatactica.model.Mision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MisionRepository extends JpaRepository<Mision, Long> {

    List<Mision> findByContratoId(Long contratoId);
}
