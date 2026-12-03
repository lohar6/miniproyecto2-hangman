package com.ahorcado.vista;

import com.ahorcado.controlador.JuegoController;
import com.ahorcado.modelo.Partida;
import com.ahorcado.modelo.RegistroHistorial;
import com.ahorcado.persistencia.HistorialArchivo;
import com.ahorcado.persistencia.PalabrasArchivo;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

/**
 * Vista y controlador de la escena FXML. Traduce eventos de JavaFX en llamadas
 * al {@link JuegoController} y dibuja el {@link EstadoJuego} que este devuelve.
 */
public class VistaJuegoController implements VistaJuego {

    @FXML private BorderPane raiz;
    @FXML private TextField campoNombre;
    @FXML private Button btnNuevaPartida;
    @FXML private Button btnHistorial;
    @FXML private Label lblJugador;
    @FXML private Label lblIntentos;
    @FXML private Label lblLetrasProbadas;
    @FXML private Label lblMensaje;
    @FXML private Label lblPalabraSecreta;
    @FXML private Label lblEstadoHistorial;
    @FXML private HBox cajaVidas;
    @FXML private FlowPane panelCasillas;
    @FXML private Canvas lienzoAhorcado;
    @FXML private TableView<RegistroHistorial> tablaHistorial;
    @FXML private TableColumn<RegistroHistorial, String> colNombre;
    @FXML private TableColumn<RegistroHistorial, String> colPalabra;
    @FXML private TableColumn<RegistroHistorial, String> colResultado;
    @FXML private TableColumn<RegistroHistorial, Integer> colErrores;

    private JuegoController controlador;
    private final List<Label> vidas = new ArrayList<>();

    @FXML
    private void initialize() {
        controlador = new JuegoController(
                new PalabrasArchivo(Path.of("palabras.txt")),
                new HistorialArchivo(Path.of("historial.txt")),
                this);

        configurarTabla();
        configurarVidas();
        raiz.setFocusTraversable(true);

        Platform.runLater(() -> {
            Scene escena = raiz.getScene();
            if (escena != null) {
                // Filtro de escena: las letras se procesan sin escribir en un campo
                // ni esperar a que se pulse un botón.
                escena.addEventFilter(KeyEvent.KEY_TYPED, this::procesarTecla);
            }
            mostrarEstado(EstadoJuego.inicial());
            raiz.requestFocus();
        });
    }

    private void configurarTabla() {
        tablaHistorial.setPlaceholder(new Label("Aún no hay partidas guardadas."));
        colNombre.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().nombre()));
        colPalabra.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().palabra()));
        colResultado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().resultado()));
        colErrores.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().errores()));
        tablaHistorial.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        tablaHistorial.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(RegistroHistorial item, boolean vacio) {
                super.updateItem(item, vacio);
                getStyleClass().removeAll("fila-victoria", "fila-derrota");
                if (!vacio && item != null) {
                    if ("Victoria".equals(item.resultado())) {
                        getStyleClass().add("fila-victoria");
                    } else if ("Derrota".equals(item.resultado())) {
                        getStyleClass().add("fila-derrota");
                    }
                }
            }
        });
    }

    private void configurarVidas() {
        for (int i = 0; i < Partida.MAX_ERRORES; i++) {
            Label vida = new Label("♥");
            vida.getStyleClass().add("vida");
            cajaVidas.getChildren().add(vida);
            vidas.add(vida);
        }
    }

    private void procesarTecla(KeyEvent evento) {
        if (!controlador.hayPartidaActiva()) {
            return;
        }
        String texto = evento.getCharacter();
        if (texto == null || texto.isEmpty()) {
            return;
        }
        char caracter = texto.charAt(0);
        if (Character.isISOControl(caracter)) {
            return;
        }
        // Se consume para que la letra no se escriba en el campo de nombre.
        evento.consume();
        controlador.manejarLetra(caracter);
    }

    @FXML
    private void iniciarPartida() {
        if (controlador.iniciarPartida(campoNombre.getText())) {
            raiz.requestFocus();
        }
    }

    @FXML
    private void verHistorial() {
        controlador.verHistorial();
    }

    @Override
    public void mostrarEstado(EstadoJuego estado) {
        dibujarCasillas(estado.casillas());
        dibujarAhorcado(estado.errores());

        lblJugador.setText(estado.nombreJugador().isBlank() ? "—" : estado.nombreJugador());
        lblIntentos.setText(estado.intentosRestantes() + " / " + Partida.MAX_ERRORES);
        lblIntentos.getStyleClass().remove("intentos-bajos");
        if (estado.intentosRestantes() <= 2) {
            lblIntentos.getStyleClass().add("intentos-bajos");
        }

        for (int i = 0; i < vidas.size(); i++) {
            Label vida = vidas.get(i);
            vida.getStyleClass().remove("vida-perdida");
            if (i < estado.errores()) {
                vida.getStyleClass().add("vida-perdida");
            }
        }

        String letras = estado.letrasProbadas().stream()
                .sorted()
                .map(c -> String.valueOf(Character.toUpperCase(c)))
                .collect(Collectors.joining(" · "));
        lblLetrasProbadas.setText("Letras probadas: " + (letras.isEmpty() ? "—" : letras));

        boolean revelar = estado.revelarPalabra();
        lblPalabraSecreta.setVisible(revelar);
        lblPalabraSecreta.setManaged(revelar);
        if (revelar) {
            lblPalabraSecreta.setText("La palabra secreta era: "
                    + estado.palabraSecreta().toUpperCase());
        }

        campoNombre.setDisable(estado.partidaActiva());
        if (!estado.partidaActiva() && !estado.nombreJugador().isBlank()) {
            raiz.requestFocus();
        }
    }

    private void dibujarCasillas(List<String> casillas) {
        panelCasillas.getChildren().clear();
        if (casillas.isEmpty()) {
            Label placeholder = new Label("Las casillas de la palabra aparecerán aquí.");
            placeholder.getStyleClass().add("casillas-placeholder");
            panelCasillas.getChildren().add(placeholder);
            return;
        }

        for (String valor : casillas) {
            Label casilla = new Label(valor);
            casilla.getStyleClass().add("casilla");
            if (!"_".equals(valor)) {
                casilla.getStyleClass().add("casilla-revelada");
            }
            panelCasillas.getChildren().add(casilla);
        }
    }

    private void dibujarAhorcado(int errores) {
        GraphicsContext g = lienzoAhorcado.getGraphicsContext2D();
        double ancho = lienzoAhorcado.getWidth();
        double alto = lienzoAhorcado.getHeight();
        g.clearRect(0, 0, ancho, alto);

        g.setLineWidth(4);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setStroke(Color.web("#94a3b8"));
        g.strokeLine(20, 112, 92, 112);   // base
        g.strokeLine(48, 112, 48, 16);    // poste
        g.strokeLine(48, 16, 126, 16);    // viga
        g.strokeLine(126, 16, 126, 34);   // cuerda

        g.setStroke(Color.web("#0f172a"));
        g.setLineWidth(3);
        if (errores >= 1) {
            g.strokeOval(113, 34, 26, 26);          // cabeza
        }
        if (errores >= 2) {
            g.strokeLine(126, 60, 126, 90);         // tronco
        }
        if (errores >= 3) {
            g.strokeLine(126, 67, 108, 80);         // brazo izquierdo
        }
        if (errores >= 4) {
            g.strokeLine(126, 67, 144, 80);         // brazo derecho
        }
        if (errores >= 5) {
            g.strokeLine(126, 90, 111, 108);        // pierna izquierda
        }
        if (errores >= 6) {
            g.strokeLine(126, 90, 141, 108);        // pierna derecha
        }
    }

    @Override
    public void mostrarMensaje(String mensaje, TipoMensaje tipo) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().removeAll("mensaje-info", "mensaje-exito", "mensaje-error");
        String clase = switch (tipo) {
            case INFO -> "mensaje-info";
            case EXITO -> "mensaje-exito";
            case ERROR -> "mensaje-error";
        };
        lblMensaje.getStyleClass().add(clase);
    }

    @Override
    public void mostrarHistorial(List<RegistroHistorial> registros, String mensaje, boolean esError) {
        tablaHistorial.getItems().setAll(registros);
        lblEstadoHistorial.setText(mensaje);
        lblEstadoHistorial.getStyleClass().removeAll("mensaje-info", "mensaje-error");
        lblEstadoHistorial.getStyleClass().add(esError ? "mensaje-error" : "mensaje-info");
    }

    @Override
    public void enfocarTeclado() {
        raiz.requestFocus();
    }
}
