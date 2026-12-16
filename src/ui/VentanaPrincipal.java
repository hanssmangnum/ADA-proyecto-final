package ui;

import java.awt.*;
import javax.swing.*;
import logica.ServicioSoporte;

/** Ventana: barra oscura, menú a la izquierda, contenido a la derecha. Ancho mínimo fijo (ver README). */
public class VentanaPrincipal extends JFrame {
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final Carpeta carpetaContenido = new Carpeta(MenuLateral.OPCIONES[0]);
    private final MenuLateral menu;
    private final Pantalla[] pantallas = new Pantalla[4];
    private final Aviso aviso = new Aviso();
    public final VistaAtencion atencion;
    public final VistaBuscar buscar;

    public VentanaPrincipal(ServicioSoporte srv) {
        super("Soporte técnico");
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Tema.CREMA);
        setLayout(new BorderLayout());

        VistaNueva nueva = new VistaNueva(srv, aviso);
        buscar = new VistaBuscar(srv, aviso);
        atencion = new VistaAtencion(srv, aviso);
        VistaResumen resumen = new VistaResumen(srv);
        pantallas[0] = nueva; pantallas[1] = buscar; pantallas[2] = atencion; pantallas[3] = resumen;
        contenido.setOpaque(false);
        contenido.add((Component) nueva, "0");
        contenido.add((Component) buscar, "1");
        contenido.add((Component) atencion, "2");
        contenido.add((Component) resumen, "3");
        carpetaContenido.add(contenido, BorderLayout.CENTER);

        menu = new MenuLateral(this::irA);
        menu.setOpaque(false);
        Superficie hundido = new Superficie(Tema.HUESO_CLARO, 10, Superficie.Modo.HUNDIDO, Tema.c(143, 134, 114, .55));
        hundido.setLayout(new BorderLayout());
        hundido.add(menu, BorderLayout.CENTER);
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        envoltura.add(hundido, BorderLayout.CENTER);
        Carpeta carpetaMenu = new Carpeta("Menú");
        carpetaMenu.add(envoltura, BorderLayout.CENTER);
        carpetaMenu.setPreferredSize(new Dimension(176, 100));

        JPanel cuerpo = new JPanel(new BorderLayout(14, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Pintura.g2(g);
                g2.setColor(Tema.GRIS);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{0.1f, 5f}, 0f));
                int x = 16 + 176 + 7;
                g2.drawLine(x, 22, x, getHeight() - 22);
                g2.dispose();
            }
        };
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));
        cuerpo.add(carpetaMenu, BorderLayout.WEST);
        cuerpo.add(carpetaContenido, BorderLayout.CENTER);

        JPanel barra = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Pintura.g2(g);
                g2.setColor(Tema.NEGRO);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        JLabel tit = new JLabel("<html><span style='color:#FF5A1F'>●</span>  Soporte técnico</html>");
        tit.setFont(Tema.f(14, Tema.SEMI));
        tit.setForeground(Tema.HUESO_CLARO);
        tit.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        barra.add(tit, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        botones.setOpaque(false);
        botones.add(controlVentana(0));
        botones.add(controlVentana(1));
        botones.add(controlVentana(2));
        barra.add(botones, BorderLayout.EAST);
        barra.setPreferredSize(new Dimension(100, 44));
        java.awt.event.MouseAdapter mover = new java.awt.event.MouseAdapter() {
            Point ini;
            @Override public void mousePressed(java.awt.event.MouseEvent e) { ini = e.getPoint(); }
            @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                if ((getExtendedState() & MAXIMIZED_BOTH) != 0 || ini == null) return;
                Point p = e.getLocationOnScreen();
                setLocation(p.x - ini.x - (e.getComponent() == barra ? 0 : e.getComponent().getX()), p.y - ini.y);
            }
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) alternarMaximizada(); }
        };
        barra.addMouseListener(mover);
        barra.addMouseMotionListener(mover);
        tit.addMouseListener(mover);
        tit.addMouseMotionListener(mover);

        JPanel ventana = new Superficie(Tema.CREMA, 0, Superficie.Modo.PLANO, null);
        ventana.setLayout(new BorderLayout());
        ventana.add(barra, BorderLayout.NORTH);
        ventana.add(cuerpo, BorderLayout.CENTER);
        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        marco.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        marco.add(ventana, BorderLayout.CENTER);
        add(marco, BorderLayout.CENTER);

        setGlassPane(aviso);
        aviso.setVisible(true);
        // Esquinas redondeadas con la forma de la ventana (más seguro que una ventana translúcida).
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                boolean max = (getExtendedState() & MAXIMIZED_BOTH) != 0;
                setShape(max ? null : new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 28, 28));
            }
        });
        setMinimumSize(new Dimension(1100, 720));
        setSize(1100, 740);
        setLocationRelativeTo(null);
        irA(0);
        getRootPane().setFocusable(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { getRootPane().requestFocusInWindow(); }
        });
    }

    private void alternarMaximizada() {
        if ((getExtendedState() & MAXIMIZED_BOTH) != 0) setExtendedState(NORMAL);
        else {
            setMaximizedBounds(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());
            setExtendedState(MAXIMIZED_BOTH);
        }
    }

    /** 0 = minimizar, 1 = maximizar, 2 = cerrar. */
    private JComponent controlVentana(int tipo) {
        JComponent c = new JComponent() {
            boolean encima;
            { setPreferredSize(new Dimension(38, 44));
              setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
              addMouseListener(new java.awt.event.MouseAdapter() {
                  @Override public void mouseEntered(java.awt.event.MouseEvent e) { encima = true; repaint(); }
                  @Override public void mouseExited(java.awt.event.MouseEvent e) { encima = false; repaint(); }
                  @Override public void mouseReleased(java.awt.event.MouseEvent e) {
                      if (!contains(e.getPoint())) return;
                      if (tipo == 0) setExtendedState(ICONIFIED);
                      else if (tipo == 1) alternarMaximizada();
                      else dispose();
                      if (tipo == 2) System.exit(0);
                  }
              }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Pintura.g2(g);
                if (encima) { g2.setColor(tipo == 2 ? Tema.NARANJA : Tema.c(255, 255, 255, .12)); g2.fill(Pintura.rr(3, 8, 32, 28, 8)); }
                g2.setColor(Tema.HUESO_CLARO);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = 19, cy = 22;
                if (tipo == 0) g2.drawLine(cx - 6, cy + 3, cx + 6, cy + 3);
                else if (tipo == 1) g2.draw(Pintura.rr(cx - 6, cy - 6, 12, 12, 2));
                else { g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5); g2.drawLine(cx + 5, cy - 5, cx - 5, cy + 5); }
                g2.dispose();
            }
        };
        return c;
    }

    public void irA(int i) {
        menu.setSeleccion(i);
        carpetaContenido.setTitulo(MenuLateral.OPCIONES[i]);
        cartas.show(contenido, String.valueOf(i));
        pantallas[i].mostrar();
    }

    public Aviso aviso() { return aviso; }
}
