package com.alasmalas.bovedatactica.dto;

public class LogEventoDTO {

    private Long id;
    private String fecha; // ISO-8601
    private String texto;
    private Double monto;
    private String tipo; // INFO | SUCCESS | DANGER

    public LogEventoDTO() {
    }

    public LogEventoDTO(Long id, String fecha, String texto, Double monto, String tipo) {
        this.id = id;
        this.fecha = fecha;
        this.texto = texto;
        this.monto = monto;
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
