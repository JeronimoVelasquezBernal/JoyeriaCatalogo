package com.joyeria.config;

import com.joyeria.model.Categoria;
import com.joyeria.model.Producto;
import com.joyeria.model.Rol;
import com.joyeria.model.Usuario;
import com.joyeria.repository.CategoriaRepository;
import com.joyeria.repository.ProductoRepository;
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
    private final ProductoRepository productoRepository;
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

        // Crear productos de ejemplo si no existen
        if (productoRepository.count() == 0) {
            Categoria cadenas   = categoriaRepository.findByNombre("Cadenas").orElseThrow();
            Categoria pulseras  = categoriaRepository.findByNombre("Pulseras").orElseThrow();
            Categoria anillos   = categoriaRepository.findByNombre("Anillos").orElseThrow();
            Categoria manillas  = categoriaRepository.findByNombre("Manillas").orElseThrow();
            Categoria aretes    = categoriaRepository.findByNombre("Aretes").orElseThrow();
            Categoria dijes     = categoriaRepository.findByNombre("Dijes").orElseThrow();

            // ── CADENAS 40cm ──────────────────────────────────────────
            guardar("Cadena Fígaro 40cm",        "Cadena tejido Fígaro en oro 18K, ideal para uso diario.",          189000, 15, 1.8, "40cm", "18K", "Cadenas 40cm", cadenas);
            guardar("Cadena Rolo 40cm",           "Cadena tejido Rolo en oro 18K, clásica y elegante.",               215000, 12, 2.1, "40cm", "18K", "Cadenas 40cm", cadenas);
            guardar("Cadena Eslabón 40cm",        "Cadena tejido Eslabón en oro 18K, resistente y brillante.",        245000, 10, 2.5, "40cm", "18K", "Cadenas 40cm", cadenas);
            guardar("Cadena Cartier 40cm",        "Cadena tejido Cartier en oro 18K, fina y sofisticada.",            275000,  8, 2.8, "40cm", "18K", "Cadenas 40cm", cadenas);
            guardar("Cadena Soga 40cm",           "Cadena tejido Soga en oro 18K, diseño trenzado artesanal.",        310000,  7, 3.2, "40cm", "18K", "Cadenas 40cm", cadenas);

            // ── CADENAS 45cm ──────────────────────────────────────────
            guardar("Cadena Fígaro 45cm",         "Cadena tejido Fígaro en oro 18K, longitud estándar.",              210000, 14, 2.0, "45cm", "18K", "Cadenas 45cm", cadenas);
            guardar("Cadena Rolo 45cm",           "Cadena tejido Rolo en oro 18K, perfecta para dijes.",              235000, 11, 2.3, "45cm", "18K", "Cadenas 45cm", cadenas);
            guardar("Cadena Trigo 45cm",          "Cadena tejido Trigo en oro 18K, patrón espigado muy elegante.",    265000,  9, 2.7, "45cm", "18K", "Cadenas 45cm", cadenas);
            guardar("Cadena Fantasía 45cm",       "Cadena tejido Fantasía en oro 18K, diseño exclusivo.",             295000,  8, 3.0, "45cm", "18K", "Cadenas 45cm", cadenas);
            guardar("Cadena Coreana 45cm",        "Cadena tejido Coreano en oro 18K, eslabones planos y lisos.",      325000,  6, 3.4, "45cm", "18K", "Cadenas 45cm", cadenas);

            // ── CADENAS 50cm ──────────────────────────────────────────
            guardar("Cadena Fígaro 50cm",         "Cadena tejido Fígaro en oro 18K, largo versátil.",                 230000, 13, 2.2, "50cm", "18K", "Cadenas 50cm", cadenas);
            guardar("Cadena Rolo 50cm",           "Cadena tejido Rolo en oro 18K, clásica en talla mediana.",         255000, 10, 2.5, "50cm", "18K", "Cadenas 50cm", cadenas);
            guardar("Cadena Soga 50cm",           "Cadena tejido Soga en oro 18K, trenzado grueso y llamativo.",      290000,  9, 3.0, "50cm", "18K", "Cadenas 50cm", cadenas);
            guardar("Cadena Cartier 50cm",        "Cadena tejido Cartier en oro 18K, longitud elegante.",             320000,  7, 3.3, "50cm", "18K", "Cadenas 50cm", cadenas);
            guardar("Cadena Eslabón 50cm",        "Cadena tejido Eslabón en oro 18K, gruesa y resistente.",           360000,  6, 3.8, "50cm", "18K", "Cadenas 50cm", cadenas);

            // ── CADENAS 60cm ──────────────────────────────────────────
            guardar("Cadena Fígaro 60cm",         "Cadena tejido Fígaro en oro 18K, larga y llamativa.",              265000, 12, 2.6, "60cm", "18K", "Cadenas 60cm", cadenas);
            guardar("Cadena Rolo 60cm",           "Cadena tejido Rolo en oro 18K, ideal para colgantes largos.",      295000,  9, 2.9, "60cm", "18K", "Cadenas 60cm", cadenas);
            guardar("Cadena Trigo 60cm",          "Cadena tejido Trigo en oro 18K, longitud especial.",               330000,  8, 3.3, "60cm", "18K", "Cadenas 60cm", cadenas);
            guardar("Cadena Fantasía 60cm",       "Cadena tejido Fantasía en oro 18K, diseño largo exclusivo.",       375000,  6, 3.7, "60cm", "18K", "Cadenas 60cm", cadenas);
            guardar("Cadena Soga 60cm",           "Cadena tejido Soga en oro 18K, trenzado XXL para hombre.",         420000,  5, 4.2, "60cm", "18K", "Cadenas 60cm", cadenas);

            // ── CAMÁNDULAS Y ROSARIOS ─────────────────────────────────
            guardar("Camándula Clásica 40cm",     "Camándula en oro 18K con cuentas lisas y crucifijo.",              350000, 10, 3.5, "40cm", "18K", "Camandulas y Rosarios", cadenas);
            guardar("Camándula Tallada 45cm",     "Camándula en oro 18K con cuentas talladas artesanalmente.",        420000,  8, 4.2, "45cm", "18K", "Camandulas y Rosarios", cadenas);
            guardar("Rosario Fino 50cm",          "Rosario en oro 18K, cuentas pequeñas y cruz central.",             390000,  9, 3.9, "50cm", "18K", "Camandulas y Rosarios", cadenas);
            guardar("Camándula Gruesa 45cm",      "Camándula en oro 18K cuentas grandes, para hombre.",               480000,  6, 4.8, "45cm", "18K", "Camandulas y Rosarios", cadenas);
            guardar("Rosario Elaborado 60cm",     "Rosario en oro 18K con medalla de la Virgen incluida.",            550000,  5, 5.5, "60cm", "18K", "Camandulas y Rosarios", cadenas);

            // ── PULSERAS ──────────────────────────────────────────────
            guardar("Pulsera Fígaro 18cm",        "Pulsera tejido Fígaro en oro 18K, delicada y elegante.",           220000, 14, 1.5, "18cm", "18K", null, pulseras);
            guardar("Pulsera Rolo 19cm",          "Pulsera tejido Rolo en oro 18K, clásica para mujer.",              255000, 12, 1.8, "19cm", "18K", null, pulseras);
            guardar("Pulsera Eslabón 20cm",       "Pulsera tejido Eslabón en oro 18K, resistente y moderna.",         290000, 10, 2.1, "20cm", "18K", null, pulseras);
            guardar("Pulsera Cartier 18cm",       "Pulsera tejido Cartier en oro 18K, fina y sofisticada.",           335000,  8, 2.4, "18cm", "18K", null, pulseras);
            guardar("Pulsera Soga 20cm",          "Pulsera tejido Soga en oro 18K, trenzada artesanal.",              380000,  7, 2.8, "20cm", "18K", null, pulseras);

            // ── ANILLOS MATRIMONIO ────────────────────────────────────
            guardar("Argolla Lisa 4mm",           "Par de argollas lisas en oro 18K, acabado brillante.",             480000, 10, 3.2, "Talla 7-8", "18K", "Anillos Matrimonio", anillos);
            guardar("Argolla Diamantada 5mm",     "Par de argollas diamantadas en oro 18K, corte elegante.",          580000,  8, 4.0, "Talla 7-8", "18K", "Anillos Matrimonio", anillos);
            guardar("Argolla Tallada 4mm",        "Par de argollas talladas a mano en oro 18K.",                      650000,  7, 4.5, "Talla 7-8", "18K", "Anillos Matrimonio", anillos);
            guardar("Argolla Media Caña 6mm",     "Par de argollas media caña en oro 18K, diseño clásico.",           720000,  6, 5.0, "Talla 7-8", "18K", "Anillos Matrimonio", anillos);
            guardar("Argolla Doble Tono 5mm",     "Par de argollas en oro 18K con acabado bicolor.",                  850000,  5, 5.8, "Talla 7-8", "18K", "Anillos Matrimonio", anillos);

            // ── ANILLOS 15 AÑOS ───────────────────────────────────────
            guardar("Anillo 15 Años Corazón",     "Anillo de 15 años con corazón en oro 18K y piedra rosada.",        320000, 12, 2.0, "Talla 5-6", "18K", "Anillos 15s", anillos);
            guardar("Anillo 15 Años Mariposa",    "Anillo de 15 años con mariposa en oro 18K.",                       360000, 10, 2.3, "Talla 5-6", "18K", "Anillos 15s", anillos);
            guardar("Anillo 15 Años Flor",        "Anillo de 15 años con flor en oro 18K y esmalte.",                 390000,  9, 2.5, "Talla 5-6", "18K", "Anillos 15s", anillos);
            guardar("Anillo 15 Años Corona",      "Anillo de 15 años con corona en oro 18K, muy elegante.",           430000,  8, 2.8, "Talla 5-6", "18K", "Anillos 15s", anillos);
            guardar("Anillo 15 Años Lazo",        "Anillo de 15 años con lazo en oro 18K y detalles grabados.",       470000,  7, 3.0, "Talla 5-6", "18K", "Anillos 15s", anillos);

            // ── ANILLOS HOMBRE ────────────────────────────────────────
            guardar("Anillo Sello Escudo",        "Anillo sello con escudo en oro 18K, para caballero.",              520000, 10, 5.5, "Talla 9-10", "18K", "Anillos Hombre", anillos);
            guardar("Anillo Liso Cuadrado",       "Anillo liso cuadrado en oro 18K, diseño masculino y moderno.",     480000, 12, 5.0, "Talla 9-10", "18K", "Anillos Hombre", anillos);
            guardar("Anillo Sello Diamantado",    "Anillo sello diamantado en oro 18K, acabado brillante.",           590000,  8, 6.0, "Talla 9-10", "18K", "Anillos Hombre", anillos);
            guardar("Anillo Media Caña Hombre",   "Anillo media caña en oro 18K para hombre, grueso y elegante.",     560000,  9, 5.8, "Talla 9-10", "18K", "Anillos Hombre", anillos);
            guardar("Anillo Baguette Hombre",     "Anillo tipo baguette en oro 18K con piedra negra central.",        650000,  6, 6.5, "Talla 9-10", "18K", "Anillos Hombre", anillos);

            // ── ANILLOS MUJER ─────────────────────────────────────────
            guardar("Anillo Flor Mujer",          "Anillo floral en oro 18K con detalles delicados.",                 280000, 14, 1.8, "Talla 5-7", "18K", "Anillos Mujer", anillos);
            guardar("Anillo Lazo Mujer",          "Anillo con lazo en oro 18K, romántico y femenino.",                310000, 12, 2.0, "Talla 5-7", "18K", "Anillos Mujer", anillos);
            guardar("Anillo Mariposa Mujer",      "Anillo con mariposa en oro 18K, delicado y brillante.",            340000, 10, 2.2, "Talla 5-7", "18K", "Anillos Mujer", anillos);
            guardar("Anillo Corazón Mujer",       "Anillo corazón en oro 18K, ideal para regalar.",                   370000,  9, 2.4, "Talla 5-7", "18K", "Anillos Mujer", anillos);
            guardar("Anillo Infinito Mujer",      "Anillo símbolo infinito en oro 18K, moderno y minimalista.",       400000,  8, 2.6, "Talla 5-7", "18K", "Anillos Mujer", anillos);

            // ── SOLITARIO ─────────────────────────────────────────────
            guardar("Solitario Clásico 0.10ct",   "Solitario en oro 18K con piedra zirconia 0.10ct.",                 450000, 10, 2.5, "Talla 5-8", "18K", "Solitario", anillos);
            guardar("Solitario Clásico 0.15ct",   "Solitario en oro 18K con piedra zirconia 0.15ct.",                 550000,  8, 2.8, "Talla 5-8", "18K", "Solitario", anillos);
            guardar("Solitario Garras 0.20ct",    "Solitario en garras en oro 18K con piedra zirconia 0.20ct.",       680000,  7, 3.0, "Talla 5-8", "18K", "Solitario", anillos);
            guardar("Solitario Bisel 0.15ct",     "Solitario en bisel en oro 18K, piedra zirconia engastada.",        620000,  6, 2.9, "Talla 5-8", "18K", "Solitario", anillos);
            guardar("Solitario Pavé 0.25ct",      "Solitario con pavé lateral en oro 18K, muy brillante.",            850000,  5, 3.5, "Talla 5-8", "18K", "Solitario", anillos);

            // ── MANILLAS ──────────────────────────────────────────────
            guardar("Manilla Fígaro 20cm",        "Manilla tejido Fígaro en oro 18K para hombre.",                    420000, 10, 4.0, "20cm", "18K", null, manillas);
            guardar("Manilla Eslabón 21cm",       "Manilla tejido Eslabón en oro 18K, gruesa y resistente.",          490000,  9, 4.8, "21cm", "18K", null, manillas);
            guardar("Manilla Rolo 20cm",          "Manilla tejido Rolo en oro 18K, clásica para hombre.",             460000, 10, 4.3, "20cm", "18K", null, manillas);
            guardar("Manilla Cartier 21cm",       "Manilla tejido Cartier en oro 18K, sofisticada.",                  540000,  7, 5.0, "21cm", "18K", null, manillas);
            guardar("Manilla Soga 22cm",          "Manilla tejido Soga en oro 18K, trenzada gruesa para hombre.",     610000,  6, 5.8, "22cm", "18K", null, manillas);

            // ── ARETES CANDONGAS ──────────────────────────────────────
            guardar("Candongas Argolla 3cm",      "Candongas argolla lisa en oro 18K, tamaño mediano.",               195000, 15, 1.5, "3cm", "18K", "Candongas", aretes);
            guardar("Candongas Argolla 4cm",      "Candongas argolla lisa en oro 18K, tamaño grande.",                235000, 12, 1.9, "4cm", "18K", "Candongas", aretes);
            guardar("Candongas Diamantadas 3cm",  "Candongas argolla diamantada en oro 18K, muy brillante.",          270000, 10, 2.1, "3cm", "18K", "Candongas", aretes);
            guardar("Candongas Talladas 3.5cm",   "Candongas con tallado artesanal en oro 18K.",                      310000,  8, 2.4, "3.5cm", "18K", "Candongas", aretes);
            guardar("Candongas Fantasía 4cm",     "Candongas diseño fantasía en oro 18K, modernas y elegantes.",      355000,  7, 2.7, "4cm", "18K", "Candongas", aretes);

            // ── ARETES TOPOS ──────────────────────────────────────────
            guardar("Topos Bola Lisa 4mm",        "Topos bola lisa en oro 18K, sencillos y elegantes.",               120000, 20, 0.6, "4mm", "18K", "Topos", aretes);
            guardar("Topos Bola Lisa 6mm",        "Topos bola lisa en oro 18K, tamaño mediano.",                      150000, 18, 0.9, "6mm", "18K", "Topos", aretes);
            guardar("Topos Flor 5mm",             "Topos con forma de flor en oro 18K, delicados y femeninos.",       175000, 15, 1.0, "5mm", "18K", "Topos", aretes);
            guardar("Topos Corazón 5mm",          "Topos corazón en oro 18K, ideales para regalo.",                   195000, 13, 1.1, "5mm", "18K", "Topos", aretes);
            guardar("Topos Zirconia 4mm",         "Topos con zirconia central en oro 18K, muy brillantes.",           225000, 12, 1.0, "4mm", "18K", "Topos", aretes);

            // ── DIJES ─────────────────────────────────────────────────
            guardar("Dije Cruz Lisa",             "Dije cruz lisa en oro 18K, símbolo de fe y elegancia.",            180000, 20, 1.2, "2cm", "18K", null, dijes);
            guardar("Dije Corazón Liso",          "Dije corazón liso en oro 18K, perfecto para regalar.",             160000, 22, 1.0, "1.5cm", "18K", null, dijes);
            guardar("Dije Virgen María",          "Dije Virgen María en oro 18K, tallado detallado.",                  210000, 15, 1.5, "2.5cm", "18K", null, dijes);
            guardar("Dije Infinito",              "Dije símbolo infinito en oro 18K, moderno y minimalista.",         145000, 18, 0.8, "1.8cm", "18K", null, dijes);
            guardar("Dije Estrella",              "Dije estrella de cinco puntas en oro 18K, brillante.",             170000, 16, 1.0, "2cm", "18K", null, dijes);

            System.out.println("✅ Productos de ejemplo creados: " + productoRepository.count());
        }
    }

    private void guardar(String nombre, String descripcion, double precio,
                          int stock, double peso, String tamano, String tipoOro,
                          String subtipo, Categoria categoria) {
        productoRepository.save(Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .stock(stock)
                .peso(peso)
                .tamano(tamano)
                .tipoOro(tipoOro)
                .subtipo(subtipo)
                .categoria(categoria)
                .imagenUrl("/images/default.jpg")
                .activo(true)
                .build());
    }
}