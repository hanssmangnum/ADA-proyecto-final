package ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import javax.swing.*;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
/**
 * Una columna del tablero.
 * Abierta: muestra una PilaTiras (primer ticket + tiras desplegables) con su propio scroll.
 * Cerrada: solo barritas.
 * Mientras se anima el cambio de ancho, se muestra una foto quieta del contenido.
 */
public class ColumnaEstado extends JPanel {
    public static final int UMBRAL = 90, MIN_ALTO = 430;
    private final int idx;
    private final Estilo e;
    private final String vacio;
    private List<Solicitud> datos = new ArrayList<>();
    private final PilaTiras pila;
    private final Desplazable scroll;

    public ColumnaEstado(int idx, EstadoSolicitud est, String vacio, IntConsumer alClicCerrada) {
        super(null);
        this.idx = idx; this.e = Estilo.de(est); this.vacio = vacio;
        pila = new PilaTiras(e.panel);
        scroll = new Desplazable(pila);
        setOpaque(false);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scroll);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent ev) { if (getWidth() < UMBRAL && contains(ev.getPoint())) alClicCerrada.accept(idx); }
        });
    }

    /** botonesPara recibe la solicitud y si es la primera de la columna. */
    public void cargar(List<Solicitud> lista, BiFunction<Solicitud, Boolean, List<Boton>> botonesPara) {
        datos = lista;        pila.cargar(lista, botonesPara);
        revalidate(); repaint();
    }

    /** La columna no crece con sus tiras: si no caben, se desplaza por dentro. */
    public int alturaNecesaria(int w) { return MIN_ALTO; }

    // ---- Foto para animar: mientras la columna cambia de ancho no se reacomoda nada, se mueve una imagen ----
    private BufferedImage foto;

    /**
     * Antes de animar: acomoda el contenido en el ancho más grande que tendrá la columna (el actual o el final),
     * lo pinta en una imagen y lo deja quieto. Así el texto no salta de renglón en cada cuadro y pintar es barato.
     */
    public void prepararFoto(int anchoFinal, int alto) {
        foto = null;
        int ancho = Math.max(getWidth(), anchoFinal);
        if (ancho < UMBRAL || datos.isEmpty() || alto <= 0) return;
        Dimension antes = getSize();
        setSize(ancho, alto);
        scroll.setVisible(true);
        scroll.setBounds(4, 16, ancho - 8, alto - 16 - 4);
        scroll.validate();
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.translate(scroll.getX(), scroll.getY());
        scroll.paint(g);
        g.dispose();
        setSize(antes);
        foto = img;
        revalidate();
    }

    /** Al terminar la animación: vuelve el contenido real (con mouse, botones y scroll). */
    public void soltarFoto() {
        if (foto == null) return;
        foto = null;
        revalidate(); repaint();
    }

    @Override public void doLayout() {
        boolean abierta = getWidth() >= UMBRAL;
        scroll.setVisible(abierta && !datos.isEmpty() && foto == null);
        if (!scroll.isVisible()) return;
        scroll.setBounds(4, 16, getWidth() - 8, getHeight() - 16 - 4);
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
        } else if (foto != null) {
            // Recorte rectangular (barato): la foto se corta en el borde derecho actual de la columna.
            int w = Math.min(foto.getWidth(), getWidth() - 4);
            g2.drawImage(foto, 0, 0, w, foto.getHeight(), 0, 0, w, foto.getHeight(), null);
        }
        g2.dispose();
    }
}
