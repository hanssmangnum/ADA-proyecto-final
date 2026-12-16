package ui;

import java.awt.*;
import javax.swing.*;

/** Panel con Pila que se ajusta al ancho de un JScrollPane y crece hacia abajo. */
public class ContenidoVertical extends JPanel implements Scrollable {
    private final Pila pila;

    public ContenidoVertical(int gap, int maxAncho, Insets margen) {
        super(null);
        pila = new Pila(gap, maxAncho);
        setLayout(pila);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(margen.top, margen.left, margen.bottom, margen.right));
    }

    @Override public Dimension getPreferredSize() {
        Container p = getParent();
        int w = (p instanceof JViewport) ? p.getWidth() : Math.max(getWidth(), 320);
        return new Dimension(w, pila.alturaTotal(this, w));
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
