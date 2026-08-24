package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.enums.EstadoMision;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Equivalente al setInterval(tick, 1000) del prototipo HTML: revisa
 * periodicamente todas las misiones del contrato y aplica la multa
 * automaticamente a las obligatorias que vencieron sin validar (o solo las
 * registra si son opcionales), a menos que el contrato este en pausa.
 *
 * fixedRate en milisegundos: 30000 = cada 30 segundos. El prototipo original
 * revisaba cada segundo porque todo vivia en el navegador; para una tarea
 * respaldada por base de datos no hace falta tanta frecuencia, pero puedes
 * bajarlo si quieres que la multa se sienta mas "inmediata".
 */
@Component
public class MisionScheduler {

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private MisionService misionService;

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void evaluarMisionesVencidas() {
        contratoRepository.findFirstByOrderByIdAsc().ifPresent(contrato -> {
            if (contrato.getFechaFirma() == null || Boolean.TRUE.equals(contrato.getPausado())) {
                return; // sin contrato firmado, o en modo pausa: no se evalua nada
            }

            LocalDateTime ahora = LocalDateTime.now();
            List<Mision> misiones = misionRepository.findByContratoId(contrato.getId());

            for (Mision mision : misiones) {
                if (Boolean.TRUE.equals(mision.getPenalizada()) || Boolean.TRUE.equals(mision.getValidada())) {
                    continue;
                }
                EstadoMision estado = misionService.calcularEstado(mision, contrato, ahora);
                if (estado != EstadoMision.INCUMPLIDA) {
                    continue;
                }
                if (Boolean.TRUE.equals(mision.getOpcional())) {
                    misionService.registrarOpcionalSinValidar(mision);
                } else {
                    misionService.aplicarMulta(mision);
                }
            }
        });
    }
}
