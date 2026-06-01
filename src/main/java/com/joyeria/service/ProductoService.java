package com.joyeria.service;

import com.joyeria.model.Categoria;
import com.joyeria.model.Producto;
import com.joyeria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private static final int STOCK_MINIMO = 5;

    public List<Producto> listarActivos() {
        return productoRepository.findByActivoTrue();
    }

    private static final int TAMANIO_PAGINA = 12;

    public Page<Producto> listarActivosPaginado(int pagina) {
        Pageable pageable = PageRequest.of(pagina, TAMANIO_PAGINA);
        return productoRepository.findByActivoTrue(pageable);
    }

    public Page<Producto> buscarPorNombrePaginado(String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina, TAMANIO_PAGINA);
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre, pageable);
    }

    public Page<Producto> listarPorCategoriaPaginado(Categoria categoria, int pagina) {
        Pageable pageable = PageRequest.of(pagina, TAMANIO_PAGINA);
        return productoRepository.findByCategoriaAndActivoTrue(categoria, pageable);
    }

    public Page<Producto> listarPorSubtipoPaginado(String subtipo, int pagina) {
        Pageable pageable = PageRequest.of(pagina, TAMANIO_PAGINA);
        return productoRepository.findBySubtipoAndActivoTrue(subtipo, pageable);
    }

    public Page<Producto> listarPorCategoriaYSubtipoPaginado(Categoria categoria,
                                                              String subtipo, int pagina) {
        Pageable pageable = PageRequest.of(pagina, TAMANIO_PAGINA);
        return productoRepository.findByCategoriaAndSubtipoAndActivoTrue(categoria, subtipo, pageable);
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> listarPorCategoria(Categoria categoria) {
        return productoRepository.findByCategoriaAndActivoTrue(categoria);
    }

    public List<Producto> listarPorSubtipo(String subtipo) {
        return productoRepository.findBySubtipoAndActivoTrue(subtipo);
    }

    public List<Producto> listarPorCategoriaYSubtipo(Categoria categoria, String subtipo) {
        return productoRepository.findByCategoriaAndSubtipoAndActivoTrue(categoria, subtipo);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        productoRepository.findById(id).ifPresent(p -> {
            p.setActivo(false);
            productoRepository.save(p);
        });
    }

    public boolean tienePocasUnidades(Producto producto) {
        return producto.getStock() <= STOCK_MINIMO;
    }

    public List<Producto> listarConPocasUnidades() {
        return productoRepository.findByStockLessThanEqualAndActivoTrue(STOCK_MINIMO);
    }
}