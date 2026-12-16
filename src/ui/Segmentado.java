package ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.IntConsumer;
import javax.swing.*;

/** Barra de opciones hundida; la elegida sube con el color de su estado (o naranja). */
public class Segmentado extends JComponent {
    private final String[] ops;
    private final Estilo[] estilos;   // null = todas naranja
    private int sel;
    private final IntConsumer alCambiar;
    private final Rectangle[] zonas;

    public Segmentado(String[] ops, Estilo[] estilos, int sel, IntConsumer alCambiar) {
        this.ops = ops; this.estilos = estilos; this.sel = sel; this.alCambiar = alCambiar;
        zonas = new Rectangle[ops.length];
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!contains(e.getPoint())) return;
                for (int i = 0; i < zonas.length; i++) {
                    if (zonas[i] != null && zonas[i].contains(e.getPoint())) { Segmentado.this.sel = i; repaint(); alCambiar.accept(i); return; }
                }
            }
        });
    }

    @Override public Dimension getPreferredSize() {
        Font f = Tema.f(13, Tema.SEMI);
        int w = 8 + (ops.length - 1) * 4;
        for (String o : ops) w += Pintura.ancho(f, o) + 24;
        return new Dimension(w, 6 + 8 + Pintura.fm(f).getHeight() + 8);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int h = getHeight() - 3;
        Shape fondo = Pintura.rr(0, 0, getWidth(), h, 12);
        g2.setColor(Tema.HUESO_CLARO);
        g2.fill(fondo);
        Pintura.hundido(g2, fondo, Tema.c(143, 134, 114, .5), 3, 2);
        Font f = Tema.f(13, Tema.SEMI);
        FontMetrics fm = g2.getFontMetrics(f);
        int x = 4;
        for (int i = 0; i < ops.length; i++) {
            int w = fm.stringWidth(ops[i]) + 24;
            zonas[i] = new Rectangle(x, 4, w, h - 8);
            boolean a = i == sel;
            Color bg = Tema.NARANJA, tx = Tema.BLANCO, sh = Tema.SOMBRA_NARANJA; boolean ts = true;
            if (estilos != null) { bg = estilos[i].segBg; tx = estilos[i].segTx; sh = estilos[i].segSombra; ts = estilos[i].tabTextoSombra; }
            float ty = 4 + (h - 8 - fm.getHeight()) / 2f + fm.getAscent();
            if (a) {
                Shape s = Pintura.rr(x, 4, w, h - 8, 9);
                Pintura.sombra(g2, s, sh, 3, 3);
                g2.setColor(bg);
                g2.fill(s);
                if (ts) Pintura.textoSombra(g2, ops[i], f, tx, x + 12, ty); else Pintura.texto(g2, ops[i], f, tx, x + 12, ty);
            } else {
                Pintura.texto(g2, ops[i], Tema.f(13, Tema.REGULAR), Tema.TEXTO2, x + 12, ty);
            }
            x += w + 4;
        }
        g2.dispose();
    }
}
