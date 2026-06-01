package com.joyeria.config;

import com.joyeria.model.Categoria;
import com.joyeria.model.Rol;
import com.joyeria.model.Usuario;
import com.joyeria.repository.CategoriaRepository;
import com.joyeria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Crear admin si no existe
        if (!usuarioRepository.existsByCorreo("admin@joyeriagigi18k.com")) {
            Usuario admin = Usuario.builder()
                    .nombre("Administrador")
                    .cedula("0000000000")
                    .correo("admin@joyeriagigi18k.com")
                    .telefono("0000000000")
                    .password(passwordEncoder.encode("admin123"))
                    .rol(Rol.ADMIN)
                    .activo(true)
                    .build();
            usuarioRepository.save(admin);
            System.out.println("✅ Admin creado: admin@joyeriagigi18k.com / admin123");
        }

        // Crear categorías si no existen
        String[][] categorias = {
                {"Cadenas", "Cadenas de oro 18K"},
                {"Pulseras", "Pulseras de oro 18K"},
                {"Anillos", "Anillos de oro 18K"},
                {"Manillas", "Manillas de oro 18K"},
                {"Aretes", "Aretes de oro 18K"},
                {"Dijes", "Dijes de oro 18K"}
        };

        for (String[] cat : categorias) {
            if (categoriaRepository.findByNombre(cat[0]).isEmpty()) {
                categoriaRepository.save(
                        Categoria.builder()
                                .nombre(cat[0])
                                .descripcion(cat[1])
                                .build()
                );
            }
        }
        System.out.println("✅ Categorías inicializadas");
    }
}