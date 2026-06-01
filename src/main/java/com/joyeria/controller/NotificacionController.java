package com.joyeria.controller;

import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.CarritoService;
import com.joyeria.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String listar(Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        model.addAttribute("notificaciones",
                notificacionService.listarPorUsuario(usuario));
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        model.addAttribute("usuarioNombre", usuario.getNombre());
        return "notificaciones/lista";
    }

    @PostMapping("/leer/{id}")
    public String marcarLeida(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        notificacionService.marcarComoLeidaSiPertenece(id, usuario);
        return "redirect:/notificaciones";
    }

    @PostMapping("/leer-todas")
    public String marcarTodasLeidas(
            @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        notificacionService.marcarTodasComoLeidas(usuario);
        return "redirect:/notificaciones";
    }

    private Usuario getUsuario(UserDetails userDetails) {
        return usuarioRepository.findByCorreo(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}