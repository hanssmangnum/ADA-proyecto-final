package ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Marco con pestaña de carpeta arriba a la izquierda (borde derecho en diagonal). */
public class Carpeta extends JPanel {
    public static final int TH = 30;
    private String titulo;

    public Carpeta(String titulo) {
        super(new BorderLayout());
        this.titulo = titulo;
        setOpaque(false);
        setBorder(new EmptyBorder(TH, 0, Superficie.PIE + 2, 0));
    }

    public void setTitulo(String t) { titulo = t; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int w = getWidth(), h = getHeight() - Superficie.PIE - 2;
        Font f = Tema.f(13, Tema.SEMI);
        int tw = Pintura.ancho(f, titulo) + 14 + 34;
        Area cuerpo = new Area(Pintura.rr(0, TH, w, h - TH, 14));
        cuerpo.add(new Area(new Rectangle2D.Double(0, TH, 20, 20)));
        Pintura.sombra(g2, cuerpo, Tema.c(120, 114, 100, .45), 5, 7);
        g2.setColor(Tema.HUESO);
        g2.fill(cuerpo);
        Path2D diag = new Path2D.Double();
        diag.moveTo(0, 0); diag.lineTo(tw * 0.74, 0); diag.lineTo(tw, TH + 1); diag.lineTo(0, TH + 1); diag.closePath();
        Area tab = new Area(diag);
        tab.intersect(new Area(Pintura.rr(0, 0, tw + 4, TH + 30, 10)));
        g2.fill(tab);
        Pintura.texto(g2, titulo, f, Tema.NEGRO, 14, 20);
        g2.dispose();
    }
}
