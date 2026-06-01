package com.joyeria.controller;

import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final ProductoService productoService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String listar(Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        model.addAttribute("favoritos",
                favoritoService.listarFavoritos(usuario));
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        model.addAttribute("usuarioNombre", usuario.getNombre());
        return "favoritos/lista";
    }

    @PostMapping("/toggle/{productoId}")
    public String toggle(@PathVariable Long productoId,
                         @AuthenticationPrincipal UserDetails userDetails,
                         @RequestHeader(value = "Referer",
                                 defaultValue = "/productos") String referer) {
        Usuario usuario = getUsuario(userDetails);
        productoService.buscarPorId(productoId)
                .ifPresent(p -> favoritoService.toggleFavorito(usuario, p));
        return "redirect:" + referer;
    }

    private Usuario getUsuario(UserDetails userDetails) {
        return usuarioRepository.findByCorreo(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}