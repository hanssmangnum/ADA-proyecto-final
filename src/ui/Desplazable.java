package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** JScrollPane con la barra delgada gris-azulada del diseño. */
public class Desplazable extends JScrollPane {
    public static final int BARRA = 8;

    public Desplazable(Component vista) {
        super(vista, VERTICAL_SCROLLBAR_ALWAYS, HORIZONTAL_SCROLLBAR_NEVER);
        setBorder(null);
        setOpaque(false);
        getViewport().setOpaque(false);
        // Todo es translúcido: sin esto, al desplazar se copian píxeles viejos y quedan fantasmas.
        getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        getVerticalScrollBar().setPreferredSize(new Dimension(BARRA, 10));
        getVerticalScrollBar().setOpaque(false);
        getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { }
            @Override protected JButton createDecreaseButton(int o) { return cero(); }
            @Override protected JButton createIncreaseButton(int o) { return cero(); }
            private JButton cero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty()) return;
                Graphics2D g2 = Pintura.g2(g);
                g2.setColor(Tema.SALVIA);
                g2.fill(Pintura.rr(r.x, r.y + 6, r.width, Math.max(10, r.height - 12), 4));
                g2.dispose();
            }
        });
        getVerticalScrollBar().setUnitIncrement(24);
    }
}
