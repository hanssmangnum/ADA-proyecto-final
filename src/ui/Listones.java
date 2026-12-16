package ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.IntConsumer;
import javax.swing.*;
import modelo.EstadoSolicitud;

/** Listón continuo con las 4 pestañas; las abiertas muestran icono y texto, las cerradas solo el icono. */
public class Listones extends JComponent {
    private static final int SL = 23, GP = 5, ALTO = 42;
    private final Tablero tablero;
    private final Path2D[] formas = new Path2D[4];

    public Listones(Tablero tablero, IntConsumer alElegir) {
        this.tablero = tablero;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!contains(e.getPoint())) return;
                for (int i = 3; i >= 0; i--) if (formas[i] != null && formas[i].contains(e.getPoint())) { alElegir.accept(i); return; }
            }
        });
    }

    @Override public Dimension getPreferredSize() { return new Dimension(300, 16 + ALTO + 8 + 6); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        g2.setColor(Tema.HUESO);
        g2.fillRect(0, 0, getWidth(), getHeight());
        double[][] c = Tablero.celdas(getWidth() - Desplazable.BARRA, tablero.pesos);
        double y = 16;
        for (int i = 0; i < 4; i++) {
            Estilo e = Estilo.de(EstadoSolicitud.values()[i]);
            double x0 = c[i][0] - (i > 0 ? SL - GP : 0), x1 = c[i][0] + c[i][1];
            double w = x1 - x0;
            Path2D p = new Path2D.Double();
            p.moveTo(x0, y); p.lineTo(x1 - SL, y); p.lineTo(x1, y + ALTO);
            p.lineTo(i == 0 ? x0 : x0 + SL, y + ALTO);
            if (i == 0) { } 
            p.closePath();
            formas[i] = p;
            Pintura.sombra(g2, p, e.tabSombra, 3, 3);
            g2.setColor(e.tabBg);
            g2.fill(p);

            double t = Math.max(0, Math.min(1, (tablero.pesos[i] - 1) / 9.0));
            double isz = 22 - 4 * t;
            double izq = x0 + (i > 0 ? SL + 12 : 16);
            double centro = (x0 + (i > 0 ? SL : 0) + x1 - SL / 2.0) / 2 - isz / 2;
            double ix = centro + (izq - centro) * t;
            Shape clip = g2.getClip();
            g2.setClip(p);
            Iconos.dibujar(g2, Iconos.de(EstadoSolicitud.values()[i]), ix, y + (ALTO - isz) / 2, isz, e.tabTx);
            if (t > 0.35) {
                String txt = new String[]{"Pendientes", "En atención", "Resueltas", "Canceladas"}[i];
                Font f = Tema.f(14, Tema.SEMI);
                FontMetrics fm = g2.getFontMetrics(f);
                Color col = Pintura.a(e.tabTx, (int) (255 * (t - 0.35) / 0.65));
                float ty = (float) (y + (ALTO - fm.getHeight()) / 2.0 + fm.getAscent());
                Shape clip2 = new Rectangle2D.Double(x0, y, w - SL, ALTO);
                g2.setClip(clip2);
                if (e.tabTextoSombra) Pintura.textoSombra(g2, txt, f, col, (float) (ix + 18 + 8), ty);
                else Pintura.texto(g2, txt, f, col, (float) (ix + 18 + 8), ty);
            }
            g2.setClip(clip);
        }
        g2.dispose();
    }
}
