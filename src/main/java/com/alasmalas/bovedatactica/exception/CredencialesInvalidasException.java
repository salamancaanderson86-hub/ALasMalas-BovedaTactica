package com.alasmalas.bovedatactica.exception;

/** Se lanza cuando el login falla (equivalente a "CREDENCIALES INCORRECTAS" del HTML). */
public class CredencialesInvalidasException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
