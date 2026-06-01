package com.joyeria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.uploads.dir}")
    private String uploadsDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Crear la carpeta si no existe al arrancar
        File carpeta = new File(uploadsDir);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // Servir la carpeta externa bajo la URL /uploads/**
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:///" + uploadsDir + "/");
    }
}
