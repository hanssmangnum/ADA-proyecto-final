package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;

/** Campo de texto hundido (una línea o varias). Se pinta en rojo suave si hay error. */
public class Campo extends JPanel {
    private final JTextComponent texto;
    private final String sugerencia;
    private boolean error, foco;

    public Campo(String sugerencia, int filas) {
        super(new BorderLayout());
        this.sugerencia = sugerencia;
        setOpaque(false);
        if (filas > 1) {
            JTextArea a = new JTextArea(filas, 20);
            a.setLineWrap(true); a.setWrapStyleWord(true);
            texto = a;
        } else {
            texto = new JTextField();
        }
        texto.setOpaque(false);
        texto.setBorder(null);
        texto.setFont(Tema.f(13, Tema.REGULAR));
        texto.setForeground(Tema.NEGRO);
        texto.setCaretColor(Tema.NEGRO);
        add(texto, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(9, 12, 12, 12));
        texto.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { foco = true; repaint(); }
            @Override public void focusLost(FocusEvent e) { foco = false; repaint(); }
        });
        texto.addKeyListener(new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) { if (error) { error = false; repaint(); } }
        });
    }

    public String getTexto() { return texto.getText(); }
    public void setTexto(String s) { texto.setText(s); }
    public void setError(boolean e) { error = e; repaint(); }
    public JTextComponent campo() { return texto; }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(120, d.width), d.height);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Pintura.g2(g);
        Shape s = Pintura.rr(0, 0, getWidth(), getHeight() - 3, 10);
        g2.setColor(error ? Tema.c(0xFFF1EA) : Tema.HUESO_CLARO);
        g2.fill(s);
        Pintura.hundido(g2, s, error ? Tema.SOMBRA_NARANJA : Tema.c(143, 134, 114, .55), 3, 2);
        if (error || foco) {
            g2.setColor(Pintura.a(Tema.NARANJA, error ? 190 : 150));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(Pintura.rr(1, 1, getWidth() - 2, getHeight() - 5, 10));
        }
        if (texto.getText().isEmpty() && sugerencia != null) {
            Font f = Tema.f(13, Tema.REGULAR);
            FontMetrics fm = g2.getFontMetrics(f);
            Pintura.texto(g2, sugerencia, f, Tema.c(0x7C8483), 12, 9 + fm.getAscent());
        }
        g2.dispose();
    }
}
