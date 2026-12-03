package com.ahorcado.vista;

import com.ahorcado.modelo.RegistroHistorial;
import java.util.List;

/**
 * Contrato que el controlador usa para comunicarse con la interfaz. Al
 * depender de esta interfaz, el controlador se puede probar sin JavaFX.
 */
public interface VistaJuego {

    void mostrarEstado(EstadoJuego estado);

    void mostrarMensaje(String mensaje, TipoMensaje tipo);

    void mostrarHistorial(List<RegistroHistorial> registros, String mensaje, boolean esError);

    void enfocarTeclado();
}
