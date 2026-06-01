package com.joyeria.controller;

import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.CarritoService;
import com.joyeria.service.NotificacionService;
import com.joyeria.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String verPerfil(Model model,
                            @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        model.addAttribute("usuario", usuario);
        model.addAttribute("usuarioNombre", usuario.getNombre());
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        return "perfil/perfil";
    }

    @PostMapping("/actualizar")
    public String actualizar(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam String nombre,
                             @RequestParam String telefono,
                             @RequestParam(required = false) String passwordActual,
                             @RequestParam(required = false) String passwordNuevo,
                             RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = getUsuario(userDetails);
            usuarioService.actualizarPerfil(usuario, nombre, telefono,
                    passwordActual, passwordNuevo);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Perfil actualizado correctamente");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    private Usuario getUsuario(UserDetails userDetails) {
        return usuarioRepository.findByCorreo(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
