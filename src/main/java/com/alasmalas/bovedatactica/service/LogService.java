package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.LogEvento;
import com.alasmalas.bovedatactica.model.enums.TipoLog;
import com.alasmalas.bovedatactica.repository.LogEventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Equivalente a addLog(text, monto, type) del prototipo HTML, pero
 * persistiendo cada evento en la tabla log_eventos en vez de un arreglo en memoria.
 */
@Service
public class LogService {

    @Autowired
    private LogEventoRepository logEventoRepository;

    public void registrar(Contrato contrato, String texto, Double monto, TipoLog tipo) {
        LogEvento evento = new LogEvento(contrato, texto, monto, tipo);
        logEventoRepository.save(evento);
    }
}
