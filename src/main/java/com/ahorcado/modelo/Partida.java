package com.ahorcado.modelo;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Modelo del juego. No conoce JavaFX ni los archivos: solo aplica las reglas.
 *
 * <p>Representa la palabra secreta, las letras ya probadas y la cantidad de
 * errores. Cada letra se prueba una única vez y solo las letras incorrectas
 * nuevas descuentan un intento.</p>
 */
public class Partida {

    public static final int MAX_ERRORES = 6;

    private final String palabraSecreta;
    private final Set<Character> letrasProbadas;
    private int errores;
    private EstadoPartida estado;

    public Partida(String palabraSecreta) {
        if (palabraSecreta == null || palabraSecreta.isBlank()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía.");
        }
        String normalizada = palabraSecreta.trim().toLowerCase(Locale.ROOT);
        if (!normalizada.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("La palabra secreta solo puede contener letras.");
        }
        this.palabraSecreta = normalizada;
        this.letrasProbadas = new LinkedHashSet<>();
        this.errores = 0;
        this.estado = EstadoPartida.EN_CURSO;
    }

    /**
     * Procesa una letra tecleada.
     *
     * @return el tipo de resultado de la jugada
     */
    public TipoResultado probarLetra(char letra) {
        if (estado.estaFinalizada()) {
            return TipoResultado.PARTIDA_FINALIZADA;
        }

        char normalizada = Character.toLowerCase(letra);
        if (!Character.isLetter(normalizada)) {
            return TipoResultado.INVALIDA;
        }
        if (!letrasProbadas.add(normalizada)) {
            return TipoResultado.YA_PROBADA;
        }

        if (palabraSecreta.indexOf(normalizada) >= 0) {
            if (todasLasLetrasReveladas()) {
                estado = EstadoPartida.VICTORIA;
            }
            return TipoResultado.ACIERTO;
        }

        errores++;
        if (errores >= MAX_ERRORES) {
            estado = EstadoPartida.DERROTA;
        }
        return TipoResultado.FALLO;
    }

    /**
     * Devuelve una casilla por cada letra de la palabra. Las letras no
     * descubiertas se representan con "_" y, al finalizar, se revela todo.
     */
    public List<String> getCasillas() {
        return palabraSecreta.chars()
                .mapToObj(c -> (char) c)
                .map(letra -> estaRevelada(letra) ? String.valueOf(Character.toUpperCase(letra)) : "_")
                .collect(Collectors.toList());
    }

    private boolean estaRevelada(char letra) {
        return estado.estaFinalizada() || letrasProbadas.contains(letra);
    }

    private boolean todasLasLetrasReveladas() {
        return palabraSecreta.chars()
                .mapToObj(c -> (char) c)
                .allMatch(letrasProbadas::contains);
    }

    public boolean estaActiva() {
        return estado == EstadoPartida.EN_CURSO;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public Set<Character> getLetrasProbadas() {
        return Collections.unmodifiableSet(letrasProbadas);
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return MAX_ERRORES - errores;
    }

    public EstadoPartida getEstado() {
        return estado;
    }
}
