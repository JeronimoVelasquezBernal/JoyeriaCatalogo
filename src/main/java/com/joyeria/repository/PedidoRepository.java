package com.joyeria.repository;

import com.joyeria.model.Pedido;
import com.joyeria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioOrderByFechaPedidoDesc(Usuario usuario);
    List<Pedido> findAllByOrderByFechaPedidoDesc();
}