package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.FraseCastigo;
import com.alasmalas.bovedatactica.repository.FraseCastigoRepository;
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
class FraseCastigoServiceTest {

    @Mock FraseCastigoRepository fraseCastigoRepository;
    @InjectMocks FraseCastigoService fraseService;

    @Test
    void siembraTodasLasFrasesPorDefecto() {
        Contrato contrato = new Contrato();

        fraseService.sembrarFrasesDefault(contrato);

        verify(fraseCastigoRepository, times(FraseCastigoService.FRASES_DEFAULT.size())).save(any(FraseCastigo.class));
    }

    @Test
    void agregarFraseRecortaTextoYRechazaVacio() {
        Contrato contrato = new Contrato();

        fraseService.agregarFrase(contrato, "  Mantener el compromiso  ");
        ArgumentCaptor<FraseCastigo> captor = ArgumentCaptor.forClass(FraseCastigo.class);
        verify(fraseCastigoRepository).save(captor.capture());
        assertThat(captor.getValue().getTexto()).isEqualTo("Mantener el compromiso");

        assertThatThrownBy(() -> fraseService.agregarFrase(contrato, "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void quitarFraseImpideDejarLaListaVacia() {
        Contrato contrato = new Contrato();
        contrato.setId(5L);
        FraseCastigo frase = new FraseCastigo(contrato, "Unica");
        when(fraseCastigoRepository.findById(2L)).thenReturn(Optional.of(frase));
        when(fraseCastigoRepository.findByContratoId(5L)).thenReturn(List.of(frase));

        assertThatThrownBy(() -> fraseService.quitarFrase(2L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Debe quedar al menos una frase de castigo");
        verify(fraseCastigoRepository, never()).delete(any());
    }
}
