package ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntConsumer;
import javax.swing.*;
import modelo.EstadoSolicitud;
import modelo.Solicitud;

/** Una columna del tablero. Abierta: primer ticket completo + tiras abajo. Cerrada: solo barritas. */
public class ColumnaEstado extends JPanel {
    public static final int UMBRAL = 90, MIN_ALTO = 430;
    private final int idx;
    private final Estilo e;
    private final String vacio;
    private List<Solicitud> datos = new ArrayList<>();
    private TicketView primero;
    private final List<TiraView> tiras = new ArrayList<>();

    public ColumnaEstado(int idx, EstadoSolicitud est, String vacio, IntConsumer alClicCerrada) {
        super(null);
        this.idx = idx; this.e = Estilo.de(est); this.vacio = vacio;
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent ev) { if (getWidth() < UMBRAL && contains(ev.getPoint())) alClicCerrada.accept(idx); }
        });
    }

    public void cargar(List<Solicitud> lista, Function<Solicitud, List<Boton>> botonesPara) {
        removeAll();
        tiras.clear();
        datos = lista;
        primero = null;
        if (!lista.isEmpty()) {
            for (int k = lista.size() - 1; k >= 1; k--) {
                TiraView t = new TiraView(lista.get(k), e.panel);
                tiras.add(0, t);
                add(t);
            }
            primero = new TicketView(lista.get(0), e.panel, botonesPara.apply(lista.get(0)));
            add(primero);
        }
        revalidate(); repaint();
    }

    private int tirasAlto() { return tiras.isEmpty() ? 0 : TiraView.ALTO + TiraView.VISIBLE * (tiras.size() - 1); }

    public int alturaNecesaria(int w) {
        if (primero == null) return MIN_ALTO;
        return Math.max(MIN_ALTO, 16 + primero.alturaPara(w - 20) + 12 + tirasAlto() + 14);
    }

    @Override public void doLayout() {
        boolean abierta = getWidth() >= UMBRAL;
        if (primero != null) primero.setVisible(abierta);
        for (TiraView t : tiras) t.setVisible(abierta);
        if (!abierta || primero == null) return;
        int W = getWidth() - 20;
        int hp = primero.alturaPara(W);
        primero.setBounds(10, 16, W, hp);
        int inicio = Math.max(16 + hp + 12, getHeight() - 14 - tirasAlto());
        for (int k = 0; k < tiras.size(); k++) tiras.get(k).setBounds(10, inicio + k * TiraView.VISIBLE, W, TiraView.ALTO);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        Area forma = new Area(Pintura.rr(0, 0, getWidth(), getHeight(), 14));
        forma.add(new Area(new Rectangle2D.Double(0, 0, 20, 20)));
        g2.setColor(e.panel);
        g2.fill(forma);
        Pintura.hundido(g2, forma, e.panelInset, 5, 3);
        if (getWidth() < UMBRAL) {
            int y = 16;
            for (Solicitud s : datos) {
                if (y > getHeight() - 20) break;
                Estilo es = Estilo.de(s.getEstado());
                Shape b = Pintura.rr(5, y, getWidth() - 10, 9, 5);
                Pintura.sombra(g2, b, es.sombra, 2, 2);
                g2.setColor(es.fondo);
                g2.fill(b);
                y += 17;
            }
        } else if (datos.isEmpty()) {
            Pintura.texto(g2, vacio, Tema.f(13, Tema.REGULAR), e.panelTxt, 14, 34);
        }
        g2.dispose();
    }
}
