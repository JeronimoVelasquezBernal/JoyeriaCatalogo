package com.joyeria.repository;

import com.joyeria.model.Producto;
import com.joyeria.model.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrue();
    Page<Producto> findByActivoTrue(Pageable pageable);
    Page<Producto> findByCategoriaAndActivoTrue(Categoria categoria, Pageable pageable);
    Page<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre, Pageable pageable);
    Page<Producto> findByCategoriaAndSubtipoAndActivoTrue(Categoria categoria, String subtipo, Pageable pageable);
    Page<Producto> findBySubtipoAndActivoTrue(String subtipo, Pageable pageable);
    List<Producto> findByCategoriaAndActivoTrue(Categoria categoria);
    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);
    List<Producto> findByStockLessThanEqualAndActivoTrue(Integer stock);
    List<Producto> findByCategoriaAndSubtipoAndActivoTrue(Categoria categoria, String subtipo);
    List<Producto> findBySubtipoAndActivoTrue(String subtipo);

    @Query("SELECT p FROM Producto p WHERE p.activo = true ORDER BY p.id DESC")
    List<Producto> findUltimosProductos();
}