package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Una tira de la pila. Plegada muestra la tira (id y tipo).
 * Con el mouse encima se despliega, animada, como ticket completo con sus botones,
 * creciendo hacia arriba sobre las anteriores: no mueve la pila ni tapa las de abajo.
 */
public class TiraDesplegable extends JPanel {
    private static final int DURACION = 180;
    private final PilaTiras pila;
    private final TiraView tira;
    private final TicketView ticket;
    boolean desplegada;   // lo que se pidió (mouse encima o no)
    double abierto;       // lo que se ve: 0 = tira, 1 = ticket completo
    private Animacion anim;

    TiraDesplegable(TiraView tira, TicketView ticket, PilaTiras pila) {
        super(null);
        this.tira = tira; this.ticket = ticket; this.pila = pila;
        setOpaque(false);
        add(tira);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent ev) { desplegar(true); }
            // Al pasar a un botón del ticket también llega "exited": solo se pliega si el mouse salió de verdad.
            @Override public void mouseExited(MouseEvent ev) { if (getMousePosition(true) == null) desplegar(false); }
        });
    }

    int alturaPara(int w) { return ticket.alturaPara(w); }

    /** El ticket siempre mide su alto completo y queda pegado arriba: mientras crece se va descubriendo. */
    @Override public void doLayout() {
        int w = getWidth();
        if (getComponentCount() == 0) return;
        Component c = getComponent(0);
        c.setBounds(0, 0, w, c == ticket ? ticket.alturaPara(w) : TiraView.ALTO);
    }

    private void desplegar(boolean si) {
        if (desplegada == si) return;
        if (si) for (TiraDesplegable otra : pila.tiras) if (otra != this) otra.desplegar(false);
        desplegada = si;
        if (si) mostrar(ticket);
        pila.reordenar();
        double desde = abierto, hasta = si ? 1 : 0;
        if (anim != null) anim.detener();
        anim = new Animacion(DURACION, t -> {
            // Solo se mueve esta tarjeta: se reacomoda ya y se repinta su zona, no toda la columna.
            Rectangle antes = getBounds();
            abierto = desde + (hasta - desde) * t;
            pila.doLayout();
            validate();
            Rectangle zona = antes.union(getBounds());
            zona.grow(4, 8); // incluye la sombra
            pila.repaint(zona);
        }).alTerminar(() -> {
            if (!desplegada) mostrar(tira); // ya plegada: vuelve a ser tira y a su lugar en la pila
            pila.reordenar();
            pila.revalidate();
            pila.repaint();
        });
        anim.iniciar();
    }

    private void mostrar(Component c) {
        if (getComponentCount() > 0 && getComponent(0) == c) return;
        removeAll();
        add(c);
        revalidate();
    }
}
