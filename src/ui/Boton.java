package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Botón con sombra de su propio color. */
public class Boton extends JComponent {
    private String texto;
    private final Color bg, fg, sombra;
    private final boolean sombraTexto;
    private final float tam;
    private final int padX, padY;
    private boolean abajo;

    public Boton(String texto, Color bg, Color fg, Color sombra, boolean sombraTexto, float tam, int padX, int padY, Runnable accion) {
        this.texto = texto; this.bg = bg; this.fg = fg; this.sombra = sombra; this.sombraTexto = sombraTexto;
        this.tam = tam; this.padX = padX; this.padY = padY;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(false);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { abajo = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) {
                abajo = false; repaint();
                if (contains(e.getPoint()) && accion != null) accion.run();
            }
        });
    }

    /** Botón naranja grande (Crear ticket, Buscar). */
    public static Boton primario(String t, Runnable a) {
        return new Boton(t, Tema.NARANJA, Tema.BLANCO, Tema.SOMBRA_NARANJA, true, 13, 20, 8, a);
    }

    /** Botones de ticket: Atender (naranja), Resolver (negro), Cancelar (gris azul). */
    public static Boton atender(Runnable a) { return new Boton("Atender", Tema.NARANJA, Tema.BLANCO, Tema.SOMBRA_NARANJA, true, 12, 10, 4, a); }
    public static Boton resolver(Runnable a) { return new Boton("Resolver", Tema.NEGRO, Tema.HUESO_CLARO, Tema.c(5, 10, 9, .55), false, 12, 10, 4, a); }
    public static Boton cancelar(Runnable a) { return new Boton("Cancelar", Tema.SALVIA, Tema.NEGRO, Tema.c(70, 82, 80, .5), false, 12, 10, 4, a); }

    @Override public Dimension getPreferredSize() {
        Font f = Tema.f(tam, Tema.SEMI);
        FontMetrics fm = Pintura.fm(f);
        return new Dimension(fm.stringWidth(texto) + padX * 2, fm.getHeight() + padY * 2 + 5);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int h = getHeight() - 5;
        int dy = abajo ? 2 : 0;
        Shape s = Pintura.rr(0, dy, getWidth(), h, 10);
        Pintura.sombra(g2, s, sombra, 3, abajo ? 2 : 4);
        g2.setColor(bg);
        g2.fill(s);
        Font f = Tema.f(tam, Tema.SEMI);
        FontMetrics fm = g2.getFontMetrics(f);
        float x = (getWidth() - fm.stringWidth(texto)) / 2f;
        float y = dy + (h - fm.getHeight()) / 2f + fm.getAscent();
        if (sombraTexto) Pintura.textoSombra(g2, texto, f, fg, x, y); else Pintura.texto(g2, texto, f, fg, x, y);
        g2.dispose();
    }
}
