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

import estructuras.ListaCortes;
import modelo.Recolector;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelRecolectores extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;
    private final transient ListaCortes listaDelDia;
    private final transient Runnable alCambiar;

    private final DefaultTableModel modelo =
            Componentes.modeloTabla("Código", "Nombre y apellidos", "Carné de identidad", "Teléfono");
    private final JTable tabla = Componentes.crearTabla(modelo);
    private final JLabel lblSeleccion = Tema.nota("Ningún recolector seleccionado");

    private transient List<Recolector> recolectores = new ArrayList<>();
    private transient Recolector seleccionado;

    public PanelRecolectores(GestionService gestion, ListaCortes listaDelDia, Runnable alCambiar) {
        this.gestion = gestion;
        this.listaDelDia = listaDelDia;
        this.alCambiar = alCambiar;

        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRegistrar = Tema.botonPrincipal("Registrar recolector");
        JButton btnModificar = Tema.botonSecundario("Modificar seleccionado");
        JButton btnEliminar = Tema.botonPeligro("Eliminar seleccionado");

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        add(Componentes.botonera(btnRegistrar, btnModificar, btnEliminar, lblSeleccion), BorderLayout.NORTH);

        add(Componentes.scrollTabla(tabla, "Recolectores registrados"), BorderLayout.CENTER);
        add(Tema.nota("Carné: 11 dígitos; los 6 primeros son la fecha de nacimiento (AAMMDD) y el 7.º el siglo "
                + "(0-5 = 1900, 6-8 = 2000). Edad de 18 a 75 años. Teléfono: 8 dígitos."),
                BorderLayout.SOUTH);

        Componentes.alCambiarSeleccion(tabla, this::cambiarSeleccion);

        Componentes.deseleccionarAlTocarFuera(tabla, this);
        cargarTabla();
    }

    private static final String[] ETIQUETAS = {"Código (ej. R-11):", "Nombre y apellidos (solo letras):",
            "Carné de identidad (11 dígitos):", "Teléfono (8 dígitos, opcional):"};

    private void registrar() {
        JTextField txtCodigo = new JTextField(10);
        JTextField txtNombre = new JTextField(26);
        JTextField txtCi = new JTextField(11);
        JTextField txtTelefono = new JTextField(8);
        Componentes.limitar(txtCodigo, 5, "[A-Za-z0-9-]");
        limitarDatos(txtNombre, txtCi, txtTelefono);

        DialogoFormulario d = new DialogoFormulario(this, "Registrar recolector",
                "Escriba los datos del trabajador.", ETIQUETAS,
                new JComponent[] {txtCodigo, txtNombre, txtCi, txtTelefono}, "Registrar");
        d.setAccion(() -> gestion.registrarRecolector(txtCodigo.getText(), txtNombre.getText(),
                txtCi.getText(), txtTelefono.getText()));
        if (d.mostrar()) {
            despuesDeCambiar();
            Componentes.info(this, "Recolector registrado.");
        }
    }

    private void modificar() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en la fila del recolector que desea modificar.");
            return;
        }
        Recolector r = seleccionado;
        JTextField txtNombre = new JTextField(r.getNombre(), 26);
        JTextField txtCi = new JTextField(r.getCi(), 11);
        JTextField txtTelefono = new JTextField(r.getTelefono() == null ? "" : r.getTelefono(), 8);
        limitarDatos(txtNombre, txtCi, txtTelefono);

        DialogoFormulario d = new DialogoFormulario(this, "Modificar recolector " + r.getCodRec(),
                "El código no se puede modificar.", ETIQUETAS,
                new JComponent[] {Componentes.campoSoloLectura(r.getCodRec()), txtNombre, txtCi, txtTelefono},
                "Guardar cambios");
        d.setAccion(() -> gestion.modificarRecolector(r.getCodRec(), txtNombre.getText(), txtCi.getText(),
                txtTelefono.getText()));
        if (d.mostrar()) {
            despuesDeCambiar();
            Componentes.info(this, "Recolector " + r.getCodRec() + " modificado.");
        }
    }

    private void eliminar() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en la fila del recolector que desea eliminar.");
            return;
        }
        if (!Componentes.confirmar(this, "¿Eliminar al recolector " + seleccionado + "?")) {
            return;
        }
        try {
            gestion.eliminarRecolector(seleccionado.getCodRec(), listaDelDia);
            despuesDeCambiar();
            Componentes.info(this, "Recolector eliminado.");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private static void limitarDatos(JTextField nombre, JTextField ci, JTextField telefono) {
        Componentes.limitar(nombre, 100, Componentes.SOLO_LETRAS);
        Componentes.limitar(ci, 11, "[0-9]");
        Componentes.limitar(telefono, 8, "[0-9]");
    }

    private void despuesDeCambiar() {
        cargarTabla();
        alCambiar.run();
    }

    private void cambiarSeleccion(int fila) {
        seleccionado = fila >= 0 && fila < recolectores.size() ? recolectores.get(fila) : null;
        lblSeleccion.setText(seleccionado == null ? "Ningún recolector seleccionado" : "Seleccionado: " + seleccionado);
    }

    private void cargarTabla() {
        tabla.clearSelection();
        modelo.setRowCount(0);
        try {
            recolectores = gestion.listarRecolectores();
            for (Recolector r : recolectores) {
                modelo.addRow(new Object[] {r.getCodRec(), r.getNombre(), r.getCi(),
                        r.getTelefono() == null ? "" : r.getTelefono()});
            }
        } catch (ServicioException ex) {
            recolectores = new ArrayList<>();
            Componentes.error(this, ex.getMessage());
        }
        cambiarSeleccion(-1);
    }
}
