package com.ahorcado.persistencia;

/**
 * Error controlado al cargar palabras.txt. El mensaje está pensado para
 * mostrarse directamente en la interfaz.
 */
public class ArchivoPalabrasException extends Exception {

    public ArchivoPalabrasException(String mensaje) {
        super(mensaje);
    }

    public ArchivoPalabrasException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
