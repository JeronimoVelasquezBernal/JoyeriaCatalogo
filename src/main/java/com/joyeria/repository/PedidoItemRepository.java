package com.joyeria.repository;

import com.joyeria.model.PedidoItem;
import com.joyeria.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {
    List<PedidoItem> findByPedido(Pedido pedido);

    @Query("SELECT pi FROM PedidoItem pi WHERE pi.pedido.fechaPedido BETWEEN :desde AND :hasta AND pi.pedido.estado != 'CANCELADO'")
    List<PedidoItem> findByPeriodo(@Param("desde") LocalDateTime desde,
                                   @Param("hasta") LocalDateTime hasta);
}