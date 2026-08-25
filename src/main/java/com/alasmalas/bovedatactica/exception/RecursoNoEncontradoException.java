package com.alasmalas.bovedatactica.exception;

/** Se lanza cuando se pide por id un Usuario, Contrato, Mision o Frase que no existe. */
public class RecursoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
