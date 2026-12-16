package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import excepciones.SoporteExcepcion;
import logica.ServicioSoporte;
import modelo.EstadoSolicitud;
import modelo.Solicitud;

/** Solo consulta: por id, por estado, u ordenadas. Aquí no hay botones de acción. */
public class VistaBuscar extends JPanel implements Pantalla {
    private final ServicioSoporte srv;
    private final Aviso aviso;
    private final ContenidoVertical contenido = new ContenidoVertical(14, 620, new Insets(22, 26, 22, 26));
    private int modo, estSel, ordSel;
    private final Campo cId = new Campo("Ej. 3 o SOL-003", 1);
    private Solicitud encontrada;

    public VistaBuscar(ServicioSoporte srv, Aviso aviso) {
        super(new BorderLayout());
        this.srv = srv; this.aviso = aviso;
        setOpaque(false);
        add(new Desplazable(contenido), BorderLayout.CENTER);
    }

    public void irA(int modo, int sub) { this.modo = modo; if (modo == 1) estSel = sub; if (modo == 2) ordSel = sub; mostrar(); }

    @Override public void mostrar() {
        contenido.removeAll();
        contenido.add(new Segmentado(new String[]{"Por id", "Por estado", "Ordenadas"}, null, modo, i -> { modo = i; mostrar(); }));
        if (modo == 0) {
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            fila.setOpaque(false);
            cId.setPreferredSize(new Dimension(170, cId.getPreferredSize().height));
            fila.add(cId);
            fila.add(Boton.primario("Buscar", this::buscar));
            fila.setPreferredSize(new Dimension(300, cId.getPreferredSize().height));
            contenido.add(fila);
            if (encontrada != null) contenido.add(new TicketView(encontrada, Tema.HUESO, null));
        } else if (modo == 1) {
            Estilo[] es = new Estilo[4];
            String[] nombres = new String[4];
            for (int i = 0; i < 4; i++) { es[i] = Estilo.de(EstadoSolicitud.values()[i]); nombres[i] = es[i].nombre; }
            contenido.add(new Segmentado(nombres, es, estSel, i -> { estSel = i; mostrar(); }));
            lista(srv.listarPorEstado(EstadoSolicitud.values()[estSel]));
        } else {
            contenido.add(new Segmentado(new String[]{"Id ascendente", "Id descendente"}, null, ordSel, i -> { ordSel = i; mostrar(); }));
            lista(srv.listarOrdenadas(ordSel == 0));
        }
        contenido.revalidate(); contenido.repaint();
    }

    private void lista(List<Solicitud> l) {
        if (l.isEmpty()) {
            JLabel v = new JLabel("No hay solicitudes en este estado.");
            v.setFont(Tema.f(13, Tema.REGULAR));
            v.setForeground(Tema.TEXTO2);
            contenido.add(v);
            return;
        }
        for (Solicitud s : l) contenido.add(new TicketView(s, Tema.HUESO, null));
    }

    private void buscar() {
        String txt = cId.getTexto().trim();
        String num = txt.replaceAll("\\D", "");
        if (num.isEmpty()) { encontrada = null; aviso.mostrar("Escribe un id para buscar.", true); mostrar(); return; }
        try {
            encontrada = srv.consultarPorId(Integer.parseInt(num));
        } catch (SoporteExcepcion ex) {
            encontrada = null;
            aviso.mostrar("No existe ninguna solicitud con id " + txt + ".", true);
        } catch (NumberFormatException ex) {
            encontrada = null;
            aviso.mostrar("El id no es válido.", true);
        }
        mostrar();
    }
}
