package com.ahorcado.app;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación JavaFX.
 */
public class AhorcadoApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                AhorcadoApp.class.getResource("/com/ahorcado/vista/ahorcado.fxml"));
        Scene escena = new Scene(loader.load(), 1200, 620);
        escena.getStylesheets().add(
                AhorcadoApp.class.getResource("/com/ahorcado/vista/estilos.css").toExternalForm());

        stage.setTitle("Hangman · Miniproyecto 2");
        stage.setMinWidth(1024);
        stage.setMinHeight(600);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
