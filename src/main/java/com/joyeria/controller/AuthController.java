package com.joyeria.controller;

import com.joyeria.model.Usuario;
import com.joyeria.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) model.addAttribute("error", "Correo o contraseña incorrectos");
        if (logout != null) model.addAttribute("mensaje", "Sesión cerrada correctamente");
        return "auth/login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute Usuario usuario,
                            BindingResult result,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) return "auth/registro";

        if (usuarioService.existeCorreo(usuario.getCorreo())) {
            model.addAttribute("errorCorreo", "Este correo ya está registrado");
            return "auth/registro";
        }

        if (usuarioService.existeCedula(usuario.getCedula())) {
            model.addAttribute("errorCedula", "Esta cédula ya está registrada");
            return "auth/registro";
        }

        usuarioService.registrar(usuario);
        redirectAttributes.addFlashAttribute("mensaje",
                "Registro exitoso. Ya puedes iniciar sesión.");
        return "redirect:/auth/login";
    }
}