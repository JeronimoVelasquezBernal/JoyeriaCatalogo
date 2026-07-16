package com.joyeria.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "slider_imagenes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SliderImagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String subtitulo;

    @Column(name = "texto_boton")
    private String textoBoton;

    @Column(name = "url_boton")
    private String urlBoton;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Builder.Default
    @Column(nullable = false)
    private Integer orden = 0;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;
}
