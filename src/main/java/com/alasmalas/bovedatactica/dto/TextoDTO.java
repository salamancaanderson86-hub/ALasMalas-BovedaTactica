package com.alasmalas.bovedatactica.dto;

/**
 * DTO generico para peticiones que solo mandan un campo de texto:
 * nombre del operativo (guardarNombreOperativo) o una frase nueva (agregarFrase).
 */
public class TextoDTO {

    private String texto;

    public TextoDTO() {
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }
}
