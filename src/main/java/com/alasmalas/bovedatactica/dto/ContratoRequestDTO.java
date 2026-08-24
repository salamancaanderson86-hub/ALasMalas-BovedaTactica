package com.alasmalas.bovedatactica.dto;

import java.util.List;

/**
 * Cuerpo compartido por "crear contrato" (onboarding, POST /api/contratos) y
 * "editar contrato" (PUT /api/contratos/{id}, equivalente a guardarEdicion()).
 * En la creacion se ignoran implacable/pausado (siempre arrancan en false).
 */
public class ContratoRequestDTO {

    private String objetivo;
    private String motivo;
    private String compromiso;   // "TOTAL" | "FLEXIBLE"
    private Double multa;
    private Integer plazoMeses;
    private String tolerancia;   // "BAJO" | "MEDIO" | "CERO"
    private Boolean implacable;
    private List<MisionRequestDTO> misiones;

    public ContratoRequestDTO() {
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getCompromiso() {
        return compromiso;
    }

    public void setCompromiso(String compromiso) {
        this.compromiso = compromiso;
    }

    public Double getMulta() {
        return multa;
    }

    public void setMulta(Double multa) {
        this.multa = multa;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public String getTolerancia() {
        return tolerancia;
    }

    public void setTolerancia(String tolerancia) {
        this.tolerancia = tolerancia;
    }

    public Boolean getImplacable() {
        return implacable;
    }

    public void setImplacable(Boolean implacable) {
        this.implacable = implacable;
    }

    public List<MisionRequestDTO> getMisiones() {
        return misiones;
    }

    public void setMisiones(List<MisionRequestDTO> misiones) {
        this.misiones = misiones;
    }
}
