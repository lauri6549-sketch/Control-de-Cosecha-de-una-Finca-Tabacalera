package interfaz;

import java.awt.BorderLayout;
import java.awt.event.HierarchyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import estructuras.ColaPagos;
import estructuras.NodoPago;
import modelo.Pago;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelPagos extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;

    private final DefaultTableModel modelo = Componentes.modeloTabla(
            "Posición", "Fecha", "Código", "Recolector", "Cujes", "Precio por cuje", "Monto");
    private final JTable tabla = Componentes.crearTabla(modelo);
    private final PanelCola panelCola = new PanelCola();
    private final JLabel lblSiguiente = new JLabel();

    private transient ColaPagos cola = new ColaPagos();

    public PanelPagos(GestionService gestion) {
        this.gestion = gestion;
        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAprobar = Tema.botonPrincipal("Aprobar siguiente pago (frente de la cola)");
        JButton btnActualizar = Tema.botonSecundario("Actualizar");
        btnAprobar.addActionListener(e -> aprobarSiguiente());
        btnActualizar.addActionListener(e -> cargar());
        lblSiguiente.setFont(Tema.NEGRITA);
        lblSiguiente.setForeground(Tema.VERDE);

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.setOpaque(false);
        norte.add(Componentes.botonera(btnAprobar, btnActualizar, lblSiguiente), BorderLayout.NORTH);
        JScrollPane scrollCola = new JScrollPane(panelCola);
        scrollCola.setBorder(Tema.bordeSeccion("Cola de pagos pendientes (FIFO)"));
        norte.add(scrollCola, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        add(Componentes.scrollTabla(tabla, "Pagos en orden de atención"), BorderLayout.CENTER);

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                cargar();
            }
        });
        cargar();
    }

    private void cargar() {
        try {
            cola = gestion.cargarColaPagos();
        } catch (ServicioException ex) {
            cola = new ColaPagos();
            Componentes.error(this, ex.getMessage());
        }
        mostrar();
    }

    private void mostrar() {
        panelCola.setCola(cola);
        modelo.setRowCount(0);
        NodoPago actual = cola.getFrente();
        int posicion = 1;
        while (actual != null) {
            Pago p = actual.getDato();
            modelo.addRow(new Object[] {posicion, Componentes.fecha(p.getFecha()), p.getCodRec(),
                    p.getNombreRecolector(), p.getTotalCujes(), Componentes.dinero(p.getPrecioCuje()),
                    Componentes.dinero(p.getMonto())});
            actual = actual.getSiguiente();
            posicion++;
        }
        if (cola.estaVacia()) {
            lblSiguiente.setText("No hay pagos pendientes.");
        } else {
            Pago p = cola.verFrente();
            lblSiguiente.setText("Siguiente: " + p.getNombreRecolector() + " · " + Componentes.fecha(p.getFecha())
                    + " · " + Componentes.dinero(p.getMonto()) + "   (pendientes: " + cola.getTamano() + ")");
        }
    }

    private void aprobarSiguiente() {
        if (cola.estaVacia()) {
            Componentes.error(this, "No hay pagos pendientes de aprobación.");
            return;
        }
        Pago p = cola.verFrente();
        if (!Componentes.confirmar(this, "¿Aprobar el pago de " + p.getNombreRecolector() + " del "
                + Componentes.fecha(p.getFecha()) + " por " + Componentes.dinero(p.getMonto()) + "?")) {
            return;
        }
        try {
            Pago aprobado = gestion.aprobarSiguientePago(cola);
            mostrar();
            Componentes.info(this, "Pago de " + aprobado.getNombreRecolector() + " aprobado. Salió del frente de la cola.");
        } catch (ServicioException ex) {
            mostrar();
            Componentes.error(this, ex.getMessage());
        }
    }
}
