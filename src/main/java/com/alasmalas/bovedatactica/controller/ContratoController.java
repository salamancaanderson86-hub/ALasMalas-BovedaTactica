package com.alasmalas.bovedatactica.controller;

import com.alasmalas.bovedatactica.dto.ContratoRequestDTO;
import com.alasmalas.bovedatactica.dto.EstadoDTO;
import com.alasmalas.bovedatactica.exception.RecursoNoEncontradoException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.service.ContratoService;
import com.alasmalas.bovedatactica.service.EstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contratos")
public class ContratoController {

    @Autowired
    private ContratoService contratoService;

    @Autowired
    private EstadoService estadoService;

    /**
     * Estado completo del contrato activo (el unico que maneja esta app).
     * 404 si el administrador todavia no ha creado ninguno (equivalente a
     * la pantalla view-locked del prototipo cuando un operativo entra antes
     * de que exista contrato).
     */
    @GetMapping("/estado")
    public EstadoDTO estado() {
        Contrato contrato = contratoService.obtenerContratoActivo()
                .orElseThrow(() -> new RecursoNoEncontradoException("Todavia no existe un contrato configurado"));
        return estadoService.construir(contrato);
    }

    /**
     * Equivalente al wizard de onboarding + firmarContrato().
     */
    @PostMapping
    public EstadoDTO crearOFirmarContrato(@RequestBody ContratoRequestDTO dto) {
        Contrato contrato = contratoService.crearOFirmarContrato(dto);
        return estadoService.construir(contrato);
    }

    /**
     * Equivalente a guardarEdicion() del modal "Editar contrato".
     */
    @PutMapping("/{contratoId}")
    public EstadoDTO editarContrato(@PathVariable Long contratoId, @RequestBody ContratoRequestDTO dto) {
        Contrato contrato = contratoService.editarContrato(contratoId, dto);
        return estadoService.construir(contrato);
    }

    /**
     * Equivalente a liberarBovedaAnticipada().
     */
    @PostMapping("/{contratoId}/liberar-anticipado")
    public EstadoDTO liberarBovedaAnticipada(@PathVariable Long contratoId) {
        Contrato contrato = contratoService.liberarBovedaAnticipada(contratoId);
        return estadoService.construir(contrato);
    }

    /**
     * Equivalente a reiniciarContrato() (zona de peligro admin). Devuelve el
     * estado ya reseteado, con contratoFirmado=false para que el frontend
     * vuelva a mostrar el onboarding.
     */
    @PostMapping("/{contratoId}/reiniciar")
    public EstadoDTO reiniciarContrato(@PathVariable Long contratoId) {
        contratoService.reiniciarContrato(contratoId);
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        return estadoService.construir(contrato);
    }
}
