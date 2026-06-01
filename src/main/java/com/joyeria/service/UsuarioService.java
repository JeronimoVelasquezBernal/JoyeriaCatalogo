package com.joyeria.service;

import com.joyeria.model.Rol;
import com.joyeria.model.Usuario;
import com.joyeria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public Usuario registrar(Usuario usuario) {
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol(Rol.COMPRADOR);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    public boolean existeCedula(String cedula) {
        return usuarioRepository.existsByCedula(cedula);
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario actualizar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public void actualizarPerfil(Usuario usuario, String nombre,
                                  String telefono, String passwordActual,
                                  String passwordNuevo) {
        usuario.setNombre(nombre);
        usuario.setTelefono(telefono);
        if (passwordNuevo != null && !passwordNuevo.isBlank()) {
            if (passwordActual == null || passwordActual.isBlank()) {
                throw new RuntimeException("Debes ingresar tu contraseña actual para cambiarla");
            }
            if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
                throw new RuntimeException("La contraseña actual es incorrecta");
            }
            usuario.setPassword(passwordEncoder.encode(passwordNuevo));
        }
        usuarioRepository.save(usuario);
    }

    public void cambiarEstado(Long id) {
        usuarioRepository.findById(id).ifPresent(u -> {
            u.setActivo(!u.isActivo());
            usuarioRepository.save(u);
        });
    }
}