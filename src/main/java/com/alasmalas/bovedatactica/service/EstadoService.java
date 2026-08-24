package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.EstadoDTO;
import com.alasmalas.bovedatactica.dto.FraseDTO;
import com.alasmalas.bovedatactica.dto.LogEventoDTO;
import com.alasmalas.bovedatactica.dto.MisionEstadoDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.FraseCastigo;
import com.alasmalas.bovedatactica.model.LogEvento;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.enums.EstadoMision;
import com.alasmalas.bovedatactica.repository.FraseCastigoRepository;
import com.alasmalas.bovedatactica.repository.LogEventoRepository;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Arma la "fotografia" completa del contrato (EstadoDTO) que consume el
 * frontend. Es el reemplazo directo de renderAll() en el prototipo HTML,
 * pero calculado del lado del servidor a partir de la base de datos.
 */
@Service
public class EstadoService {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private LogEventoRepository logEventoRepository;

    @Autowired
    private FraseCastigoRepository fraseCastigoRepository;

    @Autowired
    private MisionService misionService;

    @Autowired
    private AdminService adminService;

    public EstadoDTO construir(Contrato contrato) {
        LocalDateTime ahora = LocalDateTime.now();

        EstadoDTO dto = new EstadoDTO();
        dto.setContratoId(contrato.getId());
        dto.setObjetivo(contrato.getObjetivo());
        dto.setMotivo(contrato.getMotivo());
        dto.setCompromiso(contrato.getCompromiso() != null ? contrato.getCompromiso().name() : null);
        dto.setMulta(contrato.getMulta());
        dto.setPlazoMeses(contrato.getPlazoMeses());
        dto.setTolerancia(contrato.getTolerancia() != null ? contrato.getTolerancia().name() : null);
        dto.setImplacable(Boolean.TRUE.equals(contrato.getImplacable()));
        dto.setPausado(Boolean.TRUE.equals(contrato.getPausado()));
        dto.setLiquidez(contrato.getLiquidez());
        dto.setBoveda(contrato.getBoveda());
        dto.setNombreOperativo(contrato.getUsuario() != null ? contrato.getUsuario().getNombreOperativo() : null);
        dto.setContratoFirmado(contrato.getFechaFirma() != null);

        if (contrato.getFechaFirma() != null) {
            dto.setFechaFirma(contrato.getFechaFirma().toString());
            LocalDateTime liberacion = contrato.getFechaFirma().plusMonths(
                    contrato.getPlazoMeses() != null ? contrato.getPlazoMeses() : 12);
            dto.setFechaLiberacion(liberacion.toString());
        }

        List<Mision> misiones = misionRepository.findByContratoId(contrato.getId());
        dto.setMisiones(misiones.stream()
                .sorted(Comparator.comparing(Mision::getHoraInicio))
                .map(m -> mapearMision(m, contrato, ahora))
                .collect(Collectors.toList()));

        List<LogEvento> log = logEventoRepository.findByContratoIdOrderByFechaDesc(contrato.getId());
        dto.setLog(log.stream().map(this::mapearLog).collect(Collectors.toList()));

        List<FraseCastigo> frases = fraseCastigoRepository.findByContratoId(contrato.getId());
        dto.setFrases(frases.stream()
                .map(f -> new FraseDTO(f.getId(), f.getTexto()))
                .collect(Collectors.toList()));

        dto.setStats(adminService.calcularEstadisticas(contrato.getId()));

        return dto;
    }

    private MisionEstadoDTO mapearMision(Mision mision, Contrato contrato, LocalDateTime ahora) {
        MisionEstadoDTO m = new MisionEstadoDTO();
        m.setId(mision.getId());
        m.setNombre(mision.getNombre());
        m.setHoraInicio(mision.getHoraInicio().format(HHMM));
        m.setHoraFin(mision.getHoraFin().format(HHMM));
        m.setOpcional(Boolean.TRUE.equals(mision.getOpcional()));
        m.setValidada(Boolean.TRUE.equals(mision.getValidada()));
        m.setPenalizada(Boolean.TRUE.equals(mision.getPenalizada()));

        EstadoMision estado = misionService.calcularEstado(mision, contrato, ahora);
        m.setEstado(estado.name());

        LocalDateTime inicio = ahora.toLocalDate().atTime(mision.getHoraInicio());
        LocalDateTime fin = ahora.toLocalDate().atTime(mision.getHoraFin());
        int graceMin = Boolean.TRUE.equals(contrato.getImplacable()) ? 0 : contrato.getTolerancia().getMinutosGracia();
        LocalDateTime finGracia = fin.plusMinutes(graceMin);

        long segundos = switch (estado) {
            case PENDIENTE -> java.time.Duration.between(ahora, inicio).getSeconds();
            case ACTIVA -> java.time.Duration.between(ahora, fin).getSeconds();
            case GRACIA -> java.time.Duration.between(ahora, finGracia).getSeconds();
            default -> 0L;
        };
        m.setSegundosObjetivo(Math.max(0, segundos));
        return m;
    }

    private LogEventoDTO mapearLog(LogEvento l) {
        return new LogEventoDTO(l.getId(), l.getFecha().toString(), l.getTexto(), l.getMonto(),
                l.getTipo() != null ? l.getTipo().name() : null);
    }
}
