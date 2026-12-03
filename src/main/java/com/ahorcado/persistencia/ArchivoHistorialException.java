package com.ahorcado.persistencia;

/**
 * Error controlado al leer o escribir historial.txt.
 */
public class ArchivoHistorialException extends Exception {

    public ArchivoHistorialException(String mensaje) {
        super(mensaje);
    }

    public ArchivoHistorialException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
