package com.joyeria.repository;

import com.joyeria.model.Notificacion;
import com.joyeria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuarioOrderByFechaCreacionDesc(Usuario usuario);
    List<Notificacion> findByUsuarioAndLeidaFalse(Usuario usuario);
    int countByUsuarioAndLeidaFalse(Usuario usuario);
    boolean existsByUsuarioAndTituloAndMensajeContainingAndLeidaFalse(Usuario usuario, String titulo, String mensajePart);
}