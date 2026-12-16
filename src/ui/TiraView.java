package ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import modelo.Solicitud;

/** Tira angosta (id + tipo) de las solicitudes que esperan detrás del primer ticket. Mide 52 de alto; solo se ven 32. */
public class TiraView extends JComponent {
    public static final int ALTO = 52, VISIBLE = 32;
    private final Solicitud s;
    private final Estilo e;
    private final Color fondoPanel;

    public TiraView(Solicitud s, Color fondoPanel) {
        this.s = s; this.e = Estilo.de(s.getEstado()); this.fondoPanel = fondoPanel;
    }

    @Override public Dimension getPreferredSize() { return new Dimension(260, ALTO); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int W = getWidth(), y0 = 4;
        Shape card = Pintura.rr(0, y0, W, ALTO - y0, 14);
        Pintura.sombra(g2, card, e.sombra, 3, -3);
        g2.setColor(e.fondo);
        g2.fill(card);
        g2.setClip(card);
        g2.setColor(fondoPanel);
        g2.fill(new Ellipse2D.Double(TicketView.ST - 8, y0 - 7, 14, 14));
        g2.setColor(e.linea);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g2.draw(new Line2D.Double(TicketView.ST - 1, y0 + 8, TicketView.ST - 1, y0 + VISIBLE - 4));
        g2.setClip(null);
        Font fi = Tema.f(14, Tema.SEMI), fs = Tema.f(12, Tema.REGULAR);
        FontMetrics fm = g2.getFontMetrics(fi);
        float by = y0 + VISIBLE / 2f + fm.getAscent() / 2f - 2;
        String id = Textos.id(s.getId());
        Pintura.texto(g2, id, fi, e.txt, 10, by);
        if (e.tachado) {
            g2.setColor(e.txt);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new Line2D.Double(10, by - fm.getAscent() / 2f + 1, 10 + fm.stringWidth(id), by - fm.getAscent() / 2f + 1));
        }
        g2.setClip(new Rectangle(TicketView.ST + 6, 0, W - TicketView.ST - 12, getHeight()));
        FontMetrics f2 = g2.getFontMetrics(fs);
        Pintura.texto(g2, Textos.tipo(s.getTipo()), fs, e.sub, TicketView.ST + 12, y0 + VISIBLE / 2f + f2.getAscent() / 2f - 2);
        g2.dispose();
    }
}
