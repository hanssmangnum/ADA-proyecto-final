package ui;

import java.time.LocalDateTime;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

/** Textos que se muestran al usuario. */
public final class Textos {
    private Textos() { }
    private static final String[] MES = {"ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"};

    public static String tipo(TipoRequerimiento t) {
        switch (t) {
            case FALLA_EQUIPO: return "Falla de equipos";
            case CONECTIVIDAD: return "Conectividad";
            case PLATAFORMAS: return "Plataformas institucionales";
            default: return "Software";
        }
    }

    public static String id(int n) { return String.format("SOL-%03d", n); }

    public static String fecha(LocalDateTime d) {
        return d.getDayOfMonth() + " " + MES[d.getMonthValue() - 1] + String.format(" · %02d:%02d", d.getHour(), d.getMinute());
    }

    public static String fecha(Solicitud s) { return fecha(s.getFechaHoraRegistro()); }
}
