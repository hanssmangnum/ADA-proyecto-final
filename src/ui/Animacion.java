package ui;

import java.awt.Toolkit;
import javax.swing.Timer;

/**
 * Animación por TIEMPO, no por cuadros: en cada tic se calcula cuánto tiempo pasó desde el inicio,
 * así que si un cuadro llega tarde la posición igual es la correcta (no hay saltos).
 * El avance se suaviza (arranca y frena despacio).
 */
public final class Animacion {
    /** Recibe el avance ya suavizado, de 0 a 1. */
    public interface Paso { void en(double t); }

    private final int duracionMs;
    private final Paso paso;
    private final Timer timer;
    private Runnable alTerminar = () -> { };
    private long inicio;

    public Animacion(int duracionMs, Paso paso) {
        this.duracionMs = duracionMs;
        this.paso = paso;
        this.timer = new Timer(15, e -> tic());
        this.timer.setCoalesce(true);
    }

    public Animacion alTerminar(Runnable r) { this.alTerminar = r; return this; }

    public void iniciar() {
        inicio = System.nanoTime();
        timer.start();
        tic();
    }

    public void detener() { timer.stop(); }

    private void tic() {
        double t = Math.min(1, (System.nanoTime() - inicio) / 1e6 / duracionMs);
        paso.en(suave(t));
        Toolkit.getDefaultToolkit().sync(); // entrega el cuadro ya, sin esperar al sistema
        if (t >= 1) {
            timer.stop();
            alTerminar.run();
        }
    }

    /** Ease-in-out cúbico. */
    public static double suave(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }
}
