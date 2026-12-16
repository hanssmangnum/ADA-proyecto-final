package ui;

import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.io.InputStream;

/** Colores y fuentes. Oxanium se busca en fonts/ (si no está, usa Segoe UI). */
public final class Tema {
    private Tema() { }

    public static Color c(int rgb) { return new Color(rgb); }
    public static Color c(int r, int g, int b, double a) { return new Color(r, g, b, (int) Math.round(a * 255)); }

    public static final Color HUESO_CLARO = c(0xF7F3EB);
    public static final Color CREMA = c(0xEFEBE2);
    public static final Color HUESO = c(0xE6E1D6);
    public static final Color MARCO = c(0xDDD8CB);
    public static final Color SALVIA = c(0xA9B0AE);
    public static final Color GRIS = c(0x7C8483);
    public static final Color TEXTO2 = c(0x4A5352);
    public static final Color NEGRO = c(0x1B2322);
    public static final Color NARANJA = c(0xFF5A1F);
    public static final Color NARANJA_OSC = c(0xA83A0E);
    public static final Color NARANJA_TINTE = c(0xFFE3D6);
    public static final Color BLANCO = Color.WHITE;
    public static final Color SOMBRA_NARANJA = c(190, 58, 12, .55);
    public static final Color SOMBRA_TEXTO = c(110, 30, 0, .5);

    public static final int REGULAR = 0, SEMI = 1, NEGRITA = 2;
    private static Font[] base;
    private static boolean oxanium;

    private static void cargar() {
        if (base != null) return;
        base = new Font[3];
        String[] nombres = {"Oxanium-Regular.ttf", "Oxanium-SemiBold.ttf", "Oxanium-Bold.ttf"};
        oxanium = true;
        for (int i = 0; i < 3; i++) {
            Font f = null;
            try {
                File ar = new File("fonts", nombres[i]);
                if (ar.exists()) f = Font.createFont(Font.TRUETYPE_FONT, ar);
                else {
                    InputStream in = Tema.class.getResourceAsStream("/fonts/" + nombres[i]);
                    if (in != null) f = Font.createFont(Font.TRUETYPE_FONT, in);
                }
            } catch (Exception e) { f = null; }
            if (f == null) { oxanium = false; break; }
            base[i] = f;
        }
        if (!oxanium) {
            base[0] = new Font("Segoe UI", Font.PLAIN, 12);
            base[1] = new Font("Segoe UI Semibold", Font.PLAIN, 12);
            base[2] = new Font("Segoe UI", Font.BOLD, 12);
        }
    }

    public static boolean hayOxanium() { cargar(); return oxanium; }

    public static Font f(float tam, int peso) {
        cargar();
        return base[peso].deriveFont(tam);
    }
}
