package ui;

import java.awt.*;
import javax.swing.*;

/** Panel redondeado: plano, con sombra por fuera (deja 6px abajo) o hundido. */
public class Superficie extends JPanel {
    public enum Modo { PLANO, SOMBRA, HUNDIDO }
    public static final int PIE = 6;

    private Color fondo, color;
    private final int radio;
    private final Modo modo;

    public Superficie(Color fondo, int radio, Modo modo, Color color) {
        super(null);
        this.fondo = fondo; this.radio = radio; this.modo = modo; this.color = color;
        setOpaque(false);
    }

    public void setFondo(Color c) { fondo = c; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int h = getHeight() - (modo == Modo.SOMBRA ? PIE : 0);
        Shape s = Pintura.rr(0, 0, getWidth(), h, radio);
        if (modo == Modo.SOMBRA) Pintura.sombra(g2, s, color, 4, 4);
        g2.setColor(fondo);
        g2.fill(s);
        if (modo == Modo.HUNDIDO) Pintura.hundido(g2, s, color, 4, 2);
        g2.dispose();
    }
}
