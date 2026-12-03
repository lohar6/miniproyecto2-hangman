package com.ahorcado.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lee palabras.txt: una palabra por línea, en minúsculas y sin tildes.
 * Las líneas vacías o con caracteres que no son letras se ignoran.
 */
public class PalabrasArchivo implements RepositorioPalabras {

    private final Path ruta;

    public PalabrasArchivo(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<String> cargar() throws ArchivoPalabrasException {
        String nombre = nombreArchivo();
        if (!Files.exists(ruta)) {
            throw new ArchivoPalabrasException("No se encontró el archivo " + nombre + ".");
        }

        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoPalabrasException("No se pudo leer " + nombre + ".", e);
        }

        List<String> palabras = new ArrayList<>();
        for (String linea : lineas) {
            String palabra = quitarBom(linea).trim().toLowerCase(Locale.ROOT);
            if (!palabra.isEmpty() && palabra.chars().allMatch(Character::isLetter)) {
                palabras.add(palabra);
            }
        }

        if (palabras.isEmpty()) {
            if (lineas.stream().allMatch(String::isBlank)) {
                throw new ArchivoPalabrasException("El archivo " + nombre + " está vacío.");
            }
            throw new ArchivoPalabrasException("El archivo " + nombre + " no contiene palabras válidas.");
        }
        return palabras;
    }

    private String nombreArchivo() {
        Path nombre = ruta.getFileName();
        return nombre == null ? ruta.toString() : nombre.toString();
    }

    /**
     * Algunos editores guardan UTF-8 con BOM. Ese carácter no es una letra y
     * haría que la primera palabra se descartara.
     */
    private static String quitarBom(String linea) {
        return linea.startsWith("\uFEFF") ? linea.substring(1) : linea;
    }
}
