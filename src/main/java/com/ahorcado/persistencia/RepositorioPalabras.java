package com.ahorcado.persistencia;

import java.util.List;

/**
 * Abstracción de la fuente de palabras. Permite sustituir el archivo por un
 * doble de prueba sin cambiar el controlador.
 */
public interface RepositorioPalabras {

    /**
     * Carga todas las palabras válidas del origen.
     *
     * @throws ArchivoPalabrasException si el origen no existe, no se puede leer
     *                                  o no contiene palabras
     */
    List<String> cargar() throws ArchivoPalabrasException;
}
