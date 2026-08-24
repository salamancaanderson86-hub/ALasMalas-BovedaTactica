package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.AjusteManualDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.LogEvento;
import com.alasmalas.bovedatactica.model.enums.TipoLog;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.LogEventoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock ContratoRepository contratoRepository;
    @Mock LogEventoRepository logEventoRepository;
    @Mock LogService logService;
    @InjectMocks AdminService adminService;

    @Test
    void calculaEstadisticasYPorcentajeDeCumplimiento() {
        LogEvento multa = new LogEvento();
        multa.setTipo(TipoLog.DANGER);
        multa.setMonto(25000.0);
        LogEvento validacion = new LogEvento();
        validacion.setTipo(TipoLog.SUCCESS);
        validacion.setMonto(null);
        when(logEventoRepository.findByContratoIdOrderByFechaDesc(7L)).thenReturn(List.of(multa, validacion));

        var stats = adminService.calcularEstadisticas(7L);

        assertThat(stats.getCountMultas()).isEqualTo(1);
        assertThat(stats.getTotalMultas()).isEqualTo(25000.0);
        assertThat(stats.getCountValidaciones()).isEqualTo(1);
        assertThat(stats.getPct()).isEqualTo(50);
    }

    @Test
    void ajustarFondosSoloCambiaValoresPresentesYRegistraEvento() {
        Contrato contrato = new Contrato();
        contrato.setLiquidez(100.0);
        contrato.setBoveda(20.0);
        AjusteManualDTO ajuste = new AjusteManualDTO();
        ajuste.setLiquidez(400.0);
        when(contratoRepository.findById(3L)).thenReturn(Optional.of(contrato));
        when(contratoRepository.save(contrato)).thenReturn(contrato);

        Contrato resultado = adminService.ajustarFondos(3L, ajuste);

        assertThat(resultado.getLiquidez()).isEqualTo(400.0);
        assertThat(resultado.getBoveda()).isEqualTo(20.0);
        verify(logService).registrar(contrato, "(Admin) Ajuste manual de fondos aplicado", null, TipoLog.INFO);
    }

    @Test
    void togglePausaInvierteEstadoNuloComoActivado() {
        Contrato contrato = new Contrato();
        contrato.setPausado(null);
        when(contratoRepository.findById(3L)).thenReturn(Optional.of(contrato));
        when(contratoRepository.save(contrato)).thenReturn(contrato);

        adminService.togglePausa(3L);

        assertThat(contrato.getPausado()).isTrue();
        verify(logService).registrar(contrato, "(Admin) Sistema pausado", null, TipoLog.INFO);
    }
}
