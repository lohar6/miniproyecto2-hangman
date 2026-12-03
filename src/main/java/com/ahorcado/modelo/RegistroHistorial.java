package com.ahorcado.modelo;

import java.util.Objects;

/**
 * Una línea de historial.txt con el formato:
 * {@code nombre,palabra,resultado,errores}.
 */
public record RegistroHistorial(String nombre, String palabra, String resultado, int errores) {

    public RegistroHistorial {
        Objects.requireNonNull(nombre, "El nombre es obligatorio.");
        Objects.requireNonNull(palabra, "La palabra es obligatoria.");
        Objects.requireNonNull(resultado, "El resultado es obligatorio.");
        if (errores < 0) {
            throw new IllegalArgumentException("La cantidad de errores no puede ser negativa.");
        }
    }

    /** Serializa el registro sin espacios: Sara,palabra,Victoria,2 */
    public String aLinea() {
        return String.join(",", nombre, palabra, resultado, String.valueOf(errores));
    }

    /**
     * Reconstruye un registro desde una línea del archivo.
     *
     * @throws IllegalArgumentException si la línea no tiene cuatro campos
     */
    public static RegistroHistorial desdeLinea(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("La línea no puede ser nula.");
        }
        String[] partes = linea.trim().split(",", -1);
        if (partes.length != 4) {
            throw new IllegalArgumentException("La línea no tiene el formato nombre,palabra,resultado,errores.");
        }
        int errores;
        try {
            errores = Integer.parseInt(partes[3].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad de errores no es un número válido.", e);
        }
        return new RegistroHistorial(partes[0].trim(), partes[1].trim(), partes[2].trim(), errores);
    }
}
