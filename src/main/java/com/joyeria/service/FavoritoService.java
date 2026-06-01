package com.joyeria.service;

import com.joyeria.model.Favorito;
import com.joyeria.model.Producto;
import com.joyeria.model.Usuario;
import com.joyeria.repository.FavoritoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;

    public List<Favorito> listarFavoritos(Usuario usuario) {
        return favoritoRepository.findByUsuario(usuario);
    }

    public void toggleFavorito(Usuario usuario, Producto producto) {
        favoritoRepository.findByUsuarioAndProducto(usuario, producto)
                .ifPresentOrElse(
                        favoritoRepository::delete,
                        () -> favoritoRepository.save(
                                Favorito.builder()
                                        .usuario(usuario)
                                        .producto(producto)
                                        .build()
                        )
                );
    }

    public boolean esFavorito(Usuario usuario, Producto producto) {
        return favoritoRepository.existsByUsuarioAndProducto(usuario, producto);
    }
}