package com.joyeria.controller;

import com.joyeria.model.Categoria;
import com.joyeria.model.Producto;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.*;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final FinanzasService finanzasService;
    private final ImagenService imagenService;
    private final SliderService sliderService;
    private final UsuarioRepository usuarioRepository;

    @ModelAttribute
    public void agregarDatosNavbar(Model model,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre", usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalProductos",
                productoService.listarTodos().size());
        model.addAttribute("totalUsuarios",
                usuarioService.listarTodos().size());
        model.addAttribute("productosBajoStock",
                productoService.listarConPocasUnidades().size());

        List<com.joyeria.model.Pedido> todosPedidos = pedidoService.listarTodos();
        model.addAttribute("totalPedidos", todosPedidos.size());
        double ingresoTotal = todosPedidos.stream()
                .mapToDouble(com.joyeria.model.Pedido::getTotal).sum();
        model.addAttribute("ingresoTotal", ingresoTotal);
        model.addAttribute("pedidosRecientes",
                todosPedidos.stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/productos")
    public String productos(Model model) {
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("producto", new Producto());
        return "admin/productos";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam("imagen") MultipartFile imagen,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (!imagen.isEmpty()) {
                producto.setImagenUrl(imagenService.guardar(imagen));
            }
            productoService.guardar(producto);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Producto guardado correctamente");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al guardar la imagen: " + e.getMessage());
        }
        return "redirect:/admin/productos";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable Long id, Model model) {
        productoService.buscarPorId(id).ifPresent(producto ->
                model.addAttribute("productoEditar", producto));
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("producto", new Producto());
        return "admin/productos";
    }

    @PostMapping("/productos/actualizar")
    public String actualizarProducto(@ModelAttribute Producto producto,
                                     @RequestParam("imagen") MultipartFile imagen,
                                     RedirectAttributes redirectAttributes) {
        try {
            if (!imagen.isEmpty()) {
                // Eliminar imagen anterior si estaba en uploads
                productoService.buscarPorId(producto.getId())
                        .ifPresent(p -> imagenService.eliminar(p.getImagenUrl()));
                producto.setImagenUrl(imagenService.guardar(imagen));
            } else {
                productoService.buscarPorId(producto.getId())
                        .ifPresent(p -> producto.setImagenUrl(p.getImagenUrl()));
            }
            producto.setActivo(true);
            productoService.guardar(producto);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Producto actualizado correctamente");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al actualizar la imagen: " + e.getMessage());
        }
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        productoService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje",
                "Producto desactivado correctamente");
        return "redirect:/admin/productos";
    }

    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/estado/{id}")
    public String cambiarEstado(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        usuarioService.cambiarEstado(id);
        redirectAttributes.addFlashAttribute("mensaje",
                "Estado del usuario actualizado");
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "");
        model.addAttribute("mensaje", "");
        return "admin/notificaciones";
    }

    @PostMapping("/notificaciones/enviar")
    public String enviarNotificacion(@RequestParam String titulo,
                                     @RequestParam String mensaje,
                                     RedirectAttributes redirectAttributes) {
        notificacionService.crearNotificacionGlobal(titulo, mensaje);
        redirectAttributes.addFlashAttribute("mensaje",
                "Notificación enviada a todos los usuarios");
        return "redirect:/admin/notificaciones";
    }

    @GetMapping("/finanzas")
    public String finanzas(@RequestParam(required = false) String periodo,
                           @RequestParam(required = false) String desde,
                           @RequestParam(required = false) String hasta,
                           Model model) {
        if (periodo == null) periodo = "mes";

        FinanzasService.ResumenFinanciero resumen;
        LocalDateTime desdeDate, hastaDate;

        switch (periodo) {
            case "hoy" -> {
                resumen = finanzasService.calcularHoy();
                desdeDate = java.time.LocalDate.now().atStartOfDay();
                hastaDate = desdeDate.plusDays(1).minusSeconds(1);
            }
            case "semana" -> {
                resumen = finanzasService.calcularEstaSemana();
                hastaDate = java.time.LocalDateTime.now();
                desdeDate = hastaDate.minusDays(7);
            }
            case "anio" -> {
                resumen = finanzasService.calcularEsteAnio();
                desdeDate = java.time.LocalDate.now().withDayOfYear(1).atStartOfDay();
                hastaDate = java.time.LocalDateTime.now();
            }
            case "total" -> {
                resumen = finanzasService.calcularTotal();
                desdeDate = java.time.LocalDateTime.of(2000, 1, 1, 0, 0);
                hastaDate = java.time.LocalDateTime.now();
            }
            case "personalizado" -> {
                try {
                    desdeDate = (desde != null && !desde.isEmpty())
                            ? java.time.LocalDate.parse(desde).atStartOfDay()
                            : java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay();
                    hastaDate = (hasta != null && !hasta.isEmpty())
                            ? java.time.LocalDate.parse(hasta).atTime(23, 59, 59)
                            : java.time.LocalDateTime.now();
                } catch (Exception e) {
                    desdeDate = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay();
                    hastaDate = java.time.LocalDateTime.now();
                }
                resumen = finanzasService.calcular(desdeDate, hastaDate);
            }
            default -> {
                resumen = finanzasService.calcularEsteMes();
                desdeDate = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay();
                hastaDate = java.time.LocalDateTime.now();
            }
        }

        model.addAttribute("resumen", resumen);
        model.addAttribute("periodo", periodo);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "admin/finanzas";
    }

    @GetMapping("/pedidos")
    public String pedidos(Model model) {
        model.addAttribute("pedidos", pedidoService.listarTodos());
        return "admin/pedidos";
    }

    @PostMapping("/pedidos/estado/{id}")
    public String cambiarEstadoPedido(@PathVariable Long id,
                                      @RequestParam String estado,
                                      RedirectAttributes redirectAttributes) {
        pedidoService.actualizarEstado(id, estado);
        redirectAttributes.addFlashAttribute("mensaje",
                "Estado del pedido #" + id + " actualizado a " + estado);
        return "redirect:/admin/pedidos";
    }

    @GetMapping("/slider")
    public String slider(Model model) {
        model.addAttribute("slides", sliderService.listarTodos());
        model.addAttribute("slide", new com.joyeria.model.SliderImagen());
        return "admin/slider";
    }

    @PostMapping("/slider/guardar")
    public String guardarSlide(@ModelAttribute com.joyeria.model.SliderImagen slide,
                               @RequestParam("imagen") MultipartFile imagen,
                               RedirectAttributes redirectAttributes) {
        try {
            if (!imagen.isEmpty()) {
                slide.setImagenUrl(imagenService.guardar(imagen));
            }
            sliderService.guardar(slide);
            redirectAttributes.addFlashAttribute("mensaje", "Slide guardado correctamente");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar la imagen");
        }
        return "redirect:/admin/slider";
    }

    @PostMapping("/slider/eliminar/{id}")
    public String eliminarSlide(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        sliderService.buscarPorId(id).ifPresent(s -> imagenService.eliminar(s.getImagenUrl()));
        sliderService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Slide eliminado");
        return "redirect:/admin/slider";
    }

    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("categoria", new Categoria());
        return "admin/categorias";
    }

    @PostMapping("/categorias/guardar")
    public String guardarCategoria(@ModelAttribute Categoria categoria,
                                   RedirectAttributes redirectAttributes) {
        categoriaService.guardar(categoria);
        redirectAttributes.addFlashAttribute("mensaje",
                "Categoría guardada correctamente");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id,
                                    RedirectAttributes redirectAttributes) {
        categoriaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje",
                "Categoría eliminada correctamente");
        return "redirect:/admin/categorias";
    }
}