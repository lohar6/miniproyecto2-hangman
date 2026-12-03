package com.ahorcado.persistencia;

import com.ahorcado.modelo.RegistroHistorial;
import java.util.List;

/**
 * Abstracción del historial de partidas.
 */
public interface RepositorioHistorial {

    /**
     * Agrega una línea al final sin borrar los registros anteriores.
     */
    void agregar(RegistroHistorial registro) throws ArchivoHistorialException;

    /**
     * Lee todos los registros. Si el archivo no existe devuelve una lista vacía.
     */
    List<RegistroHistorial> leer() throws ArchivoHistorialException;

    /**
     * Indica si el archivo de historial ya existe.
     */
    boolean existe();
}
