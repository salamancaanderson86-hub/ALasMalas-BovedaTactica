package com.alasmalas.bovedatactica.dto;

/** Equivalente a lo que arma calcularStats() en el prototipo HTML. */
public class StatsDTO {

    private long countMultas;
    private double totalMultas;
    private long countValidaciones;
    private int pct;

    public StatsDTO() {
    }

    public StatsDTO(long countMultas, double totalMultas, long countValidaciones, int pct) {
        this.countMultas = countMultas;
        this.totalMultas = totalMultas;
        this.countValidaciones = countValidaciones;
        this.pct = pct;
    }

    public long getCountMultas() {
        return countMultas;
    }

    public void setCountMultas(long countMultas) {
        this.countMultas = countMultas;
    }

    public double getTotalMultas() {
        return totalMultas;
    }

    public void setTotalMultas(double totalMultas) {
        this.totalMultas = totalMultas;
    }

    public long getCountValidaciones() {
        return countValidaciones;
    }

    public void setCountValidaciones(long countValidaciones) {
        this.countValidaciones = countValidaciones;
    }

    public int getPct() {
        return pct;
    }

    public void setPct(int pct) {
        this.pct = pct;
    }
}
