package com.joyeria.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ImagenService {

    @Value("${app.uploads.dir}")
    private String uploadsDir;

    private static final int ANCHO  = 800;
    private static final int ALTO   = 800;

    /**
     * Guarda la imagen redimensionada a 800×800 px (máximo) manteniendo proporción.
     * Devuelve la URL pública: /uploads/nombreArchivo.jpg
     */
    public String guardar(MultipartFile archivo) throws IOException {
        // Asegurar que la carpeta existe
        Path carpeta = Paths.get(uploadsDir);
        Files.createDirectories(carpeta);

        // Nombre único
        String extension = obtenerExtension(archivo.getOriginalFilename());
        String nombreArchivo = System.currentTimeMillis() + "." + extension;
        Path destino = carpeta.resolve(nombreArchivo);

        // Redimensionar y guardar (mantiene proporción, máximo 800x800)
        Thumbnails.of(archivo.getInputStream())
                .size(ANCHO, ALTO)
                .keepAspectRatio(true)
                .outputFormat(extension)
                .toFile(destino.toFile());

        return "/uploads/" + nombreArchivo;
    }

    /**
     * Elimina la imagen anterior si estaba en la carpeta de uploads.
     */
    public void eliminar(String urlImagen) {
        if (urlImagen == null || !urlImagen.startsWith("/uploads/")) return;
        String nombreArchivo = urlImagen.replace("/uploads/", "");
        File archivo = new File(uploadsDir + "/" + nombreArchivo);
        if (archivo.exists()) {
            archivo.delete();
        }
    }

    private String obtenerExtension(String nombreOriginal) {
        if (nombreOriginal == null || !nombreOriginal.contains(".")) return "jpg";
        String ext = nombreOriginal.substring(nombreOriginal.lastIndexOf('.') + 1).toLowerCase();
        return ext.matches("jpg|jpeg|png|webp") ? ext : "jpg";
    }
}
