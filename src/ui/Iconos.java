package ui;

import java.awt.*;
import java.awt.geom.*;
import modelo.EstadoSolicitud;

/** Iconos dibujados con trazos (sin imágenes). */
public final class Iconos {
    private Iconos() { }
    public static final int RELOJ = 0, LLAVE = 1, CHECK = 2, EQUIS = 3, LISTA = 4, ALERTA = 5;

    public static int de(EstadoSolicitud e) {
        switch (e) {
            case PENDIENTE: return RELOJ;
            case EN_ATENCION: return LLAVE;
            case RESUELTA: return CHECK;
            default: return EQUIS;
        }
    }

    /** Dibuja el icono dentro de un cuadrado de lado s con la esquina en (x,y). */
    public static void dibujar(Graphics2D g0, int tipo, double x, double y, double s, Color c) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        double k = s / 24.0;
        g.scale(k, k);
        g.setColor(c);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case RELOJ:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                poli(g, 12, 7, 12, 12, 15, 14);
                break;
            case LLAVE:
                g.draw(new Ellipse2D.Double(10.5, 3.5, 9, 9));
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(12.5, 11.5, 4.5, 19.5));
                break;
            case CHECK:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                poli(g, 8, 12, 11, 15, 16, 9);
                break;
            case EQUIS:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(9, 9, 15, 15));
                g.draw(new Line2D.Double(15, 9, 9, 15));
                break;
            case LISTA:
                g.draw(new Line2D.Double(4, 8, 20, 8));
                g.draw(new Line2D.Double(4, 12, 20, 12));
                g.draw(new Line2D.Double(4, 16, 20, 16));
                break;
            default:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 8, 12, 13));
                g.draw(new Line2D.Double(12, 16, 12.1, 16));
        }
        g.dispose();
    }

    private static void poli(Graphics2D g, double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) path.lineTo(p[i], p[i + 1]);
        g.draw(path);
    }
}
