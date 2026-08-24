package com.alasmalas.bovedatactica.dto;

public class MisionEstadoDTO {

    private Long id;
    private String nombre;
    private String horaInicio; // "HH:mm"
    private String horaFin;    // "HH:mm"
    private boolean opcional;
    private boolean validada;
    private boolean penalizada;
    private String estado; // PENDIENTE | ACTIVA | GRACIA | CUMPLIDA | INCUMPLIDA
    private long segundosObjetivo; // segundos hasta que inicia (pendiente) o hasta que vence (activa/gracia)

    public MisionEstadoDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public boolean isOpcional() {
        return opcional;
    }

    public void setOpcional(boolean opcional) {
        this.opcional = opcional;
    }

    public boolean isValidada() {
        return validada;
    }

    public void setValidada(boolean validada) {
        this.validada = validada;
    }

    public boolean isPenalizada() {
        return penalizada;
    }

    public void setPenalizada(boolean penalizada) {
        this.penalizada = penalizada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getSegundosObjetivo() {
        return segundosObjetivo;
    }

    public void setSegundosObjetivo(long segundosObjetivo) {
        this.segundosObjetivo = segundosObjetivo;
    }
}
