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
            PedidoItem pi = PedidoItem.builder()
                    .pedido(pedido)
                    .producto(ci.getProducto())
                    .cantidad(ci.getCantidad())
                    .precioUnitario(ci.getProducto().getPrecio())
                    .costoUnitario(ci.getProducto().getCosto() != null
                            ? ci.getProducto().getCosto() : 0.0)
                    .build();
            pedidoItems.add(pi);

            Producto producto = ci.getProducto();
            producto.setStock(producto.getStock() - ci.getCantidad());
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