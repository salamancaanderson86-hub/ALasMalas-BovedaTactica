package com.alasmalas.bovedatactica.dto;

public class LoginResponseDTO {

    private Long usuarioId;
    private String username;
    private String rol;
    private String nombreOperativo;

    /** true si ya existe un contrato firmado (fechaFirma != null) para el operativo. */
    private boolean contratoFirmado;

    /** true si ya existe una fila de Contrato (aunque no este firmado todavia). */
    private boolean contratoExiste;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(Long usuarioId, String username, String rol, String nombreOperativo,
                             boolean contratoFirmado, boolean contratoExiste) {
        this.usuarioId = usuarioId;
        this.username = username;
        this.rol = rol;
        this.nombreOperativo = nombreOperativo;
        this.contratoFirmado = contratoFirmado;
        this.contratoExiste = contratoExiste;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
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

    public boolean isContratoExiste() {
        return contratoExiste;
    }

    public void setContratoExiste(boolean contratoExiste) {
        this.contratoExiste = contratoExiste;
    }
}
