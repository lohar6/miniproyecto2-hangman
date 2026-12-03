package com.ahorcado.modelo;

/**
 * Resultado de intentar una letra dentro del modelo.
 * El controlador usa este valor para decidir qué mensaje mostrar.
 */
public enum TipoResultado {
    ACIERTO,
    FALLO,
    YA_PROBADA,
    INVALIDA,
    PARTIDA_FINALIZADA
}
