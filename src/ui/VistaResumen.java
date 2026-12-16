package ui;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import logica.Resumen;
import logica.ServicioSoporte;
import modelo.EstadoSolicitud;

/** Total a la izquierda y pila de estados con una sola diagonal continua a la derecha. */
public class VistaResumen extends JComponent implements Pantalla {
    private static final double K = 23.0 / 38.0;
    private final ServicioSoporte srv;
    private Resumen r = new Resumen(0, 0, 0, 0, 0);

    public VistaResumen(ServicioSoporte srv) { this.srv = srv; }

    @Override public void mostrar() { r = srv.resumen(); repaint(); }

    private static final class Fila {
        EstadoSolicitud est; int v;
        Fila(EstadoSolicitud e, int v) { est = e; this.v = v; }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int W = getWidth(), H = getHeight(), pad = 22;
        int bandaH = 56, bandaY = H - pad - bandaH, areaH = bandaY - 18 - pad;

        // Total
        Shape tot = Pintura.rr(pad, pad, 150, areaH, 16);
        g2.setColor(Tema.HUESO_CLARO);
        g2.fill(tot);
        Pintura.hundido(g2, tot, Tema.c(143, 134, 114, .65), 5, 3);
        Font ft = Tema.f(14, Tema.SEMI), fn = Tema.f(44, Tema.NEGRITA);
        FontMetrics fmt = g2.getFontMetrics(ft), fmn = g2.getFontMetrics(fn);
        double bloque = fmt.getHeight() + 14 + 30 + 14 + fmn.getAscent();
        double y = pad + (areaH - bloque) / 2;
        String t = "Total";
        Pintura.texto(g2, t, ft, Tema.NEGRO, pad + (150 - fmt.stringWidth(t)) / 2f, (float) (y + fmt.getAscent()));
        y += fmt.getHeight() + 14;
        Iconos.dibujar(g2, Iconos.LISTA, pad + 60, y, 30, Tema.NARANJA);
        y += 30 + 14;
        String num = String.valueOf(r.total());
        Pintura.texto(g2, num, fn, Tema.NEGRO, pad + (150 - fmn.stringWidth(num)) / 2f, (float) (y + fmn.getAscent()));

        // Pila
        int px = pad + 150 + 18, pw = W - pad - px, py = pad + 4, ph = areaH - 8;
        EstadoSolicitud[] orden = {EstadoSolicitud.CANCELADA, EstadoSolicitud.RESUELTA, EstadoSolicitud.EN_ATENCION, EstadoSolicitud.PENDIENTE};
        List<Fila> filas = new ArrayList<>(), vacias = new ArrayList<>();
        for (EstadoSolicitud e : orden) {
            int v = valor(e);
            if (v > 0) filas.add(new Fila(e, v)); else vacias.add(new Fila(e, 0));
        }
        if (filas.isEmpty()) {
            String m = "Aún no hay solicitudes.";
            Font f = Tema.f(14, Tema.REGULAR);
            Pintura.texto(g2, m, f, Tema.TEXTO2, px + (pw - g2.getFontMetrics(f).stringWidth(m)) / 2f, py + ph / 2f);
        } else {
            double[] hs = alturas(filas, ph - 6 * (filas.size() - 1));
            double yy = py;
            for (int i = 0; i < filas.size(); i++) {
                fila(g2, filas.get(i), px, yy, pw, hs[i], py, ph);
                yy += hs[i] + 6;
            }
        }
        banda(g2, vacias, pad, bandaY, W - 2 * pad, bandaH);
        g2.dispose();
    }

    private int valor(EstadoSolicitud e) {
        switch (e) {
            case PENDIENTE: return r.pendientes();
            case EN_ATENCION: return r.enAtencion();
            case RESUELTA: return r.resueltas();
            default: return r.canceladas();
        }
    }

    /** Altura proporcional al conteo, con mínimo de 52. */
    private double[] alturas(List<Fila> filas, double disponible) {
        int n = filas.size();
        boolean[] fija = new boolean[n];
        double[] h = new double[n];
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            double libre = disponible, suma = 0;
            for (int i = 0; i < n; i++) { if (fija[i]) libre -= 52; else suma += filas.get(i).v; }
            for (int i = 0; i < n; i++) {
                if (fija[i]) { h[i] = 52; continue; }
                h[i] = libre * filas.get(i).v / suma;
                if (h[i] < 52) { fija[i] = true; cambio = true; }
            }
        }
        return h;
    }

    private void fila(Graphics2D g2, Fila f, double x, double y, double w, double h, double py, double ph) {
        Estilo e = Estilo.de(f.est);
        double a = (ph - (y - py)) * K, b = (ph - (y + h - py)) * K;
        Path2D poly = new Path2D.Double();
        poly.moveTo(x, y); poly.lineTo(x + w - a, y); poly.lineTo(x + w - b, y + h); poly.lineTo(x, y + h); poly.closePath();
        Area forma = new Area(poly);
        forma.intersect(new Area(Pintura.rr(x, y, w + 60, h, 12)));
        Pintura.sombra(g2, forma, e.tabSombra, 4, 4);
        g2.setColor(e.tabBg);
        g2.fill(forma);
        double cx = x + 16, cy = y + h / 2;
        Shape circ = new Ellipse2D.Double(cx, cy - 17, 34, 34);
        Pintura.hundido(g2, circ, Tema.c(0, 0, 0, .3), 3, 2);
        Iconos.dibujar(g2, Iconos.de(f.est), cx + 7, cy - 10, 20, e.tabTx);
        Font fnum = Tema.f(28, Tema.NEGRITA), fpc = Tema.f(12, Tema.REGULAR), fnom = Tema.f(16, Tema.SEMI);
        FontMetrics m1 = g2.getFontMetrics(fnum), m2 = g2.getFontMetrics(fpc), m3 = g2.getFontMetrics(fnom);
        double bx = cx + 34 + 14, anc = 44;
        String sn = String.valueOf(f.v), sp = pct(f.v) + " %";
        double th = m1.getAscent() + 6 + m2.getHeight();
        double ty = cy - th / 2 + m1.getAscent() - 3;
        dibujar(g2, e, sn, fnum, e.tabTx, (float) (bx + (anc - m1.stringWidth(sn)) / 2), (float) ty);
        Pintura.texto(g2, sp, fpc, e.resSub, (float) (bx + (anc - m2.stringWidth(sp)) / 2), (float) (ty + 6 + m2.getAscent() - 2));
        dibujar(g2, e, e.plural, fnom, e.tabTx, (float) (bx + anc + 14), (float) (cy + m3.getAscent() / 2 - 2));
    }

    private void dibujar(Graphics2D g, Estilo e, String s, Font f, Color c, float x, float y) {
        if (e.tabTextoSombra) Pintura.textoSombra(g, s, f, c, x, y); else Pintura.texto(g, s, f, c, x, y);
    }

    private int pct(int v) { return r.total() == 0 ? 0 : (int) Math.round(100.0 * v / r.total()); }

    private void banda(Graphics2D g2, List<Fila> vacias, int x, int y, int w, int h) {
        Shape s = Pintura.rr(x, y, w, h, 14);
        g2.setColor(Tema.HUESO_CLARO);
        g2.fill(s);
        Pintura.hundido(g2, s, Tema.c(143, 134, 114, .55), 4, 2);
        Font f = Tema.f(13, Tema.REGULAR);
        FontMetrics fm = g2.getFontMetrics(f);
        float ty = y + (h - fm.getHeight()) / 2f + fm.getAscent() - 1;
        double cx = x + 18;
        if (vacias.isEmpty()) {
            Iconos.dibujar(g2, Iconos.CHECK, cx, y + (h - 18) / 2.0, 18, Tema.TEXTO2);
            Pintura.texto(g2, "Todos los estados tienen solicitudes.", f, Tema.TEXTO2, (float) (cx + 26), ty);
            return;
        }
        Iconos.dibujar(g2, Iconos.ALERTA, cx, y + (h - 18) / 2.0, 18, Tema.NARANJA_OSC);
        String t = "No hay ninguna solicitud en:";
        Pintura.texto(g2, t, f, Tema.NARANJA_OSC, (float) (cx + 26), ty);
        cx += 26 + fm.stringWidth(t) + 14;
        Font fc = Tema.f(13, Tema.SEMI);
        FontMetrics fmc = g2.getFontMetrics(fc);
        for (Fila v : vacias) {
            Estilo e = Estilo.de(v.est);
            int cw = 10 + 18 + 8 + fmc.stringWidth(e.plural) + 14, ch = 32;
            double cy = y + (h - ch) / 2.0;
            Shape chip = Pintura.rr(cx, cy, cw, ch, 12);
            Pintura.sombra(g2, chip, e.tabSombra, 3, 3);
            g2.setColor(e.tabBg);
            g2.fill(chip);
            Iconos.dibujar(g2, Iconos.de(v.est), cx + 10, cy + 7, 18, e.tabTx);
            float tyy = (float) (cy + (ch - fmc.getHeight()) / 2.0 + fmc.getAscent());
            dibujar(g2, e, e.plural, fc, e.tabTx, (float) (cx + 36), tyy);
            cx += cw + 12;
        }
    }
}
