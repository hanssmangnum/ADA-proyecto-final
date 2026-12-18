package ui;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import modelo.Solicitud;

/** Ticket: talón con el id y el estado, línea punteada con muescas, cuerpo con datos y botones. */
public class TicketView extends JComponent implements Pila.AlturaPorAncho {
    public static final int ST = 100;
    private final Solicitud s;
    private final Estilo e;
    private final Color fondoPanel;
    private final List<Boton> botones = new ArrayList<>();

    private static final class Medidas {
        int h, descY, headBottom, btnY, btnsW;
        boolean fechaAbajo, botonesAlLado;
        List<String> tipo, desc;
    }

    public TicketView(Solicitud s, Color fondoPanel, List<Boton> botones) {
        this.s = s; this.e = Estilo.de(s.getEstado()); this.fondoPanel = fondoPanel;
        setLayout(null);
        if (botones != null) for (Boton b : botones) { this.botones.add(b); add(b); }
    }

    private Font fNom() { return Tema.f(14, Tema.SEMI); }
    private Font fSub() { return Tema.f(12, Tema.REGULAR); }
    private Font fDesc() { return Tema.f(13, Tema.REGULAR); }

    // Medir parte el texto en líneas: es caro, así que se guarda la última medida por ancho.
    private int medidoAncho = -1;
    private Medidas medido;

    private Medidas medir(int W) {
        if (W == medidoAncho) return medido;
        medido = calcularMedidas(W);
        medidoAncho = W;
        return medido;
    }

    private Medidas calcularMedidas(int W) {
        Medidas m = new Medidas();
        FontMetrics fn = Pintura.fm(fNom()), fs = Pintura.fm(fSub()), fd = Pintura.fm(fDesc());
        int bodyW = W - ST - 12 - 10;
        int dateW = fs.stringWidth(Textos.fecha(s));
        m.fechaAbajo = fn.stringWidth(s.getSolicitante()) + 8 + dateW > bodyW;
        m.tipo = Pintura.ajustar(Textos.tipo(s.getTipo()), fs, bodyW);
        m.headBottom = 10 + 20 + (m.fechaAbajo ? 16 : 0) + m.tipo.size() * 16 + 4;
        int bw = 0, bh = 0;
        for (Boton b : botones) { Dimension d = b.getPreferredSize(); bw += d.width + 8; bh = Math.max(bh, d.height - 5); }
        if (bw > 0) bw -= 8;
        m.btnsW = bw;
        m.botonesAlLado = bw > 0 && bodyW - bw - 10 >= 100;
        int descW = m.botonesAlLado ? bodyW - bw - 10 : bodyW;
        m.desc = Pintura.ajustar(s.getDescripcion(), fd, descW);
        int descH = m.desc.size() * 19;
        m.descY = m.headBottom + 4;
        if (bw == 0) m.h = m.descY + descH + 12;
        else if (m.botonesAlLado) m.h = m.descY + Math.max(descH, bh) + 12;
        else { m.btnY = m.descY + descH + 8; m.h = m.btnY + bh + 12; }
        m.h = Math.max(m.h, m.descY + 22 + 12);
        return m;
    }

    @Override public int alturaPara(int ancho) { return medir(ancho).h + Superficie.PIE; }

    @Override public Dimension getPreferredSize() { return new Dimension(320, alturaPara(320)); }

    @Override public void doLayout() {
        if (botones.isEmpty()) return;
        Medidas m = medir(getWidth());
        int bodyX = ST + 12;
        int x = m.botonesAlLado ? getWidth() - 10 - m.btnsW : bodyX;
        int y = m.botonesAlLado ? m.descY : m.btnY;
        for (Boton b : botones) {
            Dimension d = b.getPreferredSize();
            b.setBounds(x, y, d.width, d.height);
            x += d.width + 8;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        int W = getWidth();
        Medidas m = medir(W);
        Shape card = Pintura.rr(0, 0, W, m.h, 14);
        Pintura.sombra(g2, card, e.sombra, 4, 4);
        g2.setColor(e.fondo);
        g2.fill(card);
        Shape recorteAnterior = g2.getClip(); // el del scroll: no se puede perder
        g2.clip(card);
        g2.setColor(fondoPanel);
        g2.fill(new Ellipse2D.Double(ST - 8, -7, 14, 14));
        g2.fill(new Ellipse2D.Double(ST - 8, m.h - 7, 14, 14));
        g2.setColor(e.linea);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g2.draw(new Line2D.Double(ST - 1, 8, ST - 1, m.h - 8));
        g2.setClip(recorteAnterior);

        FontMetrics fn = g2.getFontMetrics(fNom());
        Pintura.texto(g2, Textos.id(s.getId()), fNom(), e.txt, 10, m.headBottom / 2f + fn.getAscent() / 2f - 2);

        // chip de estado (hundido)
        Font fc = Tema.f(12, Tema.SEMI);
        FontMetrics fcm = g2.getFontMetrics(fc);
        int cw = fcm.stringWidth(e.nombre) + 14, ch = fcm.getHeight() + 6;
        Shape chip = Pintura.rr(10, m.descY, cw, ch, 12);
        g2.setColor(e.chipBg);
        g2.fill(chip);
        Pintura.hundido(g2, chip, e.hundido, 2, 2);
        float cy = m.descY + 3 + fcm.getAscent();
        Pintura.texto(g2, e.nombre, fc, e.chipTx, 17, cy);
        if (e.tachado) {
            g2.setColor(e.chipTx);
            g2.setStroke(new BasicStroke(1.2f));
            float ly = cy - fcm.getAscent() / 2f + 1;
            g2.draw(new Line2D.Double(17, ly, 17 + fcm.stringWidth(e.nombre), ly));
        }

        int bodyX = ST + 12;
        float y = 10 + fn.getAscent();
        Pintura.texto(g2, s.getSolicitante(), fNom(), e.txt, bodyX, y);
        FontMetrics fs = g2.getFontMetrics(fSub());
        String fecha = Textos.fecha(s);
        if (!m.fechaAbajo) {
            Pintura.texto(g2, fecha, fSub(), e.sub, W - 10 - fs.stringWidth(fecha), y);
        }
        float ty = 10 + 20 + fs.getAscent() - 2;
        if (m.fechaAbajo) { Pintura.texto(g2, fecha, fSub(), e.sub, bodyX, ty); ty += 16; }
        for (String l : m.tipo) { Pintura.texto(g2, l, fSub(), e.sub, bodyX, ty); ty += 16; }

        FontMetrics fd = g2.getFontMetrics(fDesc());
        float dy = m.descY + fd.getAscent() + 2;
        for (String l : m.desc) { Pintura.texto(g2, l, fDesc(), e.txt, bodyX, dy); dy += 19; }
        g2.dispose();
    }
}
