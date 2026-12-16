package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import modelo.TipoRequerimiento;

/** Panel hundido con los 4 tipos; el elegido es un listón negro con diagonal. */
public class PanelTipos extends JComponent {
    private static final int FILA = 36, ALTO_LISTON = 30;
    private int sel;

    public PanelTipos() {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!contains(e.getPoint())) return;
                int i = (e.getY() - 4) / FILA;
                if (i >= 0 && i < TipoRequerimiento.values().length) { sel = i; repaint(); }
            }
        });
    }

    public TipoRequerimiento getTipo() { return TipoRequerimiento.values()[sel]; }

    @Override public Dimension getPreferredSize() { return new Dimension(200, FILA * 4 + 8 + 3); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int h = getHeight() - 3, w = getWidth();
        Shape fondo = Pintura.rr(0, 0, w, h, 12);
        g2.setColor(Tema.HUESO_CLARO);
        g2.fill(fondo);
        g2.setClip(fondo);
        Font n = Tema.f(13, Tema.REGULAR), b = Tema.f(13, Tema.NEGRITA);
        TipoRequerimiento[] ts = TipoRequerimiento.values();
        for (int i = 0; i < ts.length; i++) {
            int y = 4 + i * FILA;
            FontMetrics fm = g2.getFontMetrics(i == sel ? b : n);
            float ty = y + (FILA - fm.getHeight()) / 2f + fm.getAscent();
            if (i == sel) {
                double lw = w * 0.88;
                Pintura.liston(g2, 0, y + (FILA - ALTO_LISTON) / 2.0, lw, ALTO_LISTON, 18, 5, Tema.NEGRO);
                Pintura.texto(g2, Textos.tipo(ts[i]), b, Tema.HUESO_CLARO, 14, ty);
            } else {
                Pintura.texto(g2, Textos.tipo(ts[i]), n, Tema.NEGRO, 14, ty);
            }
        }
        g2.setClip(null);
        Pintura.hundido(g2, fondo, Tema.c(143, 134, 114, .55), 3, 2);
        g2.dispose();
    }
}
