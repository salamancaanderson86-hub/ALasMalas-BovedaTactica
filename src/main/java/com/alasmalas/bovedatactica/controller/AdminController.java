package com.alasmalas.bovedatactica.controller;

import com.alasmalas.bovedatactica.dto.AjusteManualDTO;
import com.alasmalas.bovedatactica.dto.EstadoDTO;
import com.alasmalas.bovedatactica.dto.StatsDTO;
import com.alasmalas.bovedatactica.dto.TextoDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.service.AdminService;
import com.alasmalas.bovedatactica.service.ContratoService;
import com.alasmalas.bovedatactica.service.EstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ContratoService contratoService;

    @Autowired
    private EstadoService estadoService;

    @GetMapping("/{contratoId}/estadisticas")
    public StatsDTO estadisticas(@PathVariable Long contratoId) {
        return adminService.calcularEstadisticas(contratoId);
    }

    /** Equivalente a aplicarAjusteManual(). */
    @PutMapping("/{contratoId}/ajuste-manual")
    public EstadoDTO ajusteManual(@PathVariable Long contratoId, @RequestBody AjusteManualDTO dto) {
        Contrato contrato = adminService.ajustarFondos(contratoId, dto);
        return estadoService.construir(contrato);
    }

    /** Equivalente a togglePausa(). */
    @PostMapping("/{contratoId}/toggle-pausa")
    public EstadoDTO togglePausa(@PathVariable Long contratoId) {
        Contrato contrato = adminService.togglePausa(contratoId);
        return estadoService.construir(contrato);
    }

    /** Equivalente a guardarNombreOperativo(). */
    @PutMapping("/{contratoId}/nombre-operativo")
    public EstadoDTO nombreOperativo(@PathVariable Long contratoId, @RequestBody TextoDTO dto) {
        adminService.guardarNombreOperativo(dto.getTexto());
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        return estadoService.construir(contrato);
    }

    /** Equivalente a reiniciarDia(). */
    @PostMapping("/{contratoId}/reiniciar-dia")
    public EstadoDTO reiniciarDia(@PathVariable Long contratoId) {
        adminService.reiniciarDia(contratoId);
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        return estadoService.construir(contrato);
    }

    /** Equivalente a vaciarLog(). */
    @DeleteMapping("/{contratoId}/log")
    public EstadoDTO vaciarLog(@PathVariable Long contratoId) {
        adminService.vaciarLog(contratoId);
        Contrato contrato = contratoService.obtenerContratoOFallar(contratoId);
        return estadoService.construir(contrato);
    }

    /** Equivalente a exportarLog(): descarga a_las_malas_historial.txt. */
    @GetMapping("/{contratoId}/exportar-log")
    public ResponseEntity<String> exportarLog(@PathVariable Long contratoId) {
        String contenido = adminService.exportarLogComoTexto(contratoId);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"a_las_malas_historial.txt\"")
                .body(contenido);
    }
}
