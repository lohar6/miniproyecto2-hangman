package com.ahorcado.vista;

import com.ahorcado.modelo.EstadoPartida;
import com.ahorcado.modelo.Partida;
import java.util.List;
import java.util.Set;

/**
 * Fotografía inmutable del estado que la vista debe dibujar. El controlador la
 * construye a partir del modelo; la vista no modifica el modelo directamente.
 */
public record EstadoJuego(
        String nombreJugador,
        List<String> casillas,
        Set<Character> letrasProbadas,
        int errores,
        int intentosRestantes,
        EstadoPartida estado,
        boolean partidaActiva,
        String palabraSecreta) {

    /** Estado mostrado antes de iniciar la primera partida. */
    public static EstadoJuego inicial() {
        return new EstadoJuego(
                "",
                List.of(),
                Set.of(),
                0,
                Partida.MAX_ERRORES,
                EstadoPartida.EN_CURSO,
                false,
                null);
    }

    public boolean revelarPalabra() {
        return estado.estaFinalizada();
    }
}
