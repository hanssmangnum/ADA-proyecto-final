package ui;

import java.awt.*;
import javax.swing.*;

/** Las 4 columnas lado a lado; los pesos (anchos) los anima VistaAtencion. */
public class Tablero extends JPanel implements Scrollable {
    public static final int PAD = 8;
    final double[] pesos = {10, 10, 1, 1};
    final ColumnaEstado[] cols;

    public Tablero(ColumnaEstado[] cols) {
        super(null);
        this.cols = cols;
        setOpaque(false);
        for (ColumnaEstado c : cols) add(c);
    }

    /** Celdas {x, ancho} de cada columna dentro de un ancho total. */
    public static double[][] celdas(int ancho, double[] pesos) {
        double suma = 0;
        for (double p : pesos) suma += p;
        double total = ancho - 2 * PAD, x = PAD;
        double[][] r = new double[4][2];
        for (int i = 0; i < 4; i++) { r[i][0] = x; r[i][1] = total * pesos[i] / suma; x += r[i][1]; }
        return r;
    }

    @Override public void doLayout() {
        double[][] c = celdas(getWidth(), pesos);
        for (int i = 0; i < 4; i++) {
            int x0 = (int) Math.round(c[i][0]) + 4, x1 = (int) Math.round(c[i][0] + c[i][1]) - 4;
            cols[i].setBounds(x0, 0, Math.max(10, x1 - x0), getHeight() - 16);
        }
    }

    @Override public Dimension getPreferredSize() {
        Container p = getParent();
        int w = (p instanceof JViewport) ? p.getWidth() : Math.max(getWidth(), 600);
        double[][] c = celdas(w, pesos);
        int h = ColumnaEstado.MIN_ALTO;
        for (int i = 0; i < 4; i++) {
            int cw = (int) c[i][1] - 8;
            if (cw < ColumnaEstado.UMBRAL) cw = Math.max(300, (int) ((w - 2 * PAD) * 10 / 22.0) - 8);
            h = Math.max(h, cols[i].alturaNecesaria(cw));
        }
        return new Dimension(w, h + 16);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
