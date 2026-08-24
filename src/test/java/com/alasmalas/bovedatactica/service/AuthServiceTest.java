package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.LoginRequestDTO;
import com.alasmalas.bovedatactica.exception.CredencialesInvalidasException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.model.enums.Rol;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock ContratoRepository contratoRepository;
    @InjectMocks AuthService authService;

    @Test
    void loginDevuelveRolYEstadoDeContratoFirmado() {
        Usuario usuario = new Usuario("operativo", "secreto", Rol.USUARIO);
        usuario.setId(8L);
        usuario.setNombreOperativo("Agente");
        Contrato contrato = new Contrato();
        contrato.setFechaFirma(LocalDateTime.now());
        when(usuarioRepository.findByUsername("operativo")).thenReturn(Optional.of(usuario));
        when(contratoRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(contrato));
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("operativo");
        request.setPassword("secreto");

        var response = authService.login(request);

        assertThat(response.getUsuarioId()).isEqualTo(8L);
        assertThat(response.getRol()).isEqualTo("USUARIO");
        assertThat(response.isContratoFirmado()).isTrue();
        assertThat(response.isContratoExiste()).isTrue();
    }

    @Test
    void loginRechazaCredencialesInvalidas() {
        when(usuarioRepository.findByUsername("operativo")).thenReturn(Optional.empty());
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("operativo");
        request.setPassword("incorrecta");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("CREDENCIALES INCORRECTAS - REINTENTE");
    }
}
