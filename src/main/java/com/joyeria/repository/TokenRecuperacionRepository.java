package com.joyeria.repository;

import com.joyeria.model.TokenRecuperacion;
import com.joyeria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {
    Optional<TokenRecuperacion> findByToken(String token);
    void deleteByUsuario(Usuario usuario);
}
