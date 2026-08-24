package com.alasmalas.bovedatactica.exception;

public class ApiErrorDTO {

    private String mensaje;

    public ApiErrorDTO() {
    }

    public ApiErrorDTO(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
