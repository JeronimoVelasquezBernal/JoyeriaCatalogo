package com.joyeria.service;

import com.joyeria.model.CarritoItem;
import com.joyeria.model.Producto;
import com.joyeria.model.Usuario;
import com.joyeria.repository.CarritoItemRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoItemRepository carritoItemRepository;

    public List<CarritoItem> obtenerCarrito(Usuario usuario) {
        return carritoItemRepository.findByUsuario(usuario);
    }

    public void agregarProducto(Usuario usuario, Producto producto, int cantidad) {
        Optional<CarritoItem> existente = carritoItemRepository
                .findByUsuarioAndProducto(usuario, producto);
        if (existente.isPresent()) {
            CarritoItem item = existente.get();
            item.setCantidad(item.getCantidad() + cantidad);
            carritoItemRepository.save(item);
        } else {
            CarritoItem item = CarritoItem.builder()
                    .usuario(usuario)
                    .producto(producto)
                    .cantidad(cantidad)
                    .build();
            carritoItemRepository.save(item);
        }
    }

    public void actualizarCantidad(Long itemId, int cantidad) {
        carritoItemRepository.findById(itemId).ifPresent(item -> {
            if (cantidad <= 0) {
                carritoItemRepository.delete(item);
            } else {
                item.setCantidad(cantidad);
                carritoItemRepository.save(item);
            }
        });
    }

    public void eliminarItem(Long itemId) {
        carritoItemRepository.deleteById(itemId);
    }

    @Transactional
    public void vaciarCarrito(Usuario usuario) {
        carritoItemRepository.deleteByUsuario(usuario);
    }

    public double calcularTotal(List<CarritoItem> items) {
        return items.stream()
                .mapToDouble(i -> i.getProducto().getPrecio() * i.getCantidad())
                .sum();
    }

    public int contarItems(Usuario usuario) {
        return carritoItemRepository.countByUsuario(usuario);
    }

    public int cantidadEnCarrito(Usuario usuario, Producto producto) {
        return carritoItemRepository.findByUsuarioAndProducto(usuario, producto)
                .map(CarritoItem::getCantidad)
                .orElse(0);
    }

    public Optional<CarritoItem> buscarItem(Long itemId) {
        return carritoItemRepository.findById(itemId);
    }
}