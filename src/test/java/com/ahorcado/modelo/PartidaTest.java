package com.ahorcado.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PartidaTest {

    @Test
    void revelaTodasLasPosicionesDeUnaLetraRepetida() {
        Partida partida = new Partida("palabra");

        TipoResultado resultado = partida.probarLetra('a');

        assertEquals(TipoResultado.ACIERTO, resultado);
        assertEquals(List.of("_", "A", "_", "A", "_", "_", "A"), partida.getCasillas());
        assertEquals(6, partida.getIntentosRestantes());
    }

    @Test
    void letraIncorrectaDescuentaUnSoloIntento() {
        Partida partida = new Partida("palabra");

        assertEquals(TipoResultado.FALLO, partida.probarLetra('z'));

        assertEquals(1, partida.getErrores());
        assertEquals(5, partida.getIntentosRestantes());
        assertTrue(partida.getLetrasProbadas().contains('z'));
    }

    @Test
    void letraRepetidaNoDescuentaIntento() {
        Partida partida = new Partida("palabra");
        partida.probarLetra('z');

        TipoResultado segundoIntento = partida.probarLetra('z');

        assertEquals(TipoResultado.YA_PROBADA, segundoIntento);
        assertEquals(1, partida.getErrores());
        assertEquals(5, partida.getIntentosRestantes());
    }

    @Test
    void datoInvalidoNoDescuentaIntento() {
        Partida partida = new Partida("palabra");

        assertEquals(TipoResultado.INVALIDA, partida.probarLetra('1'));
        assertEquals(TipoResultado.INVALIDA, partida.probarLetra(' '));
        assertEquals(TipoResultado.INVALIDA, partida.probarLetra('@'));

        assertEquals(0, partida.getErrores());
        assertEquals(6, partida.getIntentosRestantes());
        assertTrue(partida.getLetrasProbadas().isEmpty());
    }

    @Test
    void ganaAlDescubrirTodasLasLetras() {
        Partida partida = new Partida("sol");

        assertEquals(TipoResultado.ACIERTO, partida.probarLetra('s'));
        assertEquals(TipoResultado.ACIERTO, partida.probarLetra('o'));
        assertEquals(TipoResultado.ACIERTO, partida.probarLetra('l'));

        assertEquals(EstadoPartida.VICTORIA, partida.getEstado());
        assertFalse(partida.estaActiva());
        assertEquals(List.of("S", "O", "L"), partida.getCasillas());
        assertEquals(0, partida.getErrores());
    }

    @Test
    void pierdeAlSextoErrorYRevelaLaPalabra() {
        Partida partida = new Partida("sol");

        for (char letra : new char[] {'a', 'b', 'c', 'd', 'e'}) {
            assertEquals(TipoResultado.FALLO, partida.probarLetra(letra));
        }
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
        assertEquals(1, partida.getIntentosRestantes());

        assertEquals(TipoResultado.FALLO, partida.probarLetra('f'));

        assertEquals(EstadoPartida.DERROTA, partida.getEstado());
        assertEquals(0, partida.getIntentosRestantes());
        assertEquals(6, partida.getErrores());
        assertEquals(List.of("S", "O", "L"), partida.getCasillas());
        assertTrue(partida.getLetrasProbadas().contains('f'));
    }

    @Test
    void noProcesaJugadasDespuesDeTerminar() {
        Partida partida = new Partida("sol");
        partida.probarLetra('s');
        partida.probarLetra('o');
        partida.probarLetra('l');

        TipoResultado resultado = partida.probarLetra('x');

        assertEquals(TipoResultado.PARTIDA_FINALIZADA, resultado);
        assertEquals(0, partida.getErrores());
        assertFalse(partida.getLetrasProbadas().contains('x'));
        assertEquals(EstadoPartida.VICTORIA, partida.getEstado());
    }

    @Test
    void normalizaLaPalabraRecibida() {
        Partida partida = new Partida("  Sol  ");

        assertEquals("sol", partida.getPalabraSecreta());
        assertEquals(List.of("_", "_", "_"), partida.getCasillas());
    }

    @Test
    void rechazaPalabrasVaciasONoAlfabeticas() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(null));
        assertThrows(IllegalArgumentException.class, () -> new Partida("   "));
        assertThrows(IllegalArgumentException.class, () -> new Partida("sol1"));
        assertThrows(IllegalArgumentException.class, () -> new Partida("dos palabras"));
    }
}
