package com.alasmalas.bovedatactica.exception;

/** Se lanza cuando se pide por id un Usuario, Contrato, Mision o Frase que no existe. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
