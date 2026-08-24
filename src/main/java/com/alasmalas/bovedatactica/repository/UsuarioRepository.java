package com.alasmalas.bovedatactica.repository;

import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByRol(Rol rol);
}
