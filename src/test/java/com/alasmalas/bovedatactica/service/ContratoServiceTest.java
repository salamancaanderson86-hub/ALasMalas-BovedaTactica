package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.ContratoRequestDTO;
import com.alasmalas.bovedatactica.dto.MisionRequestDTO;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Mision;
import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Rol;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.MisionRepository;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratoServiceTest {

    @Mock ContratoRepository contratoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock MisionRepository misionRepository;
    @Mock FraseCastigoService fraseCastigoService;
    @Mock LogService logService;
    @InjectMocks ContratoService contratoService;

    @Test
    void crearContratoAplicaValoresPorDefectoYGuardaMision() {
        Usuario usuario = new Usuario("operativo", "clave", Rol.USUARIO);
        usuario.setId(10L);
        ContratoRequestDTO request = new ContratoRequestDTO();
        request.setObjetivo("  Ahorrar  ");
        request.setMisiones(List.of(mision("  Leer  ", "08:00", "09:00")));
        when(usuarioRepository.findByRol(Rol.USUARIO)).thenReturn(Optional.of(usuario));
        when(contratoRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());
        when(contratoRepository.save(any(Contrato.class))).thenAnswer(invocation -> {
            Contrato contrato = invocation.getArgument(0);
            contrato.setId(4L);
            return contrato;
        });
        when(misionRepository.findByContratoId(4L)).thenReturn(List.of());

        Contrato contrato = contratoService.crearOFirmarContrato(request);

        assertThat(contrato.getObjetivo()).isEqualTo("Ahorrar");
        assertThat(contrato.getCompromiso()).isNotNull();
        assertThat(contrato.getLiquidez()).isEqualTo(1000000.0);
        assertThat(contrato.getBoveda()).isZero();
        verify(fraseCastigoService).sembrarFrasesDefault(contrato);
        ArgumentCaptor<Mision> misionCaptor = ArgumentCaptor.forClass(Mision.class);
        verify(misionRepository).save(misionCaptor.capture());
        assertThat(misionCaptor.getValue().getNombre()).isEqualTo("Leer");
        assertThat(misionCaptor.getValue().getHoraInicio().toString()).isEqualTo("08:00");
    }

    @Test
    void editarContratoConListaVaciaNoReemplazaMisiones() {
        Contrato contrato = new Contrato();
        contrato.setId(4L);
        ContratoRequestDTO request = new ContratoRequestDTO();
        request.setObjetivo("Nuevo objetivo");
        request.setMisiones(List.of());
        when(contratoRepository.findById(4L)).thenReturn(Optional.of(contrato));
        when(contratoRepository.save(contrato)).thenReturn(contrato);

        Contrato resultado = contratoService.editarContrato(4L, request);

        assertThat(resultado.getObjetivo()).isEqualTo("Nuevo objetivo");
        verify(misionRepository, never()).deleteAll(any());
        verify(logService).registrar(contrato, "Contrato editado por el administrador", null,
                com.alasmalas.bovedatactica.model.enums.TipoLog.INFO);
    }

    @Test
    void liberarBovedaDevuelveFondosALiquidez() {
        Contrato contrato = new Contrato();
        contrato.setId(4L);
        contrato.setLiquidez(100.0);
        contrato.setBoveda(50.0);
        when(contratoRepository.findById(4L)).thenReturn(Optional.of(contrato));
        when(contratoRepository.save(contrato)).thenReturn(contrato);

        contratoService.liberarBovedaAnticipada(4L);

        assertThat(contrato.getLiquidez()).isEqualTo(150.0);
        assertThat(contrato.getBoveda()).isZero();
        verify(logService).registrar(contrato, "(Admin) Liberacion anticipada de la boveda", 50.0,
                com.alasmalas.bovedatactica.model.enums.TipoLog.SUCCESS);
    }

    @Test
    void crearContratoRechazaListaDeMisionesVacia() {
        Usuario usuario = new Usuario("operativo", "clave", Rol.USUARIO);
        usuario.setId(10L);
        ContratoRequestDTO request = new ContratoRequestDTO();
        request.setMisiones(List.of());
        when(usuarioRepository.findByRol(Rol.USUARIO)).thenReturn(Optional.of(usuario));
        when(contratoRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());
        when(contratoRepository.save(any(Contrato.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThatThrownBy(() -> contratoService.crearOFirmarContrato(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Debes definir al menos una mision");
    }

    private MisionRequestDTO mision(String nombre, String inicio, String fin) {
        MisionRequestDTO dto = new MisionRequestDTO();
        dto.setNombre(nombre);
        dto.setHoraInicio(inicio);
        dto.setHoraFin(fin);
        return dto;
    }
}
