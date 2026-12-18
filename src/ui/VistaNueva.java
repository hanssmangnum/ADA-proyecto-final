package ui;

import java.awt.*;
import javax.swing.*;
import excepciones.SoporteExcepcion;
import logica.ServicioSoporte;
import modelo.Solicitud;

/** Formulario para registrar una solicitud y, a la derecha, el último ticket creado. */
public class VistaNueva extends JPanel implements Pantalla {
    private final ServicioSoporte srv;
    private final Aviso aviso;
    private final Campo cNombre = new Campo("Nombre o código", 1);
    private final Campo cDesc = new Campo("Describe el problema", 4);
    private final PanelTipos tipos = new PanelTipos();
    private final JLabel proximoId = new JLabel();
    private final JPanel ranura = new JPanel(new Pila(0, 9999));
    private Solicitud ultimo;

    public VistaNueva(ServicioSoporte srv, Aviso aviso) {
        super(new GridBagLayout());
        this.srv = srv; this.aviso = aviso;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        ranura.setOpaque(false);

        JPanel izq = new JPanel();
        izq.setOpaque(false);
        izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
        // Próximo ID: solo se muestra, lo asigna el motor.
        izq.add(etiqueta("ID de la solicitud a registrar"));
        proximoId.setFont(Tema.f(40, Tema.NEGRITA));
        proximoId.setForeground(Tema.NEGRO);
        proximoId.setAlignmentX(0f);
        izq.add(proximoId);
        izq.add(Box.createVerticalStrut(10));
        izq.add(etiqueta("Solicitante"));
        izq.add(fila(cNombre));
        izq.add(Box.createVerticalStrut(14));
        izq.add(etiqueta("Tipo de requerimiento"));
        izq.add(fila(tipos));
        izq.add(Box.createVerticalStrut(14));
        izq.add(etiqueta("Descripción"));
        izq.add(fila(cDesc));
        izq.add(Box.createVerticalStrut(16));
        Boton crear = Boton.primario("Crear ticket", this::crear);
        crear.setAlignmentX(0f);
        crear.setMaximumSize(crear.getPreferredSize());
        izq.add(crear);

        JPanel der = new JPanel(new BorderLayout());
        der.setOpaque(false);
        JLabel l = etiqueta("Último ticket");
        der.add(l, BorderLayout.NORTH);
        der.add(ranura, BorderLayout.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.anchor = GridBagConstraints.NORTH; c.fill = GridBagConstraints.HORIZONTAL; c.weighty = 1;
        c.gridx = 0; c.weightx = 1.0; c.insets = new Insets(0, 0, 0, 17);
        add(izq, c);
        c.gridx = 1; c.weightx = 1.1; c.insets = new Insets(0, 17, 0, 0);
        add(der, c);
        pintarUltimo();
        actualizarProximoId();
    }

    private void actualizarProximoId() { proximoId.setText(Textos.id(srv.siguienteId())); }

    private static JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Tema.f(13, Tema.SEMI));
        l.setForeground(Tema.NEGRO);
        l.setBorder(BorderFactory.createEmptyBorder(5, 0, 6, 0));
        l.setAlignmentX(0f);
        return l;
    }

    private static JComponent fila(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.CENTER);
        p.setAlignmentX(0f);
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private void crear() {
        String n = cNombre.getTexto(), d = cDesc.getTexto();
        cNombre.setError(n.trim().isEmpty());
        cDesc.setError(d.trim().isEmpty());
        try {
            ultimo = srv.registrar(n, tipos.getTipo(), d);
            cNombre.setTexto(""); cDesc.setTexto("");
            aviso.mostrar("Solicitud " + Textos.id(ultimo.getId()) + " registrada.", false);
            pintarUltimo();
            actualizarProximoId();
        } catch (SoporteExcepcion ex) {
            aviso.mostrar(ex.getMessage(), true);
        }
    }

    private void pintarUltimo() {
        ranura.removeAll();
        ranura.add(ultimo == null ? new TicketVacio() : new TicketView(ultimo, Tema.HUESO, null));
        ranura.revalidate(); ranura.repaint();
    }

    @Override public void mostrar() { actualizarProximoId(); revalidate(); repaint(); }
}
