package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import excepciones.SoporteExcepcion;
import logica.ServicioSoporte;
import modelo.EstadoSolicitud;
import modelo.Solicitud;

/** Tablero de 4 columnas: aquí ocurren las acciones (atender, resolver, cancelar). */
public class VistaAtencion extends JPanel implements Pantalla {
    private final ServicioSoporte srv;
    private final Aviso aviso;
    private final ColumnaEstado[] cols = new ColumnaEstado[4];
    private final Tablero tablero;
    private final Listones listones;
    private int ini = 0;
    private Timer anim;

    public VistaAtencion(ServicioSoporte srv, Aviso aviso) {
        super(new BorderLayout());
        this.srv = srv; this.aviso = aviso;
        setOpaque(false);
        String[] vacios = {"No hay pendientes.", "Nada en atención.", "Ninguna resuelta.", "Ninguna cancelada."};
        for (int i = 0; i < 4; i++) cols[i] = new ColumnaEstado(i, EstadoSolicitud.values()[i], vacios[i], this::elegir);
        tablero = new Tablero(cols);
        listones = new Listones(tablero, this::elegir);
        add(listones, BorderLayout.NORTH);
        Desplazable sc = new Desplazable(tablero);
        add(sc, BorderLayout.CENTER);
        fijarPesos();
    }

    public int primeraAbierta() { return ini; }

    private void fijarPesos() {
        for (int i = 0; i < 4; i++) tablero.pesos[i] = (i == ini || i == ini + 1) ? 10 : 1;
    }

    /** Elegir pestaña k: se abren k y k+1 (Resueltas/Canceladas abren con la anterior). */
    public void elegir(int k) {
        ini = k <= 1 ? 0 : k - 1;
        if (anim != null) anim.stop();
        anim = new Timer(16, e -> {
            boolean listo = true;
            for (int i = 0; i < 4; i++) {
                double meta = (i == ini || i == ini + 1) ? 10 : 1;
                double d = meta - tablero.pesos[i];
                if (Math.abs(d) > 0.02) { tablero.pesos[i] += d * 0.22; listo = false; } else tablero.pesos[i] = meta;
            }
            tablero.revalidate(); tablero.repaint(); listones.repaint();
            if (listo) ((Timer) e.getSource()).stop();
        });
        anim.start();
    }

    /** Sin animación (para capturas y pruebas). */
    public void elegirYa(int k) {
        ini = k <= 1 ? 0 : k - 1;
        fijarPesos();
        tablero.revalidate(); tablero.repaint(); listones.repaint();
    }

    @Override public void mostrar() {
        for (int i = 0; i < 4; i++) {
            final int col = i;
            cols[i].cargar(srv.listarPorEstado(EstadoSolicitud.values()[i]), s -> botones(col, s));
        }
        revalidate(); repaint();
    }

    private List<Boton> botones(int col, Solicitud s) {
        List<Boton> b = new ArrayList<>();
        if (col == 0) {
            b.add(Boton.atender(() -> accion(() -> { Solicitud t = srv.atenderSiguiente(); return Textos.id(t.getId()) + " pasó a en atención."; })));
            b.add(Boton.cancelar(() -> accion(() -> { srv.cancelar(s.getId()); return Textos.id(s.getId()) + " fue cancelada."; })));
        } else if (col == 1) {
            b.add(Boton.resolver(() -> accion(() -> { srv.resolver(s.getId()); return Textos.id(s.getId()) + " quedó resuelta."; })));
            b.add(Boton.cancelar(() -> accion(() -> { srv.cancelar(s.getId()); return Textos.id(s.getId()) + " fue cancelada."; })));
        }
        return b;
    }

    private interface Op { String ejecutar() throws SoporteExcepcion; }

    private void accion(Op op) {
        try { aviso.mostrar(op.ejecutar(), false); }
        catch (SoporteExcepcion ex) { aviso.mostrar(ex.getMessage(), true); }
        mostrar();
    }
}
