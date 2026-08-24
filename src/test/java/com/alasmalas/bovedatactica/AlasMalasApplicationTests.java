package com.alasmalas.bovedatactica;

import org.junit.jupiter.api.Test;

/**
 * Prueba minima de humo. No usamos @SpringBootTest aqui porque levantar el
 * contexto completo requiere una conexion real a MySQL; si tienes la base
 * corriendo puedes cambiar esta clase para usar @SpringBootTest.
 */
class AlasMalasApplicationTests {

    @Test
    void sanityCheck() {
        assert true;
    }
}
