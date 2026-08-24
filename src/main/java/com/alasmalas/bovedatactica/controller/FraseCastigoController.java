package com.alasmalas.bovedatactica.controller;

import com.alasmalas.bovedatactica.dto.EstadoDTO;
import com.alasmalas.bovedatactica.dto.TextoDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.service.ContratoService;
import com.alasmalas.bovedatactica.service.EstadoService;
import com.alasmalas.bovedatactica.service.FraseCastigoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/frases")
public class FraseCastigoController {

    @Autowired
    private FraseCastigoService fraseCastigoService;

    @Autowired
    private ContratoService contratoService;

    @Autowired
    private EstadoService estadoService;

    /** Equivalente a agregarFrase(). */
    @PostMapping("/{contratoId}")
    public EstadoDTO agregarFrase(@PathVariable Long contratoId, @RequestBody TextoDTO dto) {
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        fraseCastigoService.agregarFrase(contrato, dto.getTexto());
        return estadoService.construir(contrato);
    }

    /** Equivalente a quitarFrase(i). */
    @DeleteMapping("/{fraseId}")
    public EstadoDTO quitarFrase(@PathVariable Long fraseId) {
        Contrato contrato = fraseCastigoService.quitarFrase(fraseId);
        return estadoService.construir(contrato);
    }

    /** Equivalente a restaurarFrases(). */
    @PostMapping("/{contratoId}/restaurar")
    public EstadoDTO restaurarFrasesPorDefecto(@PathVariable Long contratoId) {
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        fraseCastigoService.restaurarFrasesPorDefecto(contrato);
        return estadoService.construir(contrato);
    }
}
