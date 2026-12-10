package interfaz;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import modelo.Campana;
import servicio.GestionService;
import servicio.ServicioException;
import servicio.Validador;

public class PanelCampanas extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;

    private final DefaultTableModel modelo =
            Componentes.modeloTabla("Año", "Fecha de inicio", "Fecha de fin", "Precio por cuje");
    private final JTable tabla = Componentes.crearTabla(modelo);
    private final JLabel lblSeleccion = Tema.nota("Ninguna campaña seleccionada");

    private transient List<Campana> campanas = new ArrayList<>();
    private transient Campana seleccionada;

    public PanelCampanas(GestionService gestion) {
        this.gestion = gestion;

        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRegistrar = Tema.botonPrincipal("Registrar campaña");
        JButton btnModificar = Tema.botonSecundario("Modificar seleccionada");
        JButton btnEliminar = Tema.botonPeligro("Eliminar seleccionada");

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        add(Componentes.botonera(btnRegistrar, btnModificar, btnEliminar, lblSeleccion), BorderLayout.NORTH);

        add(Componentes.scrollTabla(tabla, "Campañas registradas"), BorderLayout.CENTER);
        add(Tema.nota("La campaña que contiene la fecha de hoy es la que usa el capataz para registrar cortes."),
                BorderLayout.SOUTH);

        Componentes.alCambiarSeleccion(tabla, this::cambiarSeleccion);

        Componentes.deseleccionarAlTocarFuera(tabla, this);
        cargarTabla();
    }

    private static final String[] ETIQUETAS = {"Año (desde " + Validador.ANIO_MINIMO_CAMPANA + "):",
            "Fecha de inicio (dd/mm/aaaa):",
            "Fecha de fin (dd/mm/aaaa):", "Precio por cuje (ej. 25,00):"};

    private void registrar() {
        JTextField txtAnio = new JTextField(6);
        JTextField txtInicio = new JTextField(10);
        JTextField txtFin = new JTextField(10);
        JTextField txtPrecio = new JTextField(8);
        Componentes.limitar(txtAnio, 4, "[0-9]");
        limitarFechasYPrecio(txtInicio, txtFin, txtPrecio);

        DialogoFormulario d = new DialogoFormulario(this, "Registrar campaña",
                "La campaña se identifica por el año en que empieza.", ETIQUETAS,
                new JComponent[] {txtAnio, txtInicio, txtFin, txtPrecio}, "Registrar");
        d.setAccion(() -> gestion.registrarCampana(txtAnio.getText(), txtInicio.getText(), txtFin.getText(),
                txtPrecio.getText()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Campaña registrada.");
        }
    }

    private void modificar() {
        if (seleccionada == null) {
            Componentes.error(this, "Primero haga clic en la fila de la campaña que desea modificar.");
            return;
        }
        Campana c = seleccionada;
        JTextField txtInicio = new JTextField(Componentes.fecha(c.getFechaInicio()), 10);
        JTextField txtFin = new JTextField(Componentes.fecha(c.getFechaFin()), 10);
        JTextField txtPrecio = new JTextField(Componentes.dinero(c.getPrecioCuje()), 8);
        limitarFechasYPrecio(txtInicio, txtFin, txtPrecio);

        DialogoFormulario d = new DialogoFormulario(this, "Modificar campaña " + c.getAnio(),
                "El año no se puede modificar.", ETIQUETAS,
                new JComponent[] {Componentes.campoSoloLectura(String.valueOf(c.getAnio())), txtInicio, txtFin,
                        txtPrecio}, "Guardar cambios");
        d.setAccion(() -> gestion.modificarCampana(String.valueOf(c.getAnio()), txtInicio.getText(),
                txtFin.getText(), txtPrecio.getText()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Campaña " + c.getAnio() + " modificada.");
        }
    }

    private void eliminar() {
        if (seleccionada == null) {
            Componentes.error(this, "Primero haga clic en la fila de la campaña que desea eliminar.");
            return;
        }
        if (!Componentes.confirmar(this, "¿Eliminar la campaña " + seleccionada.getAnio() + "?")) {
            return;
        }
        try {
            gestion.eliminarCampana(seleccionada.getAnio());
            cargarTabla();
            Componentes.info(this, "Campaña eliminada.");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private static void limitarFechasYPrecio(JTextField inicio, JTextField fin, JTextField precio) {
        Componentes.limitar(inicio, 10, "[0-9/]");
        Componentes.limitar(fin, 10, "[0-9/]");
        Componentes.limitar(precio, 9, "[0-9.,]");
    }

    private void cambiarSeleccion(int fila) {
        seleccionada = fila >= 0 && fila < campanas.size() ? campanas.get(fila) : null;
        lblSeleccion.setText(seleccionada == null ? "Ninguna campaña seleccionada" : "Seleccionada: " + seleccionada);
    }

    private void cargarTabla() {
        tabla.clearSelection();
        modelo.setRowCount(0);
        try {
            campanas = gestion.listarCampanas();
            for (Campana c : campanas) {
                modelo.addRow(new Object[] {c.getAnio(), Componentes.fecha(c.getFechaInicio()),
                        Componentes.fecha(c.getFechaFin()), Componentes.dinero(c.getPrecioCuje())});
            }
        } catch (ServicioException ex) {
            campanas = new ArrayList<>();
            Componentes.error(this, ex.getMessage());
        }
        cambiarSeleccion(-1);
    }
}
