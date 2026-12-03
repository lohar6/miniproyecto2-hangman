package com.ahorcado.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ahorcado.modelo.RegistroHistorial;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HistorialArchivoTest {

    @TempDir
    Path tempDir;

    @Test
    void agregaUnaLineaPorPartidaYConservaLasAnteriores() throws Exception {
        Path archivo = tempDir.resolve("historial.txt");
        HistorialArchivo historial = new HistorialArchivo(archivo);

        historial.agregar(new RegistroHistorial("Sara", "palabra", "Victoria", 2));
        historial.agregar(new RegistroHistorial("Luis", "sol", "Derrota", 6));

        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        assertEquals(2, lineas.size());
        assertEquals("Sara,palabra,Victoria,2", lineas.get(0));
        assertEquals("Luis,sol,Derrota,6", lineas.get(1));
        assertEquals(2, historial.leer().size());
    }

    @Test
    void devuelveListaVaciaSiElArchivoNoExiste() throws Exception {
        HistorialArchivo historial = new HistorialArchivo(tempDir.resolve("historial.txt"));

        assertFalse(historial.existe());
        assertTrue(historial.leer().isEmpty());
    }

    @Test
    void creaElArchivoAlGuardarElPrimerRegistro() throws Exception {
        Path archivo = tempDir.resolve("subcarpeta").resolve("historial.txt");
        HistorialArchivo historial = new HistorialArchivo(archivo);

        historial.agregar(new RegistroHistorial("Ana", "java", "Victoria", 0));

        assertTrue(Files.exists(archivo));
        assertTrue(historial.existe());
        assertEquals(1, historial.leer().size());
    }

    @Test
    void informaSiNoPuedeEscribir() throws IOException {
        Path directorio = tempDir.resolve("historial.txt");
        Files.createDirectory(directorio);
        HistorialArchivo historial = new HistorialArchivo(directorio);

        ArchivoHistorialException error = assertThrows(
                ArchivoHistorialException.class,
                () -> historial.agregar(new RegistroHistorial("Sara", "sol", "Victoria", 1)));

        assertTrue(error.getMessage().contains("No se pudo escribir"));
    }

    @Test
    void ignoraLineasCorruptasSinPerderLasValidas() throws IOException, ArchivoHistorialException {
        Path archivo = tempDir.resolve("historial.txt");
        Files.write(archivo, List.of("Sara,palabra,Victoria,2", "linea-corrupta", ""));

        List<RegistroHistorial> registros = new HistorialArchivo(archivo).leer();

        assertEquals(1, registros.size());
        assertEquals("Sara", registros.get(0).nombre());
    }

    @Test
    void leePrimeraLineaConBom() throws IOException, ArchivoHistorialException {
        Path archivo = tempDir.resolve("historial.txt");
        Files.writeString(archivo, "\uFEFFSara,palabra,Victoria,2\n",
                java.nio.charset.StandardCharsets.UTF_8);

        List<RegistroHistorial> registros = new HistorialArchivo(archivo).leer();

        assertEquals(1, registros.size());
        assertEquals("Sara", registros.get(0).nombre());
    }

    @Test
    void serializaYReconstruyeElFormatoExacto() {
        RegistroHistorial registro = new RegistroHistorial("Sara", "palabra", "Victoria", 2);

        assertEquals("Sara,palabra,Victoria,2", registro.aLinea());
        assertEquals(registro, RegistroHistorial.desdeLinea("Sara,palabra,Victoria,2"));
    }
}
