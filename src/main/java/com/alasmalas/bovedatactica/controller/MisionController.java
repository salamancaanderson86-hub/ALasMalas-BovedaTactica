package com.alasmalas.bovedatactica.controller;

import com.alasmalas.bovedatactica.dto.EstadoDTO;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.service.EstadoService;
import com.alasmalas.bovedatactica.service.MisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/misiones")
public class MisionController {

    @Autowired
    private MisionService misionService;

    @Autowired
    private EstadoService estadoService;

    @PostMapping("/{misionId}/validar")
    public EstadoDTO validarMision(@PathVariable Long misionId) {
        misionService.validarMision(misionId);
        return estadoDeLaMision(misionId);
    }

    /** Solo lo usa el panel admin. */
    @PostMapping("/{misionId}/forzar-validacion")
    public EstadoDTO forzarValidacion(@PathVariable Long misionId) {
        misionService.forzarValidacion(misionId);
        return estadoDeLaMision(misionId);
    }

    /** Solo lo usa el panel admin. */
    @PostMapping("/{misionId}/forzar-multa")
    public EstadoDTO forzarMulta(@PathVariable Long misionId) {
        misionService.forzarMulta(misionId);
        return estadoDeLaMision(misionId);
    }

    private EstadoDTO estadoDeLaMision(Long misionId) {
        Mision mision = misionService.obtenerMision(misionId);
        return estadoService.construir(mision.getContrato());
    }
}
