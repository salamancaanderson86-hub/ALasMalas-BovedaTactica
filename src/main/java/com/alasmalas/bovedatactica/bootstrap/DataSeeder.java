package com.alasmalas.bovedatactica.bootstrap;

import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Rol;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Crea los usuarios demo la primera vez que arranca la aplicacion, iguales a
 * las credenciales quemadas en el prototipo HTML (usuario/1234, admin/admin1234).
 * Es idempotente: si ya existen, no hace nada.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByUsername("usuario").isEmpty()) {
            Usuario operativo = new Usuario("usuario", "1234", Rol.USUARIO);
            operativo.setNombreOperativo("OPERATIVO");
            usuarioRepository.save(operativo);
            System.out.println("[DataSeeder] Usuario demo creado: usuario / 1234");
        }
        if (usuarioRepository.findByUsername("admin").isEmpty()) {
            Usuario admin = new Usuario("admin", "admin1234", Rol.ADMIN);
            admin.setNombreOperativo("ADMINISTRADOR");
            usuarioRepository.save(admin);
            System.out.println("[DataSeeder] Usuario demo creado: admin / admin1234");
        }
    }
}
