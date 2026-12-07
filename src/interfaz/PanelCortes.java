package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import estructuras.ListaCortes;
import estructuras.PilaCambios;
import modelo.Campana;
import modelo.CasaCura;
import modelo.Corte;
import modelo.Lote;
import modelo.PisoFoliar;
import modelo.Recolector;
import servicio.CosechaService;
import servicio.GestionService;
import servicio.ServicioException;

public class PanelCortes extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient CosechaService cosecha;
    private final transient GestionService gestion;
    private final transient ListaCortes lista;
    private final transient Runnable alCerrarJornada;

    private final JLabel lblSeleccion = Tema.nota("Ningún corte seleccionado");
    private final JLabel lblEstado = new JLabel();
    private final JLabel lblHistorial = Tema.nota("Nada que deshacer");

    private final PanelLista panelLista;
    private final PanelBarras panelBarras = new PanelBarras();

    private transient Lote[] lotes = new Lote[0];
    private transient Recolector[] recolectores = new Recolector[0];
    private transient CasaCura[] casas = new CasaCura[0];

    private transient Corte seleccionado;

    public PanelCortes(CosechaService cosecha, GestionService gestion, Runnable alCerrarJornada) {
        this.cosecha = cosecha;
        this.gestion = gestion;
        this.lista = cosecha.getLista();
        this.alCerrarJornada = alCerrarJornada;
        this.panelLista = new PanelLista(lista);

        setLayout(new BorderLayout(10, 10));
        setBackground(Tema.CREMA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblEstado.setFont(Tema.NEGRITA);
        lblEstado.setForeground(Tema.VERDE);
        add(lblEstado, BorderLayout.NORTH);
        JComponent columna = crearColumnaBotones();
        add(columna, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.setOpaque(false);
        JScrollPane scroll = new JScrollPane(panelLista);
        scroll.setBorder(Tema.bordeSeccion("Lista enlazada de los cortes del día"));
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(Tema.seccion("Cujes por piso foliar y ocupación de las casas de cura", panelBarras),
                BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        panelLista.setSeleccionListener(this::cambiarSeleccion);

        MouseAdapter quitarAlTocar = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panelLista.limpiarSeleccion();
                cambiarSeleccion(null);
            }
        };
        addMouseListener(quitarAlTocar);
        columna.addMouseListener(quitarAlTocar);
        scroll.addMouseListener(quitarAlTocar);

        cargarCatalogos();
        refrescar();
    }

    private JComponent crearColumnaBotones() {
        JButton btnRegistrar = Tema.botonPrincipal("Registrar corte");
        JButton btnCorregir = Tema.botonSecundario("Corregir corte seleccionado");
        JButton btnAnular = Tema.botonPeligro("Anular corte seleccionado");
        JButton btnDeshacer = Tema.botonSecundario("Deshacer último cambio");
        btnRegistrar.addActionListener(e -> registrar());
        btnCorregir.addActionListener(e -> corregir());
        btnAnular.addActionListener(e -> anular());
        btnDeshacer.addActionListener(e -> deshacer());
        JPanel operaciones = apilar(6, btnRegistrar, btnCorregir, btnAnular, btnDeshacer, lblSeleccion, lblHistorial);

        JButton btnLote = Tema.botonSecundario("Total de hojas por lote");
        JButton btnPiso = Tema.botonSecundario("Total de hojas por piso");
        JButton btnPago = Tema.botonSecundario("Pago de cada recolector");
        btnLote.addActionListener(e -> consultar("Total de hojas por lote", cosecha::totalHojasPorLote));
        btnPiso.addActionListener(e -> consultar("Total de hojas por piso foliar", cosecha::totalHojasPorPiso));
        btnPago.addActionListener(e -> consultar("Pago de cada recolector en el día", cosecha::pagoRecolectoresDelDia));
        JPanel consultas = apilar(6, btnLote, btnPiso, btnPago);

        JButton btnCerrar = Tema.botonPrincipal("Cerrar jornada y guardar");
        btnCerrar.addActionListener(e -> cerrarJornada());
        JPanel fin = apilar(6, btnCerrar,
                Tema.nota("<html>Guarda los cortes en la base de datos<br>y vuelve al inicio de sesión.</html>"));

        JPanel secciones = apilar(8, Tema.seccion("Operaciones", operaciones),
                Tema.seccion("Consultas del día", consultas), Tema.seccion("Fin de la jornada", fin));

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setOpaque(false);
        contenido.add(secciones, BorderLayout.NORTH);

        JScrollPane columna = new JScrollPane(contenido, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        columna.setBorder(BorderFactory.createEmptyBorder());
        columna.setOpaque(false);
        columna.getViewport().setOpaque(false);
        columna.getVerticalScrollBar().setUnitIncrement(16);
        columna.setPreferredSize(new Dimension(300, 0));
        return columna;
    }

    private static JPanel apilar(int separacion, JComponent... componentes) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < componentes.length; i++) {
            c.gridy = i;
            c.insets = new Insets(i == 0 ? 0 : separacion, 0, 0, 0);
            panel.add(componentes[i], c);
        }
        return panel;
    }

    private interface Consulta {
        String obtener() throws ServicioException;
    }

    private void consultar(String titulo, Consulta consulta) {
        try {
            JOptionPane.showMessageDialog(this, areaTexto(consulta.obtener(), 12, 46), titulo,
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private static JScrollPane areaTexto(String texto, int filas, int columnas) {
        JTextArea area = new JTextArea(texto, filas, columnas);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(Tema.CREMA);
        area.setForeground(Tema.TEXTO);
        return new JScrollPane(area);
    }

    public void cargarCatalogos() {
        try {
            lotes = gestion.listarLotes().toArray(new Lote[0]);
            recolectores = gestion.listarRecolectores().toArray(new Recolector[0]);
            casas = gestion.listarCasas().toArray(new CasaCura[0]);
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
        refrescar();
    }

    private void registrar() {
        cargarCatalogos();
        JComboBox<Lote> cbLote = new JComboBox<>();
        Componentes.llenarCombo(cbLote, lotes);
        JComboBox<PisoFoliar> cbPiso = new JComboBox<>(PisoFoliar.values());
        cbPiso.setSelectedIndex(-1);
        JComboBox<Recolector> cbRecolector = new JComboBox<>();
        Componentes.llenarCombo(cbRecolector, recolectores);
        JTextField txtHojas = new JTextField(8);
        JComboBox<CasaCura> cbCasa = new JComboBox<>();
        Componentes.llenarCombo(cbCasa, casas);

        DialogoFormulario d = new DialogoFormulario(this, "Registrar corte",
                "El sistema calcula los cujes: hojas / 100 redondeando hacia arriba.",
                new String[] {"Lote:", "Piso foliar:", "Recolector:", "Cantidad de hojas:", "Casa de cura:"},
                new JComponent[] {cbLote, cbPiso, cbRecolector, campoHojas(txtHojas), cbCasa}, "Registrar");
        Corte[] creado = new Corte[1];
        d.setAccion(() -> creado[0] = cosecha.registrarCorte(
                (Lote) cbLote.getSelectedItem(),
                (PisoFoliar) cbPiso.getSelectedItem(),
                (Recolector) cbRecolector.getSelectedItem(),
                txtHojas.getText(),
                (CasaCura) cbCasa.getSelectedItem()));
        if (d.mostrar()) {
            refrescar();
            Corte c = creado[0];
            Componentes.info(this, "Corte Nº " + c.getNumCorte() + " registrado: " + c.getCantidadHojas()
                    + " hojas de " + c.getPiso().getTexto() + " en " + c.getNombreLote()
                    + " = " + c.getCantidadCujes() + " cujes enviados a la casa " + c.getCodCasa() + ".");
        }
    }

    private void corregir() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en el nodo del corte que desea corregir.");
            return;
        }
        cargarCatalogos();
        Corte c = seleccionado;
        JComboBox<Recolector> cbRecolector = new JComboBox<>();
        Componentes.llenarCombo(cbRecolector, recolectores);
        seleccionarRecolector(cbRecolector, c.getCodRec());
        JTextField txtHojas = new JTextField(String.valueOf(c.getCantidadHojas()), 8);
        JComboBox<CasaCura> cbCasa = new JComboBox<>();
        Componentes.llenarCombo(cbCasa, casas);
        seleccionarCasa(cbCasa, c.getCodCasa());

        DialogoFormulario d = new DialogoFormulario(this, "Corregir corte Nº " + c.getNumCorte(),
                "El lote y el piso no se corrigen: si están mal, anule el corte y regístrelo de nuevo.",
                new String[] {"Lote:", "Piso foliar:", "Recolector:", "Cantidad de hojas:", "Casa de cura:"},
                new JComponent[] {Componentes.campoSoloLectura(c.getCodLote() + " - " + c.getNombreLote()),
                        Componentes.campoSoloLectura(c.getPiso().getTexto()), cbRecolector,
                        campoHojas(txtHojas), cbCasa},
                "Guardar corrección");
        d.setAccion(() -> cosecha.corregirCorte(c.getNumCorte(), (Recolector) cbRecolector.getSelectedItem(),
                txtHojas.getText(), (CasaCura) cbCasa.getSelectedItem()));
        if (d.mostrar()) {
            refrescar();
            Componentes.info(this, "Corte Nº " + c.getNumCorte() + " corregido.");
        }
    }

    private void anular() {
        if (seleccionado == null) {
            Componentes.error(this, "Primero haga clic en el nodo del corte que desea anular.");
            return;
        }
        int num = seleccionado.getNumCorte();
        if (!Componentes.confirmar(this, "¿Anular el corte Nº " + num + "? Se eliminará su nodo de la lista.")) {
            return;
        }
        try {
            cosecha.anularCorte(num);
            quitarSeleccion();
            refrescar();
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private void deshacer() {
        try {
            String descripcion = cosecha.deshacer();
            quitarSeleccion();
            refrescar();
            Componentes.info(this, "Se deshizo la " + descripcion + ".");
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private void cerrarJornada() {
        try {
            String resumen = cosecha.resumenJornada();
            Object[] opciones = {"Aceptar y guardar", "Cancelar"};
            int opcion = JOptionPane.showOptionDialog(this, areaTexto(resumen, 20, 52),
                    "Resumen de la jornada: ¿guardar en la base de datos y cerrar la sesión?",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (opcion != 0) {
                return;
            }
            int cantidad = lista.getTamano();
            cosecha.cerrarJornada();
            Componentes.info(this, "Se guardaron " + cantidad + " cortes y sus pagos pendientes.\n"
                    + "La jornada quedó cerrada: se volverá a la ventana de inicio de sesión.");
            alCerrarJornada.run();
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private static JPanel campoHojas(JTextField txtHojas) {
        Componentes.limitar(txtHojas, 6, "[0-9]");
        JLabel lblCujes = new JLabel();
        lblCujes.setFont(Tema.NEGRITA);
        lblCujes.setForeground(Tema.VERDE);
        Runnable mostrar = () -> {
            String texto = txtHojas.getText().trim();
            lblCujes.setText(texto.isEmpty() ? "= 0 cujes"
                    : "= " + Corte.calcularCujes(Integer.parseInt(texto)) + " cujes");
        };
        txtHojas.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { mostrar.run(); }
            @Override public void removeUpdate(DocumentEvent e) { mostrar.run(); }
            @Override public void changedUpdate(DocumentEvent e) { mostrar.run(); }
        });
        mostrar.run();
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.add(txtHojas, BorderLayout.CENTER);
        fila.add(lblCujes, BorderLayout.EAST);
        return fila;
    }

    private void cambiarSeleccion(Corte c) {
        seleccionado = c;
        lblSeleccion.setText(c == null ? "Ningún corte seleccionado"
                : "<html>Seleccionado: corte Nº " + c.getNumCorte() + "<br>(" + c.getNombreLote() + ", "
                        + c.getPiso().getTexto() + ")<br>Recolector: " + nombreRecolector(c.getCodRec())
                        + "</html>");
    }

    private String nombreRecolector(String codRec) {
        for (Recolector r : recolectores) {
            if (r.getCodRec().equals(codRec)) {
                return codRec + "<br>" + r.getNombre();
            }
        }
        return codRec;
    }

    private void quitarSeleccion() {
        panelLista.limpiarSeleccion();
        cambiarSeleccion(null);
    }

    private void refrescar() {
        panelLista.actualizar();
        if (seleccionado != null) {
            cambiarSeleccion(lista.buscar(seleccionado.getNumCorte()));
        }
        int[] cujesHoy = new int[casas.length];
        for (int i = 0; i < casas.length; i++) {
            cujesHoy[i] = lista.cujesCasa(casas[i].getCodCasa());
        }
        panelBarras.setDatos(lista.cujesPorPiso(), casas, cujesHoy);

        String campana;
        try {
            Campana c = cosecha.getCampanaActiva();
            campana = c + " · precio por cuje: " + Componentes.dinero(c.getPrecioCuje());
        } catch (ServicioException ex) {
            campana = ex.getMessage();
        }
        lblEstado.setText(campana + "   ·   Cortes en la lista del día: " + lista.getTamano());

        PilaCambios historial = cosecha.getHistorial();
        if (historial.estaVacia()) {
            lblHistorial.setText("Nada que deshacer");
        } else {
            lblHistorial.setText("<html>Último cambio: " + historial.verTope().getDescripcion()
                    + "<br>(" + historial.getTamano() + " en la pila)</html>");
        }
    }

    private static void seleccionarRecolector(JComboBox<Recolector> combo, String cod) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getCodRec().equals(cod)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private static void seleccionarCasa(JComboBox<CasaCura> combo, String cod) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getCodCasa().equals(cod)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
