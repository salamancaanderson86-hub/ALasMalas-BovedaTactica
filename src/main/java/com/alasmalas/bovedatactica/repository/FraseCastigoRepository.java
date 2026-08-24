package com.alasmalas.bovedatactica.repository;

import com.alasmalas.bovedatactica.model.FraseCastigo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraseCastigoRepository extends JpaRepository<FraseCastigo, Long> {

    List<FraseCastigo> findByContratoId(Long contratoId);
}
