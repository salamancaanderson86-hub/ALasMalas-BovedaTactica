package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.dto.LoginRequestDTO;
import com.alasmalas.bovedatactica.dto.LoginResponseDTO;
import com.alasmalas.bovedatactica.exception.CredencialesInvalidasException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.Usuario;
import com.alasmalas.bovedatactica.repository.ContratoRepository;
import com.alasmalas.bovedatactica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ContratoRepository contratoRepository;

    /**
     * Equivalente a handleLogin() del prototipo HTML: valida usuario/clave y
     * determina el rol. Si las credenciales no coinciden con ningun usuario,
     * lanza CredencialesInvalidasException (equivalente al mensaje
     * "CREDENCIALES INCORRECTAS - REINTENTE").
     *
     * NOTA: la password se compara en texto plano, igual que en el prototipo
     * (los usuarios demo estan quemados). En una app real jamas se guarda ni
     * se compara la clave asi; se usa BCryptPasswordEncoder de Spring Security.
     */
    public LoginResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .filter(u -> u.getPassword().equals(request.getPassword()))
                .orElseThrow(() -> new CredencialesInvalidasException("CREDENCIALES INCORRECTAS - REINTENTE"));

        Optional<Contrato> contrato = contratoRepository.findFirstByOrderByIdAsc();
        boolean existe = contrato.isPresent();
        boolean firmado = contrato.map(c -> c.getFechaFirma() != null).orElse(false);

        return new LoginResponseDTO(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getNombreOperativo(),
                firmado,
                existe
        );
    }
}
