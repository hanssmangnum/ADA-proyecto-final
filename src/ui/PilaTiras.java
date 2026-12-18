package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import javax.swing.*;
import modelo.Solicitud;

/**
 * Contenido de una columna abierta (va dentro de su scroll):
 * la primera solicitud como ticket completo arriba y las demás como tiras apiladas abajo.
 * Cada tira es una TiraDesplegable: con el mouse encima se despliega hacia arriba.
 */
public class PilaTiras extends JPanel implements Scrollable {
    private static final int GAP_PRIMERO = 12, PIE = 14;
    private final Color fondoPanel;
    private TicketView primero;
    final List<TiraDesplegable> tiras = new ArrayList<>();

    PilaTiras(Color fondoPanel) { super(null); this.fondoPanel = fondoPanel; setOpaque(false); }

    void cargar(List<Solicitud> lista, BiFunction<Solicitud, Boolean, List<Boton>> botonesPara) {
        removeAll();
        tiras.clear();
        primero = null;
        if (!lista.isEmpty()) {
            // Se agregan de la última a la primera: en Swing el primer hijo se pinta encima,
            // así cada tira queda por encima de la anterior, como una pila.
            for (int k = lista.size() - 1; k >= 1; k--) {
                Solicitud s = lista.get(k);
                TiraDesplegable a = new TiraDesplegable(new TiraView(s, fondoPanel), new TicketView(s, fondoPanel, botonesPara.apply(s, false)), this);
                tiras.add(0, a);
                add(a);
            }
            primero = new TicketView(lista.get(0), fondoPanel, botonesPara.apply(lista.get(0), true));
            add(primero);
        }
        revalidate(); repaint();
    }

    private int ancho() { return Math.max(50, getWidth() - 12); }

    /** Alto de la pila: cada tira deja ver VISIBLE y la última se ve entera. No depende del mouse. */
    private int altoTiras() {
        return tiras.isEmpty() ? 0 : TiraView.ALTO + TiraView.VISIBLE * (tiras.size() - 1);
    }

    private int altoMinimo(int w) {
        if (primero == null) return 0;
        int h = primero.alturaPara(w);
        if (!tiras.isEmpty()) h += GAP_PRIMERO + altoTiras();
        return h + PIE;
    }

    @Override public void doLayout() {
        if (primero == null) return;
        int w = ancho();
        int hp = primero.alturaPara(w);
        primero.setBounds(6, 0, w, hp);
        // Si sobra espacio, las tiras quedan pegadas abajo, como en el diseño original.
        int y = Math.max(hp + GAP_PRIMERO, getHeight() - PIE - altoTiras());
        for (int k = 0; k < tiras.size(); k++) {
            TiraDesplegable a = tiras.get(k);
            boolean ultima = k == tiras.size() - 1;
            int abajoPlegada = y + (ultima ? TiraView.ALTO : TiraView.VISIBLE);
            if (a.abierto > 0) {
                // Desplegada crece HACIA ARRIBA: su borde inferior queda donde termina la tira,
                // así tapa las de arriba pero deja ver las de abajo para seguir bajando.
                // "abierto" va de 0 a 1 durante la animación: se interpola entre la tira y el ticket.
                int h = a.alturaPara(w);
                int arribaDesplegada = Math.max(0, abajoPlegada - h);
                int arriba = (int) Math.round(y + (arribaDesplegada - y) * a.abierto);
                int abajo = (int) Math.round(abajoPlegada + (arribaDesplegada + h - abajoPlegada) * a.abierto);
                a.setBounds(6, arriba, w, Math.max(TiraView.VISIBLE, abajo - arriba));
            } else {
                a.setBounds(6, y, w, TiraView.ALTO);
            }
            y += TiraView.VISIBLE;
        }
    }

    /**
     * Qué se pinta encima (en Swing, el hijo 0 va arriba):
     * la tira desplegada, luego las que se están plegando, luego la pila normal
     * (cada tira encima de la anterior) y al fondo el primer ticket.
     */
    void reordenar() {
        int i = 0;
        TiraDesplegable arriba = null;
        for (TiraDesplegable a : tiras) if (a.desplegada) arriba = a;
        if (arriba != null) setComponentZOrder(arriba, i++);
        for (int k = tiras.size() - 1; k >= 0; k--) {
            TiraDesplegable a = tiras.get(k);
            if (a != arriba && a.abierto > 0) setComponentZOrder(a, i++);
        }
        for (int k = tiras.size() - 1; k >= 0; k--) {
            TiraDesplegable a = tiras.get(k);
            if (a != arriba && a.abierto <= 0) setComponentZOrder(a, i++);
        }
        if (primero != null) setComponentZOrder(primero, i);
    }

    @Override public Dimension getPreferredSize() {
        Container p = getParent();
        int w = (p instanceof JViewport) ? p.getWidth() : Math.max(getWidth(), 320);
        return new Dimension(w, altoMinimo(Math.max(50, w - 12)));
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
