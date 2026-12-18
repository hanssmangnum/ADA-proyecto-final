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
    private Animacion anim;
    private static final int DURACION_PANELES = 320;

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

    private void fijarPesos() {
        for (int i = 0; i < 4; i++) tablero.pesos[i] = (i == ini || i == ini + 1) ? 10 : 1;
    }

    /** Elegir pestaña k: se abren k y k+1 (Resueltas/Canceladas abren con la anterior). */
    public void elegir(int k) {
        ini = k <= 1 ? 0 : k - 1;
        if (anim != null) anim.detener();
        double[] desde = tablero.pesos.clone();
        double[] hasta = new double[4];
        for (int i = 0; i < 4; i++) hasta[i] = (i == ini || i == ini + 1) ? 10 : 1;
        // Cada columna se congela como imagen ya acomodada a su ancho final: durante la animación nada se reacomoda.
        double[][] fin = Tablero.celdas(tablero.getWidth(), hasta);
        for (int i = 0; i < 4; i++) cols[i].prepararFoto((int) fin[i][1] - 8, tablero.getHeight() - 16);
        // Por tiempo: cada cuadro calcula el ancho exacto que toca, aunque el anterior llegue tarde.
        anim = new Animacion(DURACION_PANELES, t -> {
            for (int i = 0; i < 4; i++) tablero.pesos[i] = desde[i] + (hasta[i] - desde[i]) * t;
            tablero.revalidate(); tablero.repaint(); listones.repaint();
        }).alTerminar(() -> {
            for (ColumnaEstado c : cols) c.soltarFoto();
        });
        anim.iniciar();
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
            cols[i].cargar(srv.listarPorEstado(EstadoSolicitud.values()[i]), (s, primera) -> botones(col, s, primera));
        }
        revalidate(); repaint();
    }

    /** Pendientes: solo la primera (la que sigue en la cola) se puede atender; todas se pueden cancelar. */
    private List<Boton> botones(int col, Solicitud s, boolean primera) {
        List<Boton> b = new ArrayList<>();
        if (col == 0) {
            if (primera) b.add(Boton.atender(() -> accion(() -> { Solicitud t = srv.atenderSiguiente(); return Textos.id(t.getId()) + " pasó a en atención."; })));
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
