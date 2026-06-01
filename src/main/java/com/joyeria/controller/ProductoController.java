package com.joyeria.controller;

import com.joyeria.model.Categoria;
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

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final FavoritoService favoritoService;
    private final NotificacionService notificacionService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String listar(@RequestParam(required = false) String buscar,
                         @RequestParam(required = false) Long categoriaId,
                         @RequestParam(required = false) String subtipo,
                         Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {

        List<Producto> productos;

        if (buscar != null && !buscar.isEmpty()) {
            productos = productoService.buscarPorNombre(buscar);
        } else if (subtipo != null && !subtipo.isEmpty() && categoriaId != null) {
            Optional<Categoria> cat = categoriaService.buscarPorId(categoriaId);
            productos = cat.map(c -> productoService.listarPorCategoriaYSubtipo(c, subtipo))
                    .orElse(productoService.listarActivos());
        } else if (subtipo != null && !subtipo.isEmpty()) {
            productos = productoService.listarPorSubtipo(subtipo);
        } else if (categoriaId != null) {
            Optional<Categoria> cat = categoriaService.buscarPorId(categoriaId);
            productos = cat.map(productoService::listarPorCategoria)
                    .orElse(productoService.listarActivos());
        } else {
            productos = productoService.listarActivos();
        }

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("buscar", buscar);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("subtipo", subtipo);

        agregarDatosUsuario(model, userDetails);
        return "productos/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model,
                          @AuthenticationPrincipal UserDetails userDetails) {
        productoService.buscarPorId(id).ifPresent(producto -> {
            model.addAttribute("producto", producto);
            model.addAttribute("pocasUnidades",
                    productoService.tienePocasUnidades(producto));

            if (userDetails != null) {
                usuarioRepository.findByCorreo(userDetails.getUsername())
                        .ifPresent(usuario -> model.addAttribute("esFavorito",
                                favoritoService.esFavorito(usuario, producto)));
            }
        });

        agregarDatosUsuario(model, userDetails);
        return "productos/detalle";
    }

    private void agregarDatosUsuario(Model model, UserDetails userDetails) {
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
    }
}