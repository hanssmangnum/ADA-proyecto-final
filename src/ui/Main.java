package ui;

import javax.swing.*;
import logica.AdaptadorGestor;
import logica.GestorSoporte;
import logica.ServicioSoporte;

/** Arranque. Para usar el motor real, cambiar la línea del servicio (ver README). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ServicioSoporte servicio = new AdaptadorGestor(new GestorSoporte());
            new VentanaPrincipal(servicio).setVisible(true);
        });
    }
}
