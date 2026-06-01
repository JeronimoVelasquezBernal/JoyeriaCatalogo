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

import org.springframework.data.domain.Page;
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
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {

        Page<Producto> paginaProductos;

        if (buscar != null && !buscar.isEmpty()) {
            paginaProductos = productoService.buscarPorNombrePaginado(buscar, pagina);
        } else if (subtipo != null && !subtipo.isEmpty() && categoriaId != null) {
            Optional<Categoria> cat = categoriaService.buscarPorId(categoriaId);
            paginaProductos = cat.map(c -> productoService
                    .listarPorCategoriaYSubtipoPaginado(c, subtipo, pagina))
                    .orElse(productoService.listarActivosPaginado(pagina));
        } else if (subtipo != null && !subtipo.isEmpty()) {
            paginaProductos = productoService.listarPorSubtipoPaginado(subtipo, pagina);
        } else if (categoriaId != null) {
            Optional<Categoria> cat = categoriaService.buscarPorId(categoriaId);
            paginaProductos = cat.map(c -> productoService
                    .listarPorCategoriaPaginado(c, pagina))
                    .orElse(productoService.listarActivosPaginado(pagina));
        } else {
            paginaProductos = productoService.listarActivosPaginado(pagina);
        }

        model.addAttribute("productos", paginaProductos.getContent());
        model.addAttribute("paginaActual", pagina);
        model.addAttribute("totalPaginas", paginaProductos.getTotalPages());
        model.addAttribute("totalElementos", paginaProductos.getTotalElements());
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
        Producto producto = productoService.buscarPorId(id).orElse(null);
        if (producto == null || !producto.isActivo()) {
            return "redirect:/productos";
        }

        model.addAttribute("producto", producto);
        model.addAttribute("pocasUnidades",
                productoService.tienePocasUnidades(producto));

        if (userDetails != null) {
            usuarioRepository.findByCorreo(userDetails.getUsername())
                    .ifPresent(usuario -> model.addAttribute("esFavorito",
                            favoritoService.esFavorito(usuario, producto)));
        }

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