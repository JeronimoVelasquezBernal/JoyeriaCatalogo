package com.joyeria.controller;

import com.joyeria.model.CarritoItem;
import com.joyeria.model.Producto;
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

import java.util.List;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;
    private final ProductoService productoService;
    private final NotificacionService notificacionService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String verCarrito(Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuario(userDetails);
        List<CarritoItem> items = carritoService.obtenerCarrito(usuario);
        double total = carritoService.calcularTotal(items);

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("notificacionesNoLeidas",
                notificacionService.contarNoLeidas(usuario));
        model.addAttribute("cantidadCarrito",
                carritoService.contarItems(usuario));
        model.addAttribute("usuarioNombre", usuario.getNombre());

        items.forEach(item -> {
            if (productoService.tienePocasUnidades(item.getProducto())) {
                notificacionService.crearNotificacionStockBajo(
                        usuario, item.getProducto());
            }
        });

        return "carrito/carrito";
    }

    @PostMapping("/agregar/{productoId}")
    public String agregar(@PathVariable Long productoId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes) {
        Usuario usuario = getUsuario(userDetails);
        productoService.buscarPorId(productoId).ifPresent(producto -> {
            int enCarrito = carritoService.cantidadEnCarrito(usuario, producto);
            int disponible = producto.getStock() - enCarrito;
            if (cantidad > disponible) {
                redirectAttributes.addFlashAttribute("error",
                        "Solo hay " + disponible + " unidad(es) disponible(s) de \"" +
                        producto.getNombre() + "\"");
            } else {
                carritoService.agregarProducto(usuario, producto, cantidad);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Producto agregado al carrito");
            }
        });
        return "redirect:/productos";
    }

    @PostMapping("/actualizar/{itemId}")
    public String actualizar(@PathVariable Long itemId,
                             @RequestParam int cantidad,
                             RedirectAttributes redirectAttributes) {
        carritoService.buscarItem(itemId).ifPresent(item -> {
            if (cantidad > item.getProducto().getStock()) {
                redirectAttributes.addFlashAttribute("error",
                        "Stock insuficiente. Máximo disponible: " +
                        item.getProducto().getStock());
            } else {
                carritoService.actualizarCantidad(itemId, cantidad);
            }
        });
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar/{itemId}")
    public String eliminar(@PathVariable Long itemId) {
        carritoService.eliminarItem(itemId);
        return "redirect:/carrito";
    }

    private Usuario getUsuario(UserDetails userDetails) {
        return usuarioRepository.findByCorreo(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}