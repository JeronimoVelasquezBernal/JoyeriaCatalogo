package com.joyeria.service;

import com.joyeria.model.TokenRecuperacion;
import com.joyeria.model.Usuario;
import com.joyeria.repository.TokenRecuperacionRepository;
import com.joyeria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecuperacionService {

    private final TokenRecuperacionRepository tokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String generarToken(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException(
                        "No existe una cuenta con ese correo"));

        // Eliminar tokens anteriores del usuario
        tokenRepository.deleteByUsuario(usuario);

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        TokenRecuperacion tokenRecuperacion = TokenRecuperacion.builder()
                .token(token)
                .usuario(usuario)
                .fechaExpiracion(LocalDateTime.now().plusHours(1))
                .usado(false)
                .build();

        tokenRepository.save(tokenRecuperacion);
        return token;
    }

    public Optional<TokenRecuperacion> buscarToken(String token) {
        return tokenRepository.findByToken(token.toUpperCase());
    }

    @Transactional
    public void restablecerPassword(String token, String nuevaPassword) {
        TokenRecuperacion tr = tokenRepository.findByToken(token.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (!tr.estaVigente()) {
            throw new RuntimeException("El token ha expirado o ya fue usado");
        }

        Usuario usuario = tr.getUsuario();
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);

        tr.setUsado(true);
        tokenRepository.save(tr);
    }
}
