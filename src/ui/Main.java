package ui;

import javax.swing.*;
import logica.AdaptadorGestor;
import logica.GestorSoporte;
import logica.ServicioSoporte;

/** Arranque: crea el motor (GestorSoporte), lo conecta con el adaptador y abre la ventana. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ServicioSoporte servicio = new AdaptadorGestor(new GestorSoporte());
            // Por defecto carga datos de ejemplo. Para arrancar vacío: argumento --vacio
            if (!(args.length > 0 && args[0].equals("--vacio"))) {
                try { DatosEjemplo.cargar(servicio); } catch (Exception e) { System.err.println("No se pudieron cargar los datos: " + e.getMessage()); }
            }
            new VentanaPrincipal(servicio).setVisible(true);
        });
    }
}
