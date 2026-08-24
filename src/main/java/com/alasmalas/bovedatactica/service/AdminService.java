package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.AjusteManualDTO;
import com.alasmalas.bovedatactica.dto.StatsDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.LogEvento;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Rol;
import com.alasmalas.bovedatactica.model.enums.TipoLog;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.LogEventoRepository;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class AdminService {

    private static final DateTimeFormatter FMT_TXT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", new Locale("es", "CO"));

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private LogEventoRepository logEventoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LogService logService;

    /**
     * Equivalente a calcularStats(): cuenta multas aplicadas, total multado,
     * misiones validadas y porcentaje de cumplimiento a partir del log de eventos.
     */
    public StatsDTO calcularEstadisticas(Long contratoId) {
        List<LogEvento> log = logEventoRepository.findByContratoIdOrderByFechaDesc(contratoId);
        long countMultas = log.stream().filter(l -> l.getTipo() == TipoLog.DANGER).count();
        double totalMultas = log.stream()
                .filter(l -> l.getTipo() == TipoLog.DANGER && l.getMonto() != null)
                .mapToDouble(LogEvento::getMonto)
                .sum();
        long countValidaciones = log.stream().filter(l -> l.getTipo() == TipoLog.SUCCESS).count();
        long total = countMultas + countValidaciones;
        int pct = total > 0 ? (int) Math.round((countValidaciones * 100.0) / total) : 0;
        return new StatsDTO(countMultas, totalMultas, countValidaciones, pct);
    }

    /**
     * Equivalente a aplicarAjusteManual(): sobreescribe liquidez y/o boveda a mano.
     */
    @Transactional
    public Contrato ajustarFondos(Long contratoId, AjusteManualDTO dto) {
        Contrato contrato = contratoRepository.findById(contratoId).orElseThrow();
        if (dto.getLiquidez() != null) {
            contrato.setLiquidez(dto.getLiquidez());
        }
        if (dto.getBoveda() != null) {
            contrato.setBoveda(dto.getBoveda());
        }
        contrato = contratoRepository.save(contrato);
        logService.registrar(contrato, "(Admin) Ajuste manual de fondos aplicado", null, TipoLog.INFO);
        return contrato;
    }

    /**
     * Equivalente a togglePausa(): activa/desactiva el modo pausa (mientras
     * esta activo no se aplican multas por misiones vencidas).
     */
    @Transactional
    public Contrato togglePausa(Long contratoId) {
        Contrato contrato = contratoRepository.findById(contratoId).orElseThrow();
        contrato.setPausado(!Boolean.TRUE.equals(contrato.getPausado()));
        contrato = contratoRepository.save(contrato);
        logService.registrar(contrato,
                Boolean.TRUE.equals(contrato.getPausado()) ? "(Admin) Sistema pausado" : "(Admin) Sistema reanudado",
                null, TipoLog.INFO);
        return contrato;
    }

    /**
     * Equivalente a guardarNombreOperativo().
     */
    @Transactional
    public void guardarNombreOperativo(String nombre) {
        Usuario operativo = usuarioRepository.findByRol(Rol.USUARIO).orElseThrow();
        operativo.setNombreOperativo(nombre == null ? "" : nombre.trim());
        usuarioRepository.save(operativo);

        contratoRepository.findByUsuarioId(operativo.getId()).ifPresent(contrato ->
                logService.registrar(contrato, "(Admin) Nombre del operativo actualizado", null, TipoLog.INFO));
    }

    /**
     * Equivalente a reiniciarDia(): pone validada=false y penalizada=false
     * en todas las misiones del contrato.
     */
    @Transactional
    public void reiniciarDia(Long contratoId) {
        Contrato contrato = contratoRepository.findById(contratoId).orElseThrow();
        for (Mision mision : misionRepository.findByContratoId(contratoId)) {
            mision.setValidada(false);
            mision.setPenalizada(false);
            misionRepository.save(mision);
        }
        logService.registrar(contrato, "(Admin) Misiones del dia reiniciadas", null, TipoLog.INFO);
    }

    /**
     * Equivalente a vaciarLog().
     */
    @Transactional
    public void vaciarLog(Long contratoId) {
        logEventoRepository.deleteByContratoId(contratoId);
    }

    /**
     * Equivalente a exportarLog(): arma el mismo texto plano que descargaba
     * el prototipo como a_las_malas_historial.txt.
     */
    public String exportarLogComoTexto(Long contratoId) {
        List<LogEvento> log = logEventoRepository.findByContratoIdOrderByFechaDesc(contratoId);
        if (log.isEmpty()) {
            return "Sin eventos registrados.";
        }
        StringBuilder sb = new StringBuilder();
        for (LogEvento l : log) {
            sb.append(l.getFecha().format(FMT_TXT)).append(" - ").append(l.getTexto());
            if (l.getMonto() != null) {
                String signo = l.getTipo() == TipoLog.DANGER ? "-" : "+";
                sb.append(" (").append(signo).append(String.format(Locale.US, "%,.0f", l.getMonto())).append(" COP)");
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }
}
