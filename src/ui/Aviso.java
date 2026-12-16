package ui;

import java.awt.*;
import javax.swing.*;

/** Aviso oscuro abajo de la ventana; se va solo a los 3 segundos. Va en el glassPane. */
public class Aviso extends JComponent {
    private String texto = "";
    private boolean error;
    private float alpha;
    private long hasta;
    private final Timer reloj;

    public Aviso() {
        setOpaque(false);
        reloj = new Timer(16, e -> {
            if (System.currentTimeMillis() < hasta) alpha = Math.min(1f, alpha + 0.15f);
            else alpha = Math.max(0f, alpha - 0.08f);
            repaint();
            if (alpha <= 0f && System.currentTimeMillis() >= hasta) ((Timer) e.getSource()).stop();
        });
    }

    public void mostrar(String t, boolean error) {
        this.texto = t; this.error = error;
        hasta = System.currentTimeMillis() + 3000;
        if (!reloj.isRunning()) reloj.start();
        repaint();
    }

    public String ultimoTexto() { return texto; }

    @Override public boolean contains(int x, int y) { return false; }

    @Override protected void paintComponent(Graphics g) {
        if (alpha <= 0f) return;
        Graphics2D g2 = Pintura.g2(g);
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
        Font f = Tema.f(13, Tema.SEMI);
        FontMetrics fm = g2.getFontMetrics(f);
        int w = 12 + 18 + 10 + fm.stringWidth(texto) + 18, h = 38;
        int x = (getWidth() - w) / 2, y = getHeight() - 28 - h + (int) ((1 - alpha) * 14);
        Shape s = Pintura.rr(x, y, w, h, 12);
        Pintura.sombra(g2, s, Tema.c(5, 10, 9, .5), 5, 6);
        g2.setColor(Tema.NEGRO);
        g2.fill(s);
        Iconos.dibujar(g2, error ? Iconos.ALERTA : Iconos.CHECK, x + 12, y + 10, 18, error ? Tema.NARANJA : Tema.HUESO_CLARO);
        Pintura.texto(g2, texto, f, Tema.HUESO_CLARO, x + 12 + 18 + 10, y + (h - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
