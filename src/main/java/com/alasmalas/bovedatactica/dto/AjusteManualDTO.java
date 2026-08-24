package com.alasmalas.bovedatactica.dto;

/** Equivalente a los inputs adm_liquidez / adm_boveda de aplicarAjusteManual(). */
public class AjusteManualDTO {

    private Double liquidez; // null = no tocar
    private Double boveda;   // null = no tocar

    public AjusteManualDTO() {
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
}
