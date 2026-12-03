package com.ahorcado.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PalabrasArchivoTest {

    @TempDir
    Path tempDir;

    @Test
    void leePalabrasIgnorandoLineasVaciasEInvalidas() throws IOException, ArchivoPalabrasException {
        Path archivo = tempDir.resolve("palabras.txt");
        Files.write(archivo, List.of("Sol", "", "  luna  ", "123", "niño", "   "));

        List<String> palabras = new PalabrasArchivo(archivo).cargar();

        assertEquals(List.of("sol", "luna", "niño"), palabras);
    }

    @Test
    void leeArchivoConBomAlInicio() throws IOException, ArchivoPalabrasException {
        Path archivo = tempDir.resolve("palabras.txt");
        Files.writeString(archivo, "\uFEFFpalabra\nsol\n", java.nio.charset.StandardCharsets.UTF_8);

        List<String> palabras = new PalabrasArchivo(archivo).cargar();

        assertEquals(List.of("palabra", "sol"), palabras);
    }

    @Test
    void informaSiElArchivoNoExiste() {
        Path archivo = tempDir.resolve("no-existe.txt");

        ArchivoPalabrasException error = assertThrows(
                ArchivoPalabrasException.class,
                () -> new PalabrasArchivo(archivo).cargar());

        assertTrue(error.getMessage().contains("No se encontró"));
    }

    @Test
    void informaSiElArchivoEstaVacio() throws IOException {
        Path archivo = tempDir.resolve("palabras.txt");
        Files.write(archivo, List.of("", "   "));

        ArchivoPalabrasException error = assertThrows(
                ArchivoPalabrasException.class,
                () -> new PalabrasArchivo(archivo).cargar());

        assertTrue(error.getMessage().contains("está vacío"));
    }

    @Test
    void informaSiNoHayPalabrasValidas() throws IOException {
        Path archivo = tempDir.resolve("palabras.txt");
        Files.write(archivo, List.of("123", "!!!", "a b"));

        ArchivoPalabrasException error = assertThrows(
                ArchivoPalabrasException.class,
                () -> new PalabrasArchivo(archivo).cargar());

        assertTrue(error.getMessage().contains("no contiene palabras válidas"));
    }

    @Test
    void informaSiLaRutaNoSePuedeLeerComoArchivo() throws IOException {
        Path directorio = tempDir.resolve("palabras.txt");
        Files.createDirectory(directorio);

        ArchivoPalabrasException error = assertThrows(
                ArchivoPalabrasException.class,
                () -> new PalabrasArchivo(directorio).cargar());

        assertTrue(error.getMessage().contains("No se pudo leer"));
        assertFalse(error.getMessage().isBlank());
    }
}
