package ui;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/** Dibujo a mano: sombras, sombras internas, diagonales y texto. */
public final class Pintura {
    private Pintura() { }

    public static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static Color a(Color c, int alpha) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha))); }

    public static RoundRectangle2D rr(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }

    /** Sombra suave de color por fuera de la forma (apila capas translúcidas). */
    public static void sombra(Graphics2D g0, Shape s, Color c, int blur, int dy) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(0, dy);
        int base = c.getAlpha();
        for (int i = blur; i >= 1; i--) {
            g.setColor(a(c, Math.max(3, base / (blur + 1))));
            g.setStroke(new BasicStroke(i * 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(s);
        }
        g.setColor(a(c, base / 2));
        g.fill(s);
        g.dispose();
    }

    /** Sombra interna (la forma parece hundida). */
    public static void hundido(Graphics2D g0, Shape s, Color c, int blur, int dy) {
        Graphics2D g = (Graphics2D) g0.create();
        g.clip(s);
        g.translate(0, dy);
        int base = c.getAlpha();
        for (int i = blur; i >= 1; i--) {
            g.setColor(a(c, Math.max(4, (int) (base * 0.55 / blur))));
            g.setStroke(new BasicStroke(i * 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(s);
        }
        g.dispose();
    }

    /** Rectángulo con la esquina derecha en diagonal: (0,0)-(w-sl,0)-(w,h)-(0,h). */
    public static Path2D diagonal(double x, double y, double w, double h, double sl) {
        Path2D p = new Path2D.Double();
        p.moveTo(x, y); p.lineTo(x + w - sl, y); p.lineTo(x + w, y + h); p.lineTo(x, y + h); p.closePath();
        return p;
    }

    /** La raya paralela al final de un listón. x0 = borde izquierdo de la raya. */
    public static Path2D raya(double x0, double y, double h, double sl, double t) {
        Path2D p = new Path2D.Double();
        p.moveTo(x0, y); p.lineTo(x0 + t, y); p.lineTo(x0 + t + sl, y + h); p.lineTo(x0 + sl, y + h); p.closePath();
        return p;
    }

    /** Listón con diagonal y raya paralela (menú y tipo de requerimiento). */
    public static void liston(Graphics2D g, double x, double y, double w, double h, double sl, double t, Color c) {
        g.setColor(c);
        g.fill(diagonal(x, y, w, h, sl));
        g.fill(raya(x + w - sl + t, y, h, sl, t));
    }

    public static void texto(Graphics2D g, String s, Font f, Color c, float x, float yBase) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, x, yBase);
    }

    /** Texto con sombrita (para blanco sobre naranja). */
    public static void textoSombra(Graphics2D g, String s, Font f, Color c, float x, float yBase) {
        texto(g, s, f, Tema.SOMBRA_TEXTO, x, yBase + 1);
        texto(g, s, f, c, x, yBase);
    }

    public static int ancho(Font f, String s) {
        return new Canvas().getFontMetrics(f).stringWidth(s);
    }

    public static FontMetrics fm(Font f) { return new Canvas().getFontMetrics(f); }

    /** Parte un texto en líneas que caben en el ancho dado. */
    public static List<String> ajustar(String s, FontMetrics fm, int ancho) {
        List<String> r = new ArrayList<>();
        if (ancho < 20) ancho = 20;
        StringBuilder linea = new StringBuilder();
        for (String pal : s.split("\\s+")) {
            while (fm.stringWidth(pal) > ancho) {
                int n = pal.length();
                while (n > 1 && fm.stringWidth(pal.substring(0, n)) > ancho) n--;
                if (linea.length() > 0) { r.add(linea.toString()); linea.setLength(0); }
                r.add(pal.substring(0, n));
                pal = pal.substring(n);
            }
            String prueba = linea.length() == 0 ? pal : linea + " " + pal;
            if (fm.stringWidth(prueba) <= ancho) { linea.setLength(0); linea.append(prueba); }
            else { r.add(linea.toString()); linea.setLength(0); linea.append(pal); }
        }
        if (linea.length() > 0 || r.isEmpty()) r.add(linea.toString());
        return r;
    }

    public static Color mezcla(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t), (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
}
