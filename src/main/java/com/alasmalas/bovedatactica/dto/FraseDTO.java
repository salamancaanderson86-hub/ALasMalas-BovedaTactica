package com.alasmalas.bovedatactica.dto;

public class FraseDTO {

    private Long id;
    private String texto;

    public FraseDTO() {
    }

    public FraseDTO(Long id, String texto) {
        this.id = id;
        this.texto = texto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }
}
