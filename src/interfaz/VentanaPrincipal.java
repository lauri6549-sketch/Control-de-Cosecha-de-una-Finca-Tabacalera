package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

import modelo.Usuario;
import servicio.CosechaService;
import servicio.GestionService;

public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient Usuario usuario;
    private transient CosechaService cosecha;

    public VentanaPrincipal(Usuario usuario) {
        super("Control de cosecha - Finca tabacalera");
        this.usuario = usuario;
        GestionService gestion = new GestionService(usuario);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Tema.NEGRITA);
        if (usuario.esCapataz()) {
            cosecha = new CosechaService(usuario);
            PanelCortes panelCortes = new PanelCortes(cosecha, gestion, this::volverAlInicio);
            pestanas.addTab("Cortes del día", panelCortes);

            pestanas.addTab("Recolectores", new PanelRecolectores(gestion, cosecha.getLista(), panelCortes::cargarCatalogos));
        } else {
            pestanas.addTab("Lotes", new PanelLotes(gestion));
            pestanas.addTab("Casas de cura", new PanelCasas(gestion));
            pestanas.addTab("Campañas", new PanelCampanas(gestion));
            pestanas.addTab("Rendimientos", new PanelRendimientos(gestion));
            pestanas.addTab("Pagos", new PanelPagos(gestion));
        }

        Tema.Encabezado cabecera = new Tema.Encabezado("Finca Tabacalera · Control de cosecha",
                usuario.esCapataz() ? "Capataz — cortes del día y recolectores"
                                    : "Veguero — lotes, casas de cura, campañas, rendimientos y pagos");
        JLabel lblUsuario = new JLabel(usuario.getNombre() + "  (" + usuario.getRol() + ")");
        lblUsuario.setFont(Tema.NEGRITA);
        lblUsuario.setForeground(Tema.CREMA);
        JButton btnSalir = Tema.boton("Cerrar sesión", Tema.TipoBoton.ACENTO);
        btnSalir.addActionListener(e -> cerrarSesion());
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        derecha.add(lblUsuario);
        derecha.add(btnSalir);
        cabecera.agregarDerecha(derecha);

        getContentPane().setBackground(Tema.CREMA);
        setLayout(new BorderLayout());
        add(cabecera, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (puedeSalir()) {
                    dispose();
                    System.exit(0);
                }
            }
        });

        setSize(1280, 800);
        setMinimumSize(new java.awt.Dimension(1050, 680));
        setLocationRelativeTo(null);
    }

    private boolean puedeSalir() {
        if (cosecha != null && !cosecha.getLista().estaVacia()) {
            return Componentes.confirmar(this, "Hay " + cosecha.getLista().getTamano()
                    + " cortes del día sin guardar. Si sale ahora se perderán.\n"
                    + "¿Desea salir de todos modos? (Para guardarlos use \"Cerrar jornada y guardar\".)");
        }
        return true;
    }

    private void cerrarSesion() {
        if (puedeSalir()) {
            volverAlInicio();
        }
    }

    private void volverAlInicio() {
        dispose();
        new VentanaLogin().setVisible(true);
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
