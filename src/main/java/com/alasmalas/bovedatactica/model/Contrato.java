package com.alasmalas.bovedatactica.model;

import com.alasmalas.bovedatactica.model.enums.Compromiso;
import com.alasmalas.bovedatactica.model.enums.Tolerancia;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Equivalente al objeto "state" del prototipo HTML (sin misiones/log/frases,
 * que se guardan en sus propias tablas relacionadas). En esta aplicacion solo
 * existe un Contrato activo por operativo (el usuario con rol USUARIO).
 */
@Entity
@Table(name = "contratos")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(length = 150)
    private String objetivo;

    @Column(columnDefinition = "TEXT")
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Compromiso compromiso = Compromiso.TOTAL;

    @Column(nullable = false)
    private Double multa = 50000.0;

    @Column(name = "plazo_meses", nullable = false)
    private Integer plazoMeses = 12;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Tolerancia tolerancia = Tolerancia.MEDIO;

    @Column(nullable = false)
    private Boolean implacable = false;

    @Column(nullable = false)
    private Boolean pausado = false;

    @Column(nullable = false)
    private Double liquidez = 1000000.0;

    @Column(nullable = false)
    private Double boveda = 0.0;

    @Column(name = "fecha_firma")
    private LocalDateTime fechaFirma;

    @Column(name = "fecha_liberacion")
    private LocalDateTime fechaLiberacion;

    @OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Mision> misiones = new ArrayList<>();

    @OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogEvento> log = new ArrayList<>();

    @OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FraseCastigo> frases = new ArrayList<>();

    public Contrato() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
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

    public Compromiso getCompromiso() {
        return compromiso;
    }

    public void setCompromiso(Compromiso compromiso) {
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

    public Tolerancia getTolerancia() {
        return tolerancia;
    }

    public void setTolerancia(Tolerancia tolerancia) {
        this.tolerancia = tolerancia;
    }

    public Boolean getImplacable() {
        return implacable;
    }

    public void setImplacable(Boolean implacable) {
        this.implacable = implacable;
    }

    public Boolean getPausado() {
        return pausado;
    }

    public void setPausado(Boolean pausado) {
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

    public LocalDateTime getFechaFirma() {
        return fechaFirma;
    }

    public void setFechaFirma(LocalDateTime fechaFirma) {
        this.fechaFirma = fechaFirma;
    }

    public LocalDateTime getFechaLiberacion() {
        return fechaLiberacion;
    }

    public void setFechaLiberacion(LocalDateTime fechaLiberacion) {
        this.fechaLiberacion = fechaLiberacion;
    }

    public List<Mision> getMisiones() {
        return misiones;
    }

    public void setMisiones(List<Mision> misiones) {
        this.misiones = misiones;
    }

    public List<LogEvento> getLog() {
        return log;
    }

    public void setLog(List<LogEvento> log) {
        this.log = log;
    }

    public List<FraseCastigo> getFrases() {
        return frases;
    }

    public void setFrases(List<FraseCastigo> frases) {
        this.frases = frases;
    }
}
