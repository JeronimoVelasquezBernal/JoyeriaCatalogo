package com.joyeria.controller;

import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class InicioController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final SliderService sliderService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping({"/", "/inicio"})
    public String inicio(Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("productos", productoService.listarActivos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("slides", sliderService.listarActivos());

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                        model.addAttribute("usuarioNombre", usuario.getNombre());
                    });
        }
        return "inicio";
    }
}