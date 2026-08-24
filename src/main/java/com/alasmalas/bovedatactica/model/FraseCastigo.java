package com.alasmalas.bovedatactica.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/**
 * Equivalente a cada elemento de state.frases (originalmente FRASES_DEFAULT)
 * en el prototipo HTML.
 */
@Entity
@Table(name = "frases_castigo")
public class FraseCastigo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "contrato_id", nullable = false)
    @JsonIgnore
    private Contrato contrato;

    @Column(nullable = false, length = 300)
    private String texto;

    public FraseCastigo() {
    }

    public FraseCastigo(Contrato contrato, String texto) {
        this.contrato = contrato;
        this.texto = texto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public void setContrato(Contrato contrato) {
        this.contrato = contrato;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }
}
