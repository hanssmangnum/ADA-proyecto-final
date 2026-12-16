package ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

/** Silueta de ticket vacío (antes de crear el primero). */
public class TicketVacio extends JComponent implements Pila.AlturaPorAncho {
    @Override public int alturaPara(int ancho) { return 150; }
    @Override public Dimension getPreferredSize() { return new Dimension(320, 150); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int W = getWidth(), H = 147;
        Shape s = Pintura.rr(0, 0, W, H, 14);
        g2.setColor(Pintura.a(Tema.HUESO_CLARO, 115));
        g2.fill(s);
        Pintura.hundido(g2, s, Tema.c(143, 134, 114, .55), 4, 2);
        g2.setClip(s);
        g2.setColor(Tema.HUESO);
        g2.fill(new Ellipse2D.Double(TicketView.ST - 8, -7, 14, 14));
        g2.fill(new Ellipse2D.Double(TicketView.ST - 8, H - 7, 14, 14));
        g2.setColor(Tema.c(0xC9C2B2));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g2.draw(new Line2D.Double(TicketView.ST - 1, 12, TicketView.ST - 1, H - 12));
        g2.dispose();
    }
}
