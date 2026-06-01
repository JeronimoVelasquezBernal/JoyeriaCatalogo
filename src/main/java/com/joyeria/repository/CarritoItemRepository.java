package com.joyeria.repository;

import com.joyeria.model.CarritoItem;
import com.joyeria.model.Usuario;
import com.joyeria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {
    List<CarritoItem> findByUsuario(Usuario usuario);
    Optional<CarritoItem> findByUsuarioAndProducto(Usuario usuario, Producto producto);
    void deleteByUsuario(Usuario usuario);
    int countByUsuario(Usuario usuario);
}