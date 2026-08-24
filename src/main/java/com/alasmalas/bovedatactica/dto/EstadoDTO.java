package com.alasmalas.bovedatactica.dto;

import java.util.List;

/**
 * "Fotografia" completa del contrato activo: es lo que devuelven casi todos
 * los endpoints que cambian algo, y lo que el frontend vuelve a pedir para
 * refrescar pantalla. Reemplaza al objeto global "state" del prototipo HTML,
 * pero ahora viene siempre calculado desde la base de datos.
 */
public class EstadoDTO {

    private Long contratoId;
    private String objetivo;
    private String motivo;
    private String compromiso;
    private Double multa;
    private Integer plazoMeses;
    private String tolerancia;
    private boolean implacable;
    private boolean pausado;
    private Double liquidez;
    private Double boveda;
    private String fechaFirma;      // ISO-8601, puede ser null si no se ha firmado
    private String fechaLiberacion; // ISO-8601, calculada = fechaFirma + plazoMeses
    private String nombreOperativo;
    private boolean contratoFirmado;

    private List<MisionEstadoDTO> misiones;
    private List<LogEventoDTO> log;
    private List<FraseDTO> frases;
    private StatsDTO stats;

    public EstadoDTO() {
    }

    public Long getContratoId() {
        return contratoId;
    }

    public void setContratoId(Long contratoId) {
        this.contratoId = contratoId;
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

    public boolean isImplacable() {
        return implacable;
    }

    public void setImplacable(boolean implacable) {
        this.implacable = implacable;
    }

    public boolean isPausado() {
        return pausado;
    }

    public void setPausado(boolean pausado) {
        this.pausado = pausado;
    }

    public Double getLiquidez() {
        return liquidez;
    }

    public void setLiquidez(Double liquidez) {
        this.liquidez = liquidez;
    }

    public Double getBoveda() {
        return boveda;
    }

    public void setBoveda(Double boveda) {
        this.boveda = boveda;
    }

    public String getFechaFirma() {
        return fechaFirma;
    }

    public void setFechaFirma(String fechaFirma) {
        this.fechaFirma = fechaFirma;
    }

    public String getFechaLiberacion() {
        return fechaLiberacion;
    }

    public void setFechaLiberacion(String fechaLiberacion) {
        this.fechaLiberacion = fechaLiberacion;
    }

    public String getNombreOperativo() {
        return nombreOperativo;
    }

    public void setNombreOperativo(String nombreOperativo) {
        this.nombreOperativo = nombreOperativo;
    }

    public boolean isContratoFirmado() {
        return contratoFirmado;
    }

    public void setContratoFirmado(boolean contratoFirmado) {
        this.contratoFirmado = contratoFirmado;
    }

    public List<MisionEstadoDTO> getMisiones() {
        return misiones;
    }

    public void setMisiones(List<MisionEstadoDTO> misiones) {
        this.misiones = misiones;
    }

    public List<LogEventoDTO> getLog() {
        return log;
    }

    public void setLog(List<LogEventoDTO> log) {
        this.log = log;
    }

    public List<FraseDTO> getFrases() {
        return frases;
    }

    public void setFrases(List<FraseDTO> frases) {
        this.frases = frases;
    }

    public StatsDTO getStats() {
        return stats;
    }

    public void setStats(StatsDTO stats) {
        this.stats = stats;
    }
}
