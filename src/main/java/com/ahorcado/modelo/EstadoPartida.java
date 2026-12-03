package com.ahorcado.modelo;

/**
 * Estados posibles de una partida.
 */
public enum EstadoPartida {

    EN_CURSO("En curso"),
    VICTORIA("Victoria"),
    DERROTA("Derrota");

    private final String etiqueta;

    EstadoPartida(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean estaFinalizada() {
        return this != EN_CURSO;
    }
}
