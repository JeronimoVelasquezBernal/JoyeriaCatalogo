package com.joyeria.service;

import com.joyeria.model.*;
import com.joyeria.repository.PedidoItemRepository;
import com.joyeria.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final CarritoService carritoService;
    private final ProductoService productoService;

    @Transactional
    public Pedido crearPedido(Usuario usuario, String direccion,
                              String ciudad, String notaVendedor) {
        List<CarritoItem> items = carritoService.obtenerCarrito(usuario);
        if (items.isEmpty()) throw new RuntimeException("El carrito está vacío");

        double total = carritoService.calcularTotal(items);

        Pedido pedido = Pedido.builder()
                .usuario(usuario)
                .direccion(direccion)
                .ciudad(ciudad)
                .notaVendedor(notaVendedor)
                .total(total)
                .estado("PENDIENTE")
                .build();

        pedidoRepository.save(pedido);

        List<PedidoItem> pedidoItems = new ArrayList<>();
        for (CarritoItem ci : items) {
            Producto producto = ci.getProducto();
            int nuevoStock = producto.getStock() - ci.getCantidad();
            if (nuevoStock < 0) {
                throw new RuntimeException("Stock insuficiente para \"" +
                        producto.getNombre() + "\". Solo quedan " +
                        producto.getStock() + " unidades.");
            }

            PedidoItem pi = PedidoItem.builder()
                    .pedido(pedido)
                    .producto(producto)
                    .cantidad(ci.getCantidad())
                    .precioUnitario(producto.getPrecio())
                    .costoUnitario(producto.getCosto() != null
                            ? producto.getCosto() : 0.0)
                    .build();
            pedidoItems.add(pi);

            producto.setStock(nuevoStock);
            productoService.guardar(producto);
        }

        pedidoItemRepository.saveAll(pedidoItems);
        carritoService.vaciarCarrito(usuario);

        return pedido;
    }

    public List<Pedido> listarPorUsuario(Usuario usuario) {
        return pedidoRepository.findByUsuarioOrderByFechaPedidoDesc(usuario);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    public void actualizarEstado(Long id, String estado) {
        pedidoRepository.findById(id).ifPresent(p -> {
            p.setEstado(estado);
            pedidoRepository.save(p);
        });
    }
}