package interfaz;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import modelo.CasaCura;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelCasas extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;

    private final DefaultTableModel modelo = Componentes.modeloTabla(
            "Código", "Nombre", "Capacidad (cujes)", "Cujes ocupados", "Cujes libres");
    private final JTable tabla = Componentes.crearTabla(modelo);
    private final JLabel lblSeleccion = Tema.nota("Ninguna casa seleccionada");

    private transient List<CasaCura> casas = new ArrayList<>();
    private transient CasaCura seleccionada;

    public PanelCasas(GestionService gestion) {
        this.gestion = gestion;

        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRegistrar = Tema.botonPrincipal("Registrar casa");
        JButton btnModificar = Tema.botonSecundario("Modificar seleccionada");
        JButton btnLiberar = Tema.botonSecundario("Liberar cujes curados");
        JButton btnEliminar = Tema.botonPeligro("Eliminar seleccionada");

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnLiberar.addActionListener(e -> liberar());
        btnEliminar.addActionListener(e -> eliminar());
        add(Componentes.botonera(btnRegistrar, btnModificar, btnLiberar, btnEliminar, lblSeleccion),
                BorderLayout.NORTH);

        add(Componentes.scrollTabla(tabla, "Casas de cura"), BorderLayout.CENTER);
        add(Tema.nota("La capacidad se puede modificar (por ejemplo, si la casa se amplía), pero no puede quedar por debajo de los cujes ocupados."),
                BorderLayout.SOUTH);

        Componentes.alCambiarSeleccion(tabla, this::cambiarSeleccion);

        Componentes.deseleccionarAlTocarFuera(tabla, this);
        cargarTabla();
    }

    private void registrar() {
        JTextField txtCodigo = new JTextField(10);
        JTextField txtNombre = new JTextField(24);
        JTextField txtCapacidad = new JTextField(8);
        Componentes.limitar(txtCodigo, 6, "[A-Za-z0-9-]");
        Componentes.limitar(txtNombre, 50, Componentes.SOLO_LETRAS);
        Componentes.limitar(txtCapacidad, 6, "[0-9]");

        DialogoFormulario d = new DialogoFormulario(this, "Registrar casa de cura",
                "La casa se registra vacía (0 cujes ocupados).",
                new String[] {"Código (ej. CC-04):", "Nombre (solo letras):", "Capacidad en cujes:"},
                new JComponent[] {txtCodigo, txtNombre, txtCapacidad}, "Registrar");
        d.setAccion(() -> gestion.registrarCasa(txtCodigo.getText(), txtNombre.getText(), txtCapacidad.getText()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Casa de cura registrada (vacía, con 0 cujes ocupados).");
        }
    }

    private void modificar() {
        if (seleccionada == null) {
            Componentes.error(this, "Primero haga clic en la fila de la casa que desea modificar.");
            return;
        }
        CasaCura c = seleccionada;
        JTextField txtNombre = new JTextField(c.getNombre(), 24);
        JTextField txtCapacidad = new JTextField(String.valueOf(c.getCapacidad()), 8);
        Componentes.limitar(txtNombre, 50, Componentes.SOLO_LETRAS);
        Componentes.limitar(txtCapacidad, 6, "[0-9]");

        DialogoFormulario d = new DialogoFormulario(this, "Modificar casa " + c.getCodCasa(),
                "La capacidad no puede ser menor que los cujes ocupados (" + c.getCujesOcupados() + ").",
                new String[] {"Código:", "Nombre (solo letras):", "Capacidad en cujes:", "Cujes ocupados:"},
                new JComponent[] {Componentes.campoSoloLectura(c.getCodCasa()), txtNombre, txtCapacidad,
                        Componentes.campoSoloLectura(String.valueOf(c.getCujesOcupados()))},
                "Guardar cambios");
        d.setAccion(() -> gestion.modificarCasa(c.getCodCasa(), txtNombre.getText(), txtCapacidad.getText()));
        if (d.mostrar()) {
            cargarTabla();
            Componentes.info(this, "Casa " + c.getCodCasa() + " modificada.");
        }
    }

    private void liberar() {
        if (seleccionada == null) {
            Componentes.error(this, "Primero haga clic en la fila de la casa de la que salen los cujes.");
            return;
        }

        String cantidad = JOptionPane.showInputDialog(this,
                "¿Cuántos cujes curados salen de la " + seleccionada.getNombre() + "?\n(Ocupados ahora: "
                        + seleccionada.getCujesOcupados() + ")",
                "Liberar cujes", JOptionPane.QUESTION_MESSAGE);
        if (cantidad == null) {
            return;
        }
        try {
            gestion.liberarCujes(seleccionada.getCodCasa(), cantidad);
            cargarTabla();
            Componentes.info(this, "Cujes liberados.");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        if (seleccionada == null) {
            Componentes.error(this, "Primero haga clic en la fila de la casa que desea eliminar.");
            return;
        }
        if (!Componentes.confirmar(this, "¿Eliminar la casa de cura " + seleccionada + "?")) {
            return;
        }
        try {
            gestion.eliminarCasa(seleccionada.getCodCasa());
            cargarTabla();
            Componentes.info(this, "Casa de cura eliminada.");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private void cambiarSeleccion(int fila) {
        seleccionada = fila >= 0 && fila < casas.size() ? casas.get(fila) : null;
        lblSeleccion.setText(seleccionada == null ? "Ninguna casa seleccionada" : "Seleccionada: " + seleccionada);
    }

    private void cargarTabla() {
        tabla.clearSelection();
        modelo.setRowCount(0);
        try {
            casas = gestion.listarCasas();
            for (CasaCura c : casas) {
                modelo.addRow(new Object[] {c.getCodCasa(), c.getNombre(), c.getCapacidad(),
                        c.getCujesOcupados(), c.getDisponibles()});
            }
        } catch (ServicioException ex) {
            casas = new ArrayList<>();
            Componentes.error(this, ex.getMessage());
        }
        cambiarSeleccion(-1);
    }
}
