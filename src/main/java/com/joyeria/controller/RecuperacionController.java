package com.joyeria.controller;

import com.joyeria.service.RecuperacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth/recuperar")
@RequiredArgsConstructor
public class RecuperacionController {

    private final RecuperacionService recuperacionService;

    @GetMapping
    public String formularioCorreo() {
        return "auth/recuperar-correo";
    }

    @PostMapping
    public String solicitarToken(@RequestParam String correo,
                                  Model model) {
        try {
            String token = recuperacionService.generarToken(correo);
            model.addAttribute("token", token);
            model.addAttribute("correo", correo);
            return "auth/recuperar-token";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/recuperar-correo";
        }
    }

    @GetMapping("/nueva-password")
    public String formularioNuevaPassword(@RequestParam(required = false) String token,
                                           Model model) {
        model.addAttribute("token", token);
        return "auth/recuperar-nueva-password";
    }

    @PostMapping("/nueva-password")
    public String restablecerPassword(@RequestParam String token,
                                       @RequestParam String password,
                                       @RequestParam String confirmar,
                                       RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmar)) {
            redirectAttributes.addFlashAttribute("error",
                    "Las contraseñas no coinciden");
            redirectAttributes.addFlashAttribute("token", token);
            return "redirect:/auth/recuperar/nueva-password";
        }
        try {
            recuperacionService.restablecerPassword(token, password);
            redirectAttributes.addFlashAttribute("mensaje",
                    "¡Contraseña actualizada! Ya puedes iniciar sesión.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("token", token);
            return "redirect:/auth/recuperar/nueva-password";
        }
    }
}
