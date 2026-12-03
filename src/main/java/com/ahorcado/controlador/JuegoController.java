package com.ahorcado.controlador;

import com.ahorcado.modelo.EstadoPartida;
import com.ahorcado.modelo.Partida;
import com.ahorcado.modelo.RegistroHistorial;
import com.ahorcado.modelo.TipoResultado;
import com.ahorcado.persistencia.ArchivoHistorialException;
import com.ahorcado.persistencia.ArchivoPalabrasException;
import com.ahorcado.persistencia.RepositorioHistorial;
import com.ahorcado.persistencia.RepositorioPalabras;
import com.ahorcado.vista.EstadoJuego;
import com.ahorcado.vista.TipoMensaje;
import com.ahorcado.vista.VistaJuego;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Controlador de la aplicación. Coordina el modelo, la persistencia y la vista.
 * No contiene código JavaFX, por lo que sus reglas se pueden probar con JUnit.
 */
public class JuegoController {

    private final RepositorioPalabras repositorioPalabras;
    private final RepositorioHistorial repositorioHistorial;
    private final VistaJuego vista;
    private final Random random;

    private Partida partida;
    private String nombreJugador = "";
    private boolean registroGuardado;

    public JuegoController(RepositorioPalabras repositorioPalabras,
                           RepositorioHistorial repositorioHistorial,
                           VistaJuego vista) {
        this(repositorioPalabras, repositorioHistorial, vista, new Random());
    }

    public JuegoController(RepositorioPalabras repositorioPalabras,
                           RepositorioHistorial repositorioHistorial,
                           VistaJuego vista,
                           Random random) {
        this.repositorioPalabras = repositorioPalabras;
        this.repositorioHistorial = repositorioHistorial;
        this.vista = vista;
        this.random = random;
    }

    /**
     * Valida el nombre, carga palabras.txt y comienza una partida nueva.
     *
     * @return true si la partida se inició
     */
    public boolean iniciarPartida(String nombre) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (nombreLimpio.isEmpty()) {
            vista.mostrarMensaje("El nombre del jugador no puede estar vacío.", TipoMensaje.ERROR);
            return false;
        }
        if (nombreLimpio.contains(",")) {
            vista.mostrarMensaje("El nombre del jugador no puede contener comas.", TipoMensaje.ERROR);
            return false;
        }

        List<String> palabras;
        try {
            palabras = repositorioPalabras.cargar();
        } catch (ArchivoPalabrasException e) {
            vista.mostrarMensaje("No se pudo iniciar la partida. " + e.getMessage(), TipoMensaje.ERROR);
            return false;
        }

        if (palabras == null || palabras.isEmpty()) {
            vista.mostrarMensaje("No hay palabras disponibles en palabras.txt.", TipoMensaje.ERROR);
            return false;
        }

        String palabraElegida = palabras.get(random.nextInt(palabras.size()));
        partida = new Partida(palabraElegida);
        nombreJugador = nombreLimpio;
        registroGuardado = false;

        vista.mostrarEstado(estadoActual());
        vista.mostrarMensaje("¡Partida iniciada! Teclea una letra de la A a la Z.", TipoMensaje.INFO);
        vista.enfocarTeclado();
        return true;
    }

    /**
     * Procesa una letra tecleada. Devuelve el resultado para facilitar las
     * pruebas; la vista se actualiza mediante {@link VistaJuego}.
     */
    public TipoResultado manejarLetra(char letra) {
        if (partida == null) {
            vista.mostrarMensaje("Primero escribe tu nombre y pulsa Nueva partida.", TipoMensaje.INFO);
            return TipoResultado.PARTIDA_FINALIZADA;
        }
        if (!partida.estaActiva()) {
            vista.mostrarMensaje("La partida ya terminó. Pulsa Nueva partida para jugar otra vez.", TipoMensaje.INFO);
            return TipoResultado.PARTIDA_FINALIZADA;
        }

        TipoResultado resultado = partida.probarLetra(letra);
        String letraMayuscula = String.valueOf(Character.toUpperCase(letra));

        if (partida.getEstado().estaFinalizada()) {
            String mensajeResultado = partida.getEstado() == EstadoPartida.VICTORIA
                    ? "¡Victoria! Descubriste la palabra «" + partida.getPalabraSecreta().toUpperCase(Locale.ROOT)
                            + "» con " + partida.getErrores() + " error(es)."
                    : "Derrota. Se agotaron los " + Partida.MAX_ERRORES + " intentos. La palabra era «"
                            + partida.getPalabraSecreta().toUpperCase(Locale.ROOT) + "».";

            String errorGuardado = guardarResultadoUnaVez();
            vista.mostrarEstado(estadoActual());
            if (errorGuardado == null) {
                vista.mostrarMensaje(mensajeResultado, TipoMensaje.EXITO);
            } else {
                // El resultado de la partida debe seguir visible aunque falle el guardado.
                vista.mostrarMensaje(mensajeResultado + " " + errorGuardado, TipoMensaje.ERROR);
            }
            return resultado;
        }

        String mensaje = switch (resultado) {
            case ACIERTO -> "¡Bien! La letra «" + letraMayuscula + "» está en la palabra.";
            case FALLO -> "La letra «" + letraMayuscula + "» no está en la palabra. Te quedan "
                    + partida.getIntentosRestantes() + " intento(s).";
            case YA_PROBADA -> "La letra «" + letraMayuscula + "» ya fue probada. No se descuenta ningún intento.";
            case INVALIDA -> "Entrada inválida: «" + letraMayuscula
                    + "» no es una letra. No se descuenta ningún intento.";
            case PARTIDA_FINALIZADA -> "La partida ya terminó.";
        };

        vista.mostrarEstado(estadoActual());
        TipoMensaje tipo = switch (resultado) {
            case ACIERTO -> TipoMensaje.EXITO;
            case FALLO, YA_PROBADA -> TipoMensaje.INFO;
            case INVALIDA, PARTIDA_FINALIZADA -> TipoMensaje.ERROR;
        };
        vista.mostrarMensaje(mensaje, tipo);
        return resultado;
    }

    /**
     * Guarda el resultado exactamente una vez por partida.
     *
     * @return null si se guardó; un mensaje de error si falló
     */
    private String guardarResultadoUnaVez() {
        if (registroGuardado) {
            return null;
        }
        registroGuardado = true;

        RegistroHistorial registro = new RegistroHistorial(
                nombreJugador,
                partida.getPalabraSecreta(),
                partida.getEstado().getEtiqueta(),
                partida.getErrores());
        try {
            repositorioHistorial.agregar(registro);
            return null;
        } catch (ArchivoHistorialException e) {
            return "No se pudo guardar el resultado en historial.txt: " + e.getMessage();
        }
    }

    /** Lee historial.txt y entrega los registros a la vista. */
    public void verHistorial() {
        try {
            if (!repositorioHistorial.existe()) {
                vista.mostrarHistorial(
                        List.of(),
                        "Aún no existe historial.txt: no hay partidas guardadas.",
                        false);
                return;
            }

            List<RegistroHistorial> registros = repositorioHistorial.leer();
            if (registros.isEmpty()) {
                vista.mostrarHistorial(
                        registros,
                        "historial.txt está vacío: no hay partidas guardadas.",
                        false);
            } else {
                vista.mostrarHistorial(
                        registros,
                        "Se cargaron " + registros.size() + " partida(s) del historial.",
                        false);
            }
        } catch (ArchivoHistorialException e) {
            vista.mostrarHistorial(
                    List.of(),
                    "No se pudo leer historial.txt: " + e.getMessage(),
                    true);
        }
    }

    public boolean hayPartidaActiva() {
        return partida != null && partida.estaActiva();
    }

    public Partida getPartida() {
        return partida;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    private EstadoJuego estadoActual() {
        if (partida == null) {
            return EstadoJuego.inicial();
        }
        return new EstadoJuego(
                nombreJugador,
                partida.getCasillas(),
                partida.getLetrasProbadas(),
                partida.getErrores(),
                partida.getIntentosRestantes(),
                partida.getEstado(),
                partida.estaActiva(),
                partida.getPalabraSecreta());
    }
}
