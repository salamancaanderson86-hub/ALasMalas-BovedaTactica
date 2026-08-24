package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.ContratoRequestDTO;
import com.alasmalas.bovedatactica.dto.MisionRequestDTO;
import com.alasmalas.bovedatactica.exception.RecursoNoEncontradoException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Compromiso;
import com.alasmalas.bovedatactica.model.enums.Rol;
import com.alasmalas.bovedatactica.model.enums.TipoLog;
import com.alasmalas.bovedatactica.model.enums.Tolerancia;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ContratoService {

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private FraseCastigoService fraseCastigoService;

    @Autowired
    private LogService logService;

    /**
     * Recupera el (unico) contrato del sistema, si ya existe.
     */
    public java.util.Optional<Contrato> obtenerContratoActivo() {
        return contratoRepository.findFirstByOrderByIdAsc();
    }

    public Contrato obtenerContratoOFallar(Long contratoId) {
        return contratoRepository.findById(contratoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el contrato con id " + contratoId));
    }

    /**
     * Equivalente al wizard de onboarding (pasos 1 a 4) + firmarContrato():
     * crea el contrato la primera vez, o lo vuelve a firmar despues de un
     * reiniciarContrato() (misma fila, se resetea liquidez/boveda y se
     * marca fechaFirma = ahora).
     */
    @Transactional
    public Contrato crearOFirmarContrato(ContratoRequestDTO dto) {
        Usuario operativo = usuarioRepository.findByRol(Rol.USUARIO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario operativo"));

        Contrato contrato = contratoRepository.findByUsuarioId(operativo.getId()).orElse(null);
        boolean esNuevo = contrato == null;
        if (esNuevo) {
            contrato = new Contrato();
            contrato.setUsuario(operativo);
        }

        aplicarCamposBasicos(contrato, dto);
        contrato.setImplacable(false);
        contrato.setPausado(false);
        contrato.setLiquidez(1000000.0);
        contrato.setBoveda(0.0);
        contrato.setFechaFirma(LocalDateTime.now());

        contrato = contratoRepository.save(contrato);
        reemplazarMisiones(contrato, dto.getMisiones());

        if (esNuevo) {
            fraseCastigoService.sembrarFrasesDefault(contrato);
        }

        logService.registrar(contrato, "Contrato de coaccion firmado por el administrador", null, TipoLog.INFO);
        return contrato;
    }

    /**
     * Equivalente a guardarEdicion() del modal "Editar contrato": no toca
     * liquidez/boveda/fechaFirma, pero si permite cambiar objetivo, multa,
     * plazo, tolerancia, el modo implacable y la lista de misiones.
     */
    @Transactional
    public Contrato editarContrato(Long contratoId, ContratoRequestDTO dto) {
        Contrato contrato = obtenerContratoOFallar(contratoId);
        aplicarCamposBasicos(contrato, dto);
        if (dto.getImplacable() != null) {
            contrato.setImplacable(dto.getImplacable());
        }
        contrato = contratoRepository.save(contrato);
        if (dto.getMisiones() != null && !dto.getMisiones().isEmpty()) {
            reemplazarMisiones(contrato, dto.getMisiones());
        }
        logService.registrar(contrato, "Contrato editado por el administrador", null, TipoLog.INFO);
        return contrato;
    }

    /**
     * Equivalente a liberarBovedaAnticipada(): mueve todo lo bloqueado en la
     * boveda de vuelta a la liquidez y reinicia el conteo del plazo.
     */
    @Transactional
    public Contrato liberarBovedaAnticipada(Long contratoId) {
        Contrato contrato = obtenerContratoOFallar(contratoId);
        if (contrato.getBoveda() <= 0) {
            logService.registrar(contrato, "(Admin) Intento de liberacion anticipada sin fondos en la boveda", null, TipoLog.INFO);
            return contrato;
        }
        double monto = contrato.getBoveda();
        contrato.setLiquidez(contrato.getLiquidez() + monto);
        contrato.setBoveda(0.0);
        contrato.setFechaFirma(LocalDateTime.now());
        contrato = contratoRepository.save(contrato);
        logService.registrar(contrato, "(Admin) Liberacion anticipada de la boveda", monto, TipoLog.SUCCESS);
        return contrato;
    }

    /**
     * Equivalente a reiniciarContrato() (zona de peligro admin): borra el
     * historial, resetea fondos y deja el contrato "sin firmar" para que el
     * frontend vuelva a mostrar el onboarding (misma logica de goToOnboarding()).
     */
    @Transactional
    public void reiniciarContrato(Long contratoId) {
        Contrato contrato = obtenerContratoOFallar(contratoId);
        contrato.setFechaFirma(null);
        contrato.setLiquidez(1000000.0);
        contrato.setBoveda(0.0);
        contrato.setPausado(false);
        contratoRepository.save(contrato);

        for (Mision mision : misionRepository.findByContratoId(contrato.getId())) {
            mision.setValidada(false);
            mision.setPenalizada(false);
            misionRepository.save(mision);
        }
    }

    // ------------------------------------------------------------------

    private void aplicarCamposBasicos(Contrato contrato, ContratoRequestDTO dto) {
        if (dto.getObjetivo() != null && !dto.getObjetivo().isBlank()) {
            contrato.setObjetivo(dto.getObjetivo().trim());
        } else if (contrato.getObjetivo() == null) {
            contrato.setObjetivo("Meta sin nombre");
        }
        contrato.setMotivo(dto.getMotivo() != null ? dto.getMotivo().trim() : contrato.getMotivo());

        if (dto.getCompromiso() != null) {
            contrato.setCompromiso(Compromiso.valueOf(dto.getCompromiso().toUpperCase()));
        } else if (contrato.getCompromiso() == null) {
            contrato.setCompromiso(Compromiso.TOTAL);
        }

        if (dto.getMulta() != null && dto.getMulta() > 0) {
            contrato.setMulta(dto.getMulta());
        } else if (contrato.getMulta() == null) {
            contrato.setMulta(50000.0);
        }

        if (dto.getPlazoMeses() != null && dto.getPlazoMeses() > 0) {
            contrato.setPlazoMeses(dto.getPlazoMeses());
        } else if (contrato.getPlazoMeses() == null) {
            contrato.setPlazoMeses(12);
        }

        if (dto.getTolerancia() != null) {
            contrato.setTolerancia(Tolerancia.valueOf(dto.getTolerancia().toUpperCase()));
        } else if (contrato.getTolerancia() == null) {
            contrato.setTolerancia(Tolerancia.MEDIO);
        }
    }

    private void reemplazarMisiones(Contrato contrato, List<MisionRequestDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new IllegalArgumentException("Debes definir al menos una mision");
        }
        misionRepository.deleteAll(misionRepository.findByContratoId(contrato.getId()));

        for (MisionRequestDTO m : dtos) {
            Mision mision = new Mision();
            mision.setContrato(contrato);
            mision.setNombre(m.getNombre() == null || m.getNombre().isBlank() ? "MISION" : m.getNombre().trim());
            mision.setHoraInicio(LocalTime.parse(m.getHoraInicio()));
            mision.setHoraFin(LocalTime.parse(m.getHoraFin()));
            mision.setOpcional(m.isOpcional());
            mision.setValidada(false);
            mision.setPenalizada(false);
            misionRepository.save(mision);
        }
    }
}
