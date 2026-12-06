package interfaz;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import modelo.Lote;
import modelo.TipoCultivo;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelLotes extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;

    private final DefaultTableModel modelo = Componentes.modeloTabla(
            "Código", "Nombre", "Área (ha)", "Variedad", "Fecha de trasplante", "Tipo de cultivo");
    private final JTable tabla = Componentes.crearTabla(modelo);
    private final JLabel lblSeleccion = Tema.nota("Ningún lote seleccionado");
    private transient List<Lote> lotes = new ArrayList<>();
    private transient Lote seleccionado;

    public PanelLotes(GestionService gestion) {
        this.gestion = gestion;

        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRegistrar = Tema.botonPrincipal("Registrar lote");
        JButton btnModificar = Tema.botonSecundario("Modificar seleccionado");
        JButton btnEliminar = Tema.botonPeligro("Eliminar seleccionado");

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        add(Componentes.botonera(btnRegistrar, btnModificar, btnEliminar, lblSeleccion), BorderLayout.NORTH);

        add(Componentes.scrollTabla(tabla, "Lotes registrados"), BorderLayout.CENTER);
        add(Tema.nota("Haga clic en una fila para seleccionarla; toque una zona vacía para quitar la selección."),
                BorderLayout.SOUTH);

        Componentes.alCambiarSeleccion(tabla, this::cambiarSeleccion);

        Componentes.deseleccionarAlTocarFuera(tabla, this);
        cargarTabla();
    }

    private void registrar() {
        JTextField txtCodigo = new JTextField(10);
        JTextField txtNombre = new JTextField(24);
        JTextField txtArea = new JTextField(8);
        JTextField txtVariedad = new JTextField(20);
        JTextField txtFecha = new JTextField(10);
        JComboBox<TipoCultivo> cbTipo = new JComboBox<>(TipoCultivo.values());
        cbTipo.setSelectedIndex(-1);
        limitarCampos(txtCodigo, txtNombre, txtArea, txtVariedad, txtFecha);

        DialogoFormulario d = new DialogoFormulario(this, "Registrar lote", "Escriba los datos del nuevo lote.",
                etiquetas(true), new JComponent[] {txtCodigo, txtNombre, txtArea, txtVariedad, txtFecha, cbTipo},
                "Registrar");

        d.setAccion(() -> gestion.registrarLote(txtCodigo.getText(), txtNombre.getText(), txtArea.getText(),
                txtVariedad.getText(), txtFecha.getText(), (TipoCultivo) cbTipo.getSelectedItem()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Lote registrado.");
        }
    }

    private void modificar() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en la fila del lote que desea modificar.");
            return;
        }
        Lote l = seleccionado;
        JTextField txtCodigo = Componentes.campoSoloLectura(l.getCodLote());
        JTextField txtNombre = new JTextField(l.getNombre(), 24);
        JTextField txtArea = new JTextField(Componentes.decimal(l.getArea()), 8);
        JTextField txtVariedad = new JTextField(l.getVariedad(), 20);
        JTextField txtFecha = new JTextField(Componentes.fecha(l.getFechaTrasplante()), 10);
        JComboBox<TipoCultivo> cbTipo = new JComboBox<>(TipoCultivo.values());
        cbTipo.setSelectedItem(l.getTipoCultivo());
        limitarCampos(null, txtNombre, txtArea, txtVariedad, txtFecha);

        DialogoFormulario d = new DialogoFormulario(this, "Modificar lote " + l.getCodLote(),
                "Cambie los datos necesarios. El código no se puede modificar.",
                etiquetas(false), new JComponent[] {txtCodigo, txtNombre, txtArea, txtVariedad, txtFecha, cbTipo},
                "Guardar cambios");
        d.setAccion(() -> gestion.modificarLote(l.getCodLote(), txtNombre.getText(), txtArea.getText(),
                txtVariedad.getText(), txtFecha.getText(), (TipoCultivo) cbTipo.getSelectedItem()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Lote " + l.getCodLote() + " modificado.");
        }
    }

    private void eliminar() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en la fila del lote que desea eliminar.");
            return;
        }
        if (!Componentes.confirmar(this, "¿Eliminar el lote " + seleccionado + "?")) {
            return;
        }
        try {
            gestion.eliminarLote(seleccionado.getCodLote());
            cargarTabla();
            Componentes.info(this, "Lote eliminado.");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private static String[] etiquetas(boolean nuevo) {
        return new String[] {nuevo ? "Código (ej. L-05):" : "Código:", "Nombre (solo letras):",
                "Área en hectáreas (ej. 2,5):", "Variedad sembrada:", "Fecha de trasplante (dd/mm/aaaa):",
                "Tipo de cultivo:"};
    }

    private static void limitarCampos(JTextField codigo, JTextField nombre, JTextField area,
                                      JTextField variedad, JTextField fecha) {
        if (codigo != null) {
            Componentes.limitar(codigo, 6, "[A-Za-z0-9-]");
        }
        Componentes.limitar(nombre, 50, Componentes.SOLO_LETRAS);
        Componentes.limitar(area, 9, "[0-9.,]");
        Componentes.limitar(variedad, 50, "[\\p{L}0-9 ]");
        Componentes.limitar(fecha, 10, "[0-9/]");
    }

    private void cambiarSeleccion(int fila) {
        seleccionado = fila >= 0 && fila < lotes.size() ? lotes.get(fila) : null;
        lblSeleccion.setText(seleccionado == null ? "Ningún lote seleccionado" : "Seleccionado: " + seleccionado);
    }

    private void cargarTabla() {
        tabla.clearSelection();
        modelo.setRowCount(0);
        try {
            lotes = gestion.listarLotes();
            for (Lote l : lotes) {
                modelo.addRow(new Object[] {l.getCodLote(), l.getNombre(), Componentes.decimal(l.getArea()),
                        l.getVariedad(), Componentes.fecha(l.getFechaTrasplante()), l.getTipoCultivo()});
            }
        } catch (ServicioException ex) {
            lotes = new ArrayList<>();
            Componentes.error(this, ex.getMessage());
        }
        cambiarSeleccion(-1);
    }
}
