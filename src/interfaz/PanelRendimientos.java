package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

import modelo.Campana;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelRendimientos extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GestionService gestion;
    private final JComboBox<Campana> cbCampana = new JComboBox<>();
    private final DefaultTableModel modeloCampana = Componentes.modeloTabla(
            "Código", "Lote", "Área (ha)", "Cortes", "Hojas", "Cujes", "Hojas por ha");
    private final DefaultTableModel modeloComparacion = Componentes.modeloTabla(
            "Código", "Lote", "Campaña", "Hojas", "Cujes", "Hojas por ha");

    public PanelRendimientos(GestionService gestion) {
        this.gestion = gestion;
        setLayout(new BorderLayout(8, 8));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnConsultar = Tema.botonPrincipal("Consultar");
        btnConsultar.addActionListener(e -> consultar());
        JLabel lblCampana = new JLabel("Campaña:");
        lblCampana.setFont(Tema.NEGRITA);
        lblCampana.setForeground(Tema.TABACO);
        add(Componentes.botonera(lblCampana, cbCampana, btnConsultar), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 10));
        centro.setOpaque(false);
        centro.add(Componentes.scrollTabla(Componentes.crearTabla(modeloCampana),
                "Rendimiento acumulado de cada lote en la campaña"));
        centro.add(Componentes.scrollTabla(Componentes.crearTabla(modeloComparacion),
                "Rendimiento de cada lote por campaña (para planificar)"));
        add(centro, BorderLayout.CENTER);

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                recargar();
            }
        });
        recargar();
    }

    public void recargar() {
        Campana anterior = (Campana) cbCampana.getSelectedItem();
        try {
            Campana[] campanas = gestion.listarCampanas().toArray(new Campana[0]);
            Componentes.llenarCombo(cbCampana, campanas);
            int elegida = campanas.length > 0 ? 0 : -1;
            for (int i = 0; anterior != null && i < campanas.length; i++) {
                if (campanas[i].getAnio() == anterior.getAnio()) {
                    elegida = i;
                }
            }
            cbCampana.setSelectedIndex(elegida);
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
        consultar();
    }

    private void consultar() {
        modeloCampana.setRowCount(0);
        modeloComparacion.setRowCount(0);
        Campana c = (Campana) cbCampana.getSelectedItem();
        try {
            if (c != null) {
                for (Object[] fila : gestion.rendimientoLotes(c.getAnio())) {
                    modeloCampana.addRow(fila);
                }
            }
            for (Object[] fila : gestion.rendimientoPorCampana()) {
                modeloComparacion.addRow(fila);
            }
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }
}
