package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.function.IntConsumer;
import javax.swing.*;

/** Las 4 opciones del menú; la activa es un listón naranja pegado a la izquierda. */
public class MenuLateral extends JComponent {
    public static final String[] OPCIONES = {"Nueva solicitud", "Buscar", "Atención", "Resumen"};
    private static final int FILA = 64, ALTO = 38, SL = 23, T = 5;
    private int sel;

    public MenuLateral(IntConsumer alElegir) {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!contains(e.getPoint())) return;
                int y0 = (getHeight() - FILA * 4) / 2;
                int i = (e.getY() - y0) / FILA;
                if (e.getY() >= y0 && i >= 0 && i < 4) alElegir.accept(i);
            }
        });
    }

    public void setSeleccion(int i) { sel = i; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int y0 = (getHeight() - FILA * 4) / 2;
        for (int i = 0; i < 4; i++) {
            int y = y0 + i * FILA;
            String o = OPCIONES[i];
            if (i == sel) {
                Font fb = Tema.f(14, Tema.NEGRITA);
                double w = Math.max(getWidth() * 0.82, Pintura.ancho(fb, o) + 14 + SL + 10), top = y + (FILA - ALTO) / 2.0;
                w = Math.min(w, getWidth() - T);
                Pintura.liston(g2, 0, top, w, ALTO, SL, T, Tema.NARANJA);
                Font f = fb;
                FontMetrics fm = g2.getFontMetrics(f);
                Pintura.textoSombra(g2, o, f, Tema.BLANCO, 14, (float) (top + (ALTO - fm.getHeight()) / 2.0 + fm.getAscent()));
            } else {
                Font f = Tema.f(13, Tema.REGULAR);
                FontMetrics fm = g2.getFontMetrics(f);
                Pintura.texto(g2, o, f, Tema.NEGRO, 14, y + (FILA - fm.getHeight()) / 2f + fm.getAscent());
            }
        }
        g2.dispose();
    }
}
