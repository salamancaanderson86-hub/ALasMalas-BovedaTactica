package com.alasmalas.bovedatactica.dto;

/**
 * Datos que llegan del editor de misiones del wizard / modal de edicion
 * (equivalente a cada fila de .mision-edit-row en el prototipo HTML).
 */
public class MisionRequestDTO {

    private Long id; // null si es una mision nueva
    private String nombre;
    private String horaInicio; // formato "HH:mm"
    private String horaFin;    // formato "HH:mm"
    private boolean opcional;

    public MisionRequestDTO() {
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
}
