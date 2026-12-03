package com.ahorcado.persistencia;

import com.ahorcado.modelo.RegistroHistorial;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Administra historial.txt. Cada partida agrega exactamente una línea con
 * StandardOpenOption.APPEND, por lo que las líneas anteriores se conservan.
 */
public class HistorialArchivo implements RepositorioHistorial {

    private final Path ruta;

    public HistorialArchivo(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public void agregar(RegistroHistorial registro) throws ArchivoHistorialException {
        try {
            Path padre = ruta.toAbsolutePath().getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            Files.writeString(
                    ruta,
                    registro.aLinea() + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new ArchivoHistorialException(
                    "No se pudo escribir en " + nombreArchivo() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<RegistroHistorial> leer() throws ArchivoHistorialException {
        if (!Files.exists(ruta)) {
            return List.of();
        }

        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoHistorialException(
                    "No se pudo leer " + nombreArchivo() + ": " + e.getMessage(), e);
        }

        List<RegistroHistorial> registros = new ArrayList<>();
        for (String linea : lineas) {
            String lineaLimpia = linea.startsWith("\uFEFF") ? linea.substring(1) : linea;
            if (lineaLimpia.isBlank()) {
                continue;
            }
            try {
                registros.add(RegistroHistorial.desdeLinea(lineaLimpia));
            } catch (IllegalArgumentException e) {
                // Una línea corrupta no debe impedir mostrar el resto del historial.
            }
        }
        return registros;
    }

    @Override
    public boolean existe() {
        return Files.exists(ruta);
    }

    private String nombreArchivo() {
        Path nombre = ruta.getFileName();
        return nombre == null ? ruta.toString() : nombre.toString();
    }
}
