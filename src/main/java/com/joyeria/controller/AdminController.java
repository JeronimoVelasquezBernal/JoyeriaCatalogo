package com.joyeria.controller;

import com.joyeria.model.Categoria;
import com.joyeria.model.Producto;
import com.joyeria.repository.UsuarioRepository;
import com.joyeria.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String dashboard(Model model,
                            @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("totalProductos",
                productoService.listarTodos().size());
        model.addAttribute("totalUsuarios",
                usuarioService.listarTodos().size());
        model.addAttribute("productosBajoStock",
                productoService.listarConPocasUnidades().size());

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre",
                                usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
        return "admin/dashboard";
    }

    @GetMapping("/productos")
    public String productos(Model model,
                            @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("producto", new Producto());

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre",
                                usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
        return "admin/productos";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam("imagen") MultipartFile imagen,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (!imagen.isEmpty()) {
                String nombreArchivo = System.currentTimeMillis()
                        + "_" + imagen.getOriginalFilename();
                Path ruta = Paths.get(
                        "src/main/resources/static/images/productos/");
                Files.createDirectories(ruta);
                Files.copy(imagen.getInputStream(),
                        ruta.resolve(nombreArchivo),
                        StandardCopyOption.REPLACE_EXISTING);
                producto.setImagenUrl("/images/productos/" + nombreArchivo);
            }
            productoService.guardar(producto);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Producto guardado correctamente");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al guardar la imagen");
        }
        return "redirect:/admin/productos";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable Long id, Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        productoService.buscarPorId(id).ifPresent(producto ->
                model.addAttribute("productoEditar", producto));
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("producto", new Producto());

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
        return "admin/productos";
    }

    @PostMapping("/productos/actualizar")
    public String actualizarProducto(@ModelAttribute Producto producto,
                                     @RequestParam("imagen") MultipartFile imagen,
                                     RedirectAttributes redirectAttributes) {
        try {
            if (!imagen.isEmpty()) {
                String nombreArchivo = System.currentTimeMillis()
                        + "_" + imagen.getOriginalFilename();
                Path ruta = Paths.get(
                        "src/main/resources/static/images/productos/");
                Files.createDirectories(ruta);
                Files.copy(imagen.getInputStream(),
                        ruta.resolve(nombreArchivo),
                        StandardCopyOption.REPLACE_EXISTING);
                producto.setImagenUrl("/images/productos/" + nombreArchivo);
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
                    "Error al actualizar la imagen");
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
    public String usuarios(Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("usuarios", usuarioService.listarTodos());

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre",
                                usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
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
    public String notificaciones(Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("titulo", "");
        model.addAttribute("mensaje", "");

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre",
                                usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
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

    @GetMapping("/categorias")
    public String categorias(Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("categoria", new Categoria());

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> {
                        model.addAttribute("usuarioNombre",
                                usuario.getNombre());
                        model.addAttribute("notificacionesNoLeidas",
                                notificacionService.contarNoLeidas(usuario));
                        model.addAttribute("cantidadCarrito",
                                carritoService.contarItems(usuario));
                    });
        }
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