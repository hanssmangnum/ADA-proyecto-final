package ui;

import java.awt.*;

/** Apila hijos hacia abajo. Los que dependen del ancho (tickets) preguntan su alto. */
public class Pila implements LayoutManager {
    public interface AlturaPorAncho { int alturaPara(int ancho); }

    private final int gap, maxAncho;

    public Pila(int gap, int maxAncho) { this.gap = gap; this.maxAncho = maxAncho; }

    private int anchoUtil(Container p, int total) {
        Insets in = p.getInsets();
        return Math.max(50, Math.min(maxAncho, total - in.left - in.right));
    }

    public int alturaTotal(Container p, int ancho) {
        Insets in = p.getInsets();
        int w = anchoUtil(p, ancho), y = in.top, n = 0;
        for (Component c : p.getComponents()) {
            if (!c.isVisible()) continue;
            y += alto(c, w) + gap; n++;
        }
        if (n > 0) y -= gap;
        return y + in.bottom;
    }

    private int alto(Component c, int w) {
        if (c instanceof AlturaPorAncho) return ((AlturaPorAncho) c).alturaPara(w);
        return c.getPreferredSize().height;
    }

    @Override public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int w = anchoUtil(p, p.getWidth()), y = in.top;
        for (Component c : p.getComponents()) {
            if (!c.isVisible()) continue;
            int h = alto(c, w);
            int cw = (c instanceof AlturaPorAncho) ? w : Math.min(w, c.getPreferredSize().width);
            c.setBounds(in.left, y, cw, h);
            y += h + gap;
        }
    }

    @Override public Dimension preferredLayoutSize(Container p) {
        int w = p.getWidth() > 0 ? p.getWidth() : 320;
        return new Dimension(w, alturaTotal(p, w));
    }

    @Override public Dimension minimumLayoutSize(Container p) { return new Dimension(50, 50); }
    @Override public void addLayoutComponent(String n, Component c) { }
    @Override public void removeLayoutComponent(Component c) { }
}
