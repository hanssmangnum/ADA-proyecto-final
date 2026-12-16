package ui;

import java.awt.Color;
import modelo.EstadoSolicitud;

/** Todos los colores de cada estado (ticket, listón, columna, fila del resumen). */
public final class Estilo {
    public final String nombre, plural;
    public final boolean tachado, tabTextoSombra;
    public final Color fondo, sombra, txt, sub, linea, chipBg, chipTx, hundido;
    public final Color tabBg, tabTx, tabSombra, segBg, segTx, segSombra;
    public final Color panel, panelInset, panelTxt, resSub;

    private Estilo(String nombre, String plural, boolean tachado, Color fondo, Color sombra, Color txt, Color sub, Color linea,
                   Color chipBg, Color chipTx, Color hundido, Color tabBg, Color tabTx, Color tabSombra, boolean tts,
                   Color segBg, Color segSombra, Color panel, Color panelInset, Color panelTxt, Color resSub) {
        this.nombre = nombre; this.plural = plural; this.tachado = tachado;
        this.fondo = fondo; this.sombra = sombra; this.txt = txt; this.sub = sub; this.linea = linea;
        this.chipBg = chipBg; this.chipTx = chipTx; this.hundido = hundido;
        this.tabBg = tabBg; this.tabTx = tabTx; this.tabSombra = tabSombra; this.tabTextoSombra = tts;
        this.segBg = segBg; this.segTx = tabTx; this.segSombra = segSombra;
        this.panel = panel; this.panelInset = panelInset; this.panelTxt = panelTxt; this.resSub = resSub;
    }

    private static final Color[] NOP = null;

    private static final Estilo PEND = new Estilo("Pendiente", "Pendientes", false,
            Tema.HUESO_CLARO, Tema.c(143, 134, 114, .5), Tema.NEGRO, Tema.TEXTO2, Tema.c(0xC9C2B2),
            Tema.HUESO, Tema.NEGRO, Tema.c(143, 134, 114, .75),
            Tema.HUESO_CLARO, Tema.NEGRO, Tema.c(143, 134, 114, .55), false,
            Tema.HUESO, Tema.c(143, 134, 114, .6),
            Tema.c(0xE9E4D8), Tema.c(143, 134, 114, .75), Tema.NEGRO, Tema.TEXTO2);
    private static final Estilo ATEN = new Estilo("En atención", "En atención", false,
            Tema.NARANJA_TINTE, Tema.c(214, 100, 60, .5), Tema.NARANJA_OSC, Tema.NARANJA_OSC, Tema.c(0xE8A98C),
            Tema.NARANJA, Tema.BLANCO, Tema.c(130, 30, 0, .65),
            Tema.NARANJA, Tema.BLANCO, Tema.SOMBRA_NARANJA, true,
            Tema.NARANJA, Tema.SOMBRA_NARANJA,
            Tema.c(0xFFD8C6), Tema.c(214, 100, 60, .65), Tema.c(0x8A3418), Tema.NARANJA_TINTE);
    private static final Estilo RESU = new Estilo("Resuelta", "Resueltas", false,
            Tema.NEGRO, Tema.c(5, 10, 9, .5), Tema.HUESO_CLARO, Tema.SALVIA, Tema.TEXTO2,
            Tema.HUESO_CLARO, Tema.NEGRO, Tema.c(60, 55, 45, .55),
            Tema.NEGRO, Tema.HUESO_CLARO, Tema.c(5, 10, 9, .55), false,
            Tema.NEGRO, Tema.c(5, 10, 9, .55),
            Tema.c(0x414B4A), Tema.c(0, 0, 0, .7), Tema.HUESO_CLARO, Tema.SALVIA);
    private static final Estilo CANC = new Estilo("Cancelada", "Canceladas", true,
            Tema.c(0xD6DBD9), Tema.c(70, 82, 80, .4), Tema.TEXTO2, Tema.TEXTO2, Tema.SALVIA,
            Tema.SALVIA, Tema.NEGRO, Tema.c(40, 50, 48, .6),
            Tema.SALVIA, Tema.NEGRO, Tema.c(70, 82, 80, .5), false,
            Tema.SALVIA, Tema.c(70, 82, 80, .5),
            Tema.c(0xC2C9C7), Tema.c(70, 82, 80, .65), Tema.NEGRO, Tema.c(0x3E4847));

    public static Estilo de(EstadoSolicitud e) {
        switch (e) {
            case PENDIENTE: return PEND;
            case EN_ATENCION: return ATEN;
            case RESUELTA: return RESU;
            default: return CANC;
        }
    }

    public static final EstadoSolicitud[] ORDEN = {
        EstadoSolicitud.PENDIENTE, EstadoSolicitud.EN_ATENCION, EstadoSolicitud.RESUELTA, EstadoSolicitud.CANCELADA };
}
