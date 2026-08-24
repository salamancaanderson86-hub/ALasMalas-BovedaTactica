package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.exception.RecursoNoEncontradoException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.enums.EstadoMision;
import com.alasmalas.bovedatactica.model.enums.TipoLog;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class MisionService {

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private LogService logService;

    /**
     * Equivalente a getMisionEstado(m, now) del prototipo HTML: calcula si la
     * mision esta PENDIENTE, ACTIVA, en GRACIA, CUMPLIDA o INCUMPLIDA,
     * comparando horaInicio/horaFin (de hoy) con la hora actual y sumando los
     * minutos de gracia de la tolerancia del contrato (0 si esta en modo
     * implacable, igual que graceMin = state.implacable ? 0 : TOL_MIN[...]).
     */
    public EstadoMision calcularEstado(Mision mision, Contrato contrato, LocalDateTime ahora) {
        if (Boolean.TRUE.equals(mision.getValidada())) {
            return EstadoMision.CUMPLIDA;
        }

        LocalDateTime inicio = ahora.toLocalDate().atTime(mision.getHoraInicio());
        LocalDateTime fin = ahora.toLocalDate().atTime(mision.getHoraFin());

        int graceMin = Boolean.TRUE.equals(contrato.getImplacable())
                ? 0
                : contrato.getTolerancia().getMinutosGracia();
        LocalDateTime finGracia = fin.plusMinutes(graceMin);

        if (ahora.isBefore(inicio)) {
            return EstadoMision.PENDIENTE;
        }
        if (!ahora.isBefore(inicio) && !ahora.isAfter(fin)) {
            return EstadoMision.ACTIVA;
        }
        if (ahora.isAfter(fin) && !ahora.isAfter(finGracia)) {
            return EstadoMision.GRACIA;
        }
        return EstadoMision.INCUMPLIDA;
    }

    /**
     * Equivalente a validarMision(id): el operativo marca la mision como
     * cumplida (solo si todavia no lo estaba).
     */
    @Transactional
    public void validarMision(Long misionId) {
        Mision mision = obtenerMision(misionId);
        if (Boolean.TRUE.equals(mision.getValidada())) {
            return;
        }
        mision.setValidada(true);
        misionRepository.save(mision);
        logService.registrar(mision.getContrato(), "Cumplimiento validado: " + mision.getNombre(), null, TipoLog.SUCCESS);
    }

    /**
     * Equivalente a forzarValidacion(id) del panel admin.
     */
    @Transactional
    public void forzarValidacion(Long misionId) {
        Mision mision = obtenerMision(misionId);
        mision.setValidada(true);
        mision.setPenalizada(true);
        misionRepository.save(mision);
        logService.registrar(mision.getContrato(), "(Admin) Validacion forzada: " + mision.getNombre(), null, TipoLog.SUCCESS);
    }

    /**
     * Equivalente a forzarMulta(id) / aplicarMulta(m) del panel admin: mueve
     * el monto de la multa de liquidez a boveda (x2 si el contrato esta en
     * modo implacable) y marca la mision como penalizada.
     */
    @Transactional
    public void forzarMulta(Long misionId) {
        Mision mision = obtenerMision(misionId);
        if (Boolean.TRUE.equals(mision.getPenalizada())) {
            return;
        }
        aplicarMulta(mision);
    }

    /**
     * Logica compartida de "aplicarMulta(m)" del prototipo: usada tanto por
     * las acciones manuales del admin como por el MisionScheduler cuando
     * detecta una mision obligatoria vencida sin validar.
     */
    @Transactional
    public void aplicarMulta(Mision mision) {
        Contrato contrato = mision.getContrato();
        double monto = contrato.getMulta() * (Boolean.TRUE.equals(contrato.getImplacable()) ? 2 : 1);
        contrato.setLiquidez(contrato.getLiquidez() - monto);
        contrato.setBoveda(contrato.getBoveda() + monto);
        mision.setPenalizada(true);
        misionRepository.save(mision);
        logService.registrar(contrato, "Incumplimiento: " + mision.getNombre(), monto, TipoLog.DANGER);
    }

    /**
     * Equivalente a la rama "opcional" de tick(): la mision opcional que
     * vence sin validar solo queda registrada, sin costo.
     */
    @Transactional
    public void registrarOpcionalSinValidar(Mision mision) {
        mision.setPenalizada(true);
        misionRepository.save(mision);
        logService.registrar(mision.getContrato(), "Mision opcional sin validar: " + mision.getNombre(), null, TipoLog.INFO);
    }

    public Mision obtenerMision(Long misionId) {
        return misionRepository.findById(misionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la mision con id " + misionId));
    }
}
