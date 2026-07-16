package com.joyeria.controller;

import com.joyeria.model.Pedido;
import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final PagoService pagoService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping("/checkout")
    public String checkout(Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        model.addAttribute("usuario", usuario);
        model.addAttribute("items", carritoService.obtenerCarrito(usuario));
        model.addAttribute("total", carritoService.calcularTotal(
                carritoService.obtenerCarrito(usuario)));
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        model.addAttribute("usuarioNombre", usuario.getNombre());
        return "pedidos/checkout";
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam String direccion,
                            @RequestParam String ciudad,
                            @RequestParam(required = false) String notaVendedor,
                            @RequestParam String nombreTitular,
                            @RequestParam String numeroTarjeta,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        try {
            Usuario usuario = getUsuario(userDetails);
            Pedido pedido = pedidoService.crearPedido(
                    usuario, direccion, ciudad, notaVendedor);

            String ultimos4 = numeroTarjeta.length() >= 4
                    ? numeroTarjeta.substring(numeroTarjeta.length() - 4)
                    : "0000";

            pagoService.simularPago(pedido, nombreTitular, ultimos4);
            notificacionService.crearNotificacionPedidoConfirmado(usuario, pedido);

            model.addAttribute("pedido", pedido);
            model.addAttribute("notificacionesNoLeidas",
                    notificacionService.contarNoLeidas(usuario));
            model.addAttribute("cantidadCarrito", 0);
            model.addAttribute("usuarioNombre", usuario.getNombre());
            return "pedidos/confirmacion";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito";
        }
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        model.addAttribute("pedidos", pedidoService.listarPorUsuario(usuario));
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        model.addAttribute("usuarioNombre", usuario.getNombre());
        return "pedidos/mis-pedidos";
    }

    private Usuario getUsuario(UserDetails userDetails) {
        return usuarioRepository.findByCorreo(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}