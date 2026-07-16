package com.joyeria.service;

import com.joyeria.model.Notificacion;
import com.joyeria.model.Pedido;
import com.joyeria.model.Producto;
import com.joyeria.model.Usuario;
import com.joyeria.repository.NotificacionRepository;
import com.joyeria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;

    public void crearNotificacionGlobal(String titulo, String mensaje) {
        List<Usuario> usuarios = usuarioRepository.findAll();
        for (Usuario usuario : usuarios) {
            Notificacion notificacion = Notificacion.builder()
                    .usuario(usuario)
                    .titulo(titulo)
                    .mensaje(mensaje)
                    .tipo("PUBLICIDAD")
                    .leida(false)
                    .build();
            notificacionRepository.save(notificacion);
        }
    }

    public void crearNotificacionPedidoConfirmado(Usuario usuario, Pedido pedido) {
        Notificacion notificacion = Notificacion.builder()
                .usuario(usuario)
                .titulo("¡Pedido confirmado! 🛍️")
                .mensaje("Tu pedido #" + pedido.getId() +
                        " por $" + String.format("%,.0f", pedido.getTotal()) +
                        " ha sido recibido y está siendo procesado.")
                .tipo("PEDIDO")
                .leida(false)
                .build();
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionStockBajo(Usuario usuario, Producto producto) {
        String titulo = "¡Pocas unidades!";
        // Evitar duplicados: no crear si ya existe una notificación no leída para este producto
        if (notificacionRepository.existsByUsuarioAndTituloAndMensajeContainingAndLeidaFalse(usuario, titulo, producto.getNombre())) {
            return;
        }
        Notificacion notificacion = Notificacion.builder()
                .usuario(usuario)
                .titulo(titulo)
                .mensaje("El producto \"" + producto.getNombre() +
                        "\" que tienes en tu carrito tiene pocas unidades disponibles.")
                .tipo("STOCK")
                .leida(false)
                .build();
        notificacionRepository.save(notificacion);
    }

    public List<Notificacion> listarPorUsuario(Usuario usuario) {
        return notificacionRepository.findByUsuarioOrderByFechaCreacionDesc(usuario);
    }

    public List<Notificacion> listarNoLeidas(Usuario usuario) {
        return notificacionRepository.findByUsuarioAndLeidaFalse(usuario);
    }

    public int contarNoLeidas(Usuario usuario) {
        return notificacionRepository.countByUsuarioAndLeidaFalse(usuario);
    }

    public void marcarComoLeida(Long id) {
        notificacionRepository.findById(id).ifPresent(n -> {
            n.setLeida(true);
            notificacionRepository.save(n);
        });
    }

    public void marcarComoLeidaSiPertenece(Long id, Usuario usuario) {
        notificacionRepository.findById(id).ifPresent(n -> {
            if (n.getUsuario().getId().equals(usuario.getId())) {
                n.setLeida(true);
                notificacionRepository.save(n);
            }
        });
    }

    public void marcarTodasComoLeidas(Usuario usuario) {
        List<Notificacion> noLeidas = notificacionRepository
                .findByUsuarioAndLeidaFalse(usuario);
        noLeidas.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(noLeidas);
    }
}