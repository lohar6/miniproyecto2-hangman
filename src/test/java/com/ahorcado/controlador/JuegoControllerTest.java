package com.ahorcado.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ahorcado.modelo.EstadoPartida;
import com.ahorcado.modelo.RegistroHistorial;
import com.ahorcado.modelo.TipoResultado;
import com.ahorcado.persistencia.ArchivoHistorialException;
import com.ahorcado.persistencia.ArchivoPalabrasException;
import com.ahorcado.persistencia.RepositorioHistorial;
import com.ahorcado.persistencia.RepositorioPalabras;
import com.ahorcado.vista.EstadoJuego;
import com.ahorcado.vista.TipoMensaje;
import com.ahorcado.vista.VistaJuego;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JuegoControllerTest {

    private VistaFake vista;
    private HistorialFake historial;
    private PalabrasFake palabras;
    private JuegoController controlador;

    @BeforeEach
    void preparar() {
        vista = new VistaFake();
        historial = new HistorialFake();
        palabras = new PalabrasFake(List.of("palabra"));
        controlador = new JuegoController(palabras, historial, vista, new Random(7));
    }

    @Test
    void rechazaNombreVacio() {
        assertFalse(controlador.iniciarPartida("   "));

        assertTrue(vista.mensaje.contains("no puede estar vacío"));
        assertEquals(TipoMensaje.ERROR, vista.tipo);
        assertEquals(0, palabras.llamadasCargar);
        assertEquals(null, controlador.getPartida());
    }

    @Test
    void rechazaNombreConComa() {
        assertFalse(controlador.iniciarPartida("Ana, María"));

        assertTrue(vista.mensaje.contains("comas"));
        assertEquals(0, palabras.llamadasCargar);
    }

    @Test
    void iniciaPartidaConCasillasVaciasYSeisIntentos() {
        assertTrue(controlador.iniciarPartida("  Sara  "));

        assertNotNull(vista.estado);
        assertEquals("Sara", vista.estado.nombreJugador());
        assertEquals(7, vista.estado.casillas().size());
        assertTrue(vista.estado.casillas().stream().allMatch("_"::equals));
        assertEquals(6, vista.estado.intentosRestantes());
        assertEquals(0, vista.estado.errores());
        assertTrue(vista.estado.partidaActiva());
        assertTrue(controlador.hayPartidaActiva());
        assertEquals(1, vista.enfoques);
    }

    @Test
    void revelaTodasLasPosicionesDeLaLetraAcertada() {
        controlador.iniciarPartida("Sara");

        TipoResultado resultado = controlador.manejarLetra('a');

        assertEquals(TipoResultado.ACIERTO, resultado);
        assertEquals(List.of("_", "A", "_", "A", "_", "_", "A"), vista.estado.casillas());
        assertEquals(6, vista.estado.intentosRestantes());
        assertTrue(vista.mensaje.contains("está en la palabra"));
    }

    @Test
    void letraIncorrectaDescuentaYRepetidaNoDescuenta() {
        controlador.iniciarPartida("Sara");

        controlador.manejarLetra('z');
        assertEquals(5, vista.estado.intentosRestantes());
        assertEquals(1, vista.estado.errores());

        TipoResultado repetida = controlador.manejarLetra('z');

        assertEquals(TipoResultado.YA_PROBADA, repetida);
        assertEquals(5, vista.estado.intentosRestantes());
        assertEquals(1, vista.estado.errores());
        assertTrue(vista.mensaje.contains("ya fue probada"));
    }

    @Test
    void datoInvalidoNoDescuentaIntento() {
        controlador.iniciarPartida("Sara");

        TipoResultado resultado = controlador.manejarLetra('1');

        assertEquals(TipoResultado.INVALIDA, resultado);
        assertEquals(6, vista.estado.intentosRestantes());
        assertEquals(0, vista.estado.errores());
        assertTrue(vista.mensaje.contains("Entrada inválida"));
    }

    @Test
    void victoriaGuardaUnaSolaLineaYNoProcesaMasJugadas() {
        palabras.palabras = List.of("sol");
        controlador.iniciarPartida("Sara");

        controlador.manejarLetra('s');
        controlador.manejarLetra('o');
        controlador.manejarLetra('l');

        assertEquals(EstadoPartida.VICTORIA, vista.estado.estado());
        assertFalse(vista.estado.partidaActiva());
        assertEquals(List.of("S", "O", "L"), vista.estado.casillas());
        assertTrue(vista.mensaje.contains("Victoria"));
        assertEquals(1, historial.llamadasAgregar);
        assertEquals(1, historial.registros.size());
        assertEquals(new RegistroHistorial("Sara", "sol", "Victoria", 0), historial.registros.get(0));

        TipoResultado despues = controlador.manejarLetra('x');

        assertEquals(TipoResultado.PARTIDA_FINALIZADA, despues);
        assertEquals(1, historial.llamadasAgregar);
        assertEquals(1, historial.registros.size());
    }

    @Test
    void derrotaAlSextoErrorGuardaElRegistro() {
        palabras.palabras = List.of("sol");
        controlador.iniciarPartida("Luis");

        for (char letra : new char[] {'a', 'b', 'c', 'd', 'e'}) {
            controlador.manejarLetra(letra);
        }
        assertEquals(1, vista.estado.intentosRestantes());

        controlador.manejarLetra('f');

        assertEquals(EstadoPartida.DERROTA, vista.estado.estado());
        assertEquals(0, vista.estado.intentosRestantes());
        assertTrue(vista.mensaje.contains("Derrota"));
        assertEquals(List.of("S", "O", "L"), vista.estado.casillas());
        assertEquals(1, historial.registros.size());
        assertEquals(new RegistroHistorial("Luis", "sol", "Derrota", 6), historial.registros.get(0));

        controlador.manejarLetra('x');
        assertEquals(1, historial.llamadasAgregar);
    }

    @Test
    void siFallaElGuardadoMantieneVisibleElResultado() {
        palabras.palabras = List.of("sol");
        historial.fallaAlGuardar = true;
        controlador.iniciarPartida("Sara");

        controlador.manejarLetra('s');
        controlador.manejarLetra('o');
        controlador.manejarLetra('l');

        assertEquals(EstadoPartida.VICTORIA, vista.estado.estado());
        assertEquals(List.of("S", "O", "L"), vista.estado.casillas());
        assertTrue(vista.mensaje.contains("Victoria"));
        assertTrue(vista.mensaje.contains("No se pudo guardar"));
        assertEquals(TipoMensaje.ERROR, vista.tipo);
        assertEquals(1, historial.llamadasAgregar);
    }

    @Test
    void nuevaPartidaReiniciaCasillasLetrasEIntentos() {
        controlador.iniciarPartida("Sara");
        controlador.manejarLetra('z');
        controlador.manejarLetra('a');

        assertTrue(controlador.iniciarPartida("Sara"));

        assertEquals(6, vista.estado.intentosRestantes());
        assertEquals(0, vista.estado.errores());
        assertTrue(vista.estado.letrasProbadas().isEmpty());
        assertTrue(vista.estado.casillas().stream().allMatch("_"::equals));
    }

    @Test
    void dosPartidasAgreganDosLineasSinBorrarLaPrimera() {
        palabras.palabras = List.of("sol");

        controlador.iniciarPartida("Sara");
        controlador.manejarLetra('s');
        controlador.manejarLetra('o');
        controlador.manejarLetra('l');

        controlador.iniciarPartida("Luis");
        controlador.manejarLetra('s');
        controlador.manejarLetra('o');
        controlador.manejarLetra('l');

        assertEquals(2, historial.registros.size());
        assertEquals("Sara", historial.registros.get(0).nombre());
        assertEquals("Luis", historial.registros.get(1).nombre());
    }

    @Test
    void informaCuandoNoExisteElHistorial() {
        historial.existe = false;

        controlador.verHistorial();

        assertTrue(vista.mensajeHistorial.contains("no hay partidas guardadas"));
        assertTrue(vista.historial.isEmpty());
        assertFalse(vista.errorHistorial);
    }

    @Test
    void muestraLosRegistrosDelHistorial() {
        historial.registros.add(new RegistroHistorial("Sara", "palabra", "Victoria", 2));
        historial.registros.add(new RegistroHistorial("Luis", "sol", "Derrota", 6));

        controlador.verHistorial();

        assertEquals(2, vista.historial.size());
        assertTrue(vista.mensajeHistorial.contains("2 partida"));
    }

    @Test
    void informaSiNoPuedeLeerElHistorial() {
        historial.fallaAlLeer = true;

        controlador.verHistorial();

        assertTrue(vista.mensajeHistorial.contains("No se pudo leer"));
        assertTrue(vista.errorHistorial);
        assertTrue(vista.historial.isEmpty());
    }

    @Test
    void informaSiPalabrasTxtNoSePuedeCargar() {
        palabras.error = new ArchivoPalabrasException("No se encontró el archivo palabras.txt.");

        assertFalse(controlador.iniciarPartida("Sara"));

        assertTrue(vista.mensaje.contains("No se pudo iniciar la partida"));
        assertEquals(TipoMensaje.ERROR, vista.tipo);
    }

    @Test
    void informaSiLaListaDePalabrasEstaVacia() {
        palabras.palabras = List.of();

        assertFalse(controlador.iniciarPartida("Sara"));

        assertTrue(vista.mensaje.contains("No hay palabras disponibles"));
    }

    @Test
    void noPermiteJugarSinIniciarPartida() {
        assertEquals(TipoResultado.PARTIDA_FINALIZADA, controlador.manejarLetra('a'));
        assertTrue(vista.mensaje.contains("Primero"));
    }

    // ------------------------------------------------------------------
    // Dobles de prueba
    // ------------------------------------------------------------------

    private static final class PalabrasFake implements RepositorioPalabras {

        private List<String> palabras;
        private ArchivoPalabrasException error;
        private int llamadasCargar;

        private PalabrasFake(List<String> palabras) {
            this.palabras = palabras;
        }

        @Override
        public List<String> cargar() throws ArchivoPalabrasException {
            llamadasCargar++;
            if (error != null) {
                throw error;
            }
            return palabras;
        }
    }

    private static final class HistorialFake implements RepositorioHistorial {

        private final List<RegistroHistorial> registros = new ArrayList<>();
        private boolean existe = true;
        private boolean fallaAlGuardar;
        private boolean fallaAlLeer;
        private int llamadasAgregar;

        @Override
        public void agregar(RegistroHistorial registro) throws ArchivoHistorialException {
            llamadasAgregar++;
            if (fallaAlGuardar) {
                throw new ArchivoHistorialException("disco lleno");
            }
            registros.add(registro);
        }

        @Override
        public List<RegistroHistorial> leer() throws ArchivoHistorialException {
            if (fallaAlLeer) {
                throw new ArchivoHistorialException("archivo bloqueado");
            }
            return new ArrayList<>(registros);
        }

        @Override
        public boolean existe() {
            return existe;
        }
    }

    private static final class VistaFake implements VistaJuego {

        private EstadoJuego estado;
        private String mensaje = "";
        private TipoMensaje tipo;
        private List<RegistroHistorial> historial = List.of();
        private String mensajeHistorial = "";
        private boolean errorHistorial;
        private int enfoques;

        @Override
        public void mostrarEstado(EstadoJuego estado) {
            this.estado = estado;
        }

        @Override
        public void mostrarMensaje(String mensaje, TipoMensaje tipo) {
            this.mensaje = mensaje;
            this.tipo = tipo;
        }

        @Override
        public void mostrarHistorial(List<RegistroHistorial> registros, String mensaje, boolean esError) {
            this.historial = registros;
            this.mensajeHistorial = mensaje;
            this.errorHistorial = esError;
        }

        @Override
        public void enfocarTeclado() {
            enfoques++;
        }
    }
}
