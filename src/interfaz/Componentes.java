package interfaz;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.function.IntConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import servicio.Validador;

public final class Componentes {
    private Componentes() {
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar la operación",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String pregunta) {
        return JOptionPane.showConfirmDialog(padre, pregunta, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static JPanel formulario(String[] etiquetas, JComponent[] campos) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < etiquetas.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            g.fill = GridBagConstraints.NONE;
            g.weightx = 0;
            JLabel etiqueta = new JLabel(etiquetas[i]);
            etiqueta.setFont(Tema.NEGRITA);
            etiqueta.setForeground(Tema.TABACO);
            panel.add(etiqueta, g);

            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            panel.add(campos[i], g);
        }
        return panel;
    }

    public static JTextField campoSoloLectura(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setEditable(false);
        campo.setFocusable(false);
        campo.setBackground(Tema.PERGAMINO);
        campo.setForeground(Tema.TABACO);
        return campo;
    }

    public static final String SOLO_LETRAS = "[\\p{L} ]";

    public static void limitar(JTextField campo, int largo, String permitidos) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int pos, String texto, AttributeSet a)
                    throws BadLocationException {
                replace(fb, pos, 0, texto, a);
            }

            @Override
            public void replace(FilterBypass fb, int pos, int quitar, String texto, AttributeSet a)
                    throws BadLocationException {
                if (texto == null) {
                    texto = "";
                }
                if (permitidos != null) {
                    StringBuilder sb = new StringBuilder();
                    for (char ch : texto.toCharArray()) {
                        if (String.valueOf(ch).matches(permitidos)) {
                            sb.append(ch);
                        }
                    }
                    texto = sb.toString();
                }
                int nuevoLargo = fb.getDocument().getLength() - quitar + texto.length();
                if (nuevoLargo <= largo) {
                    super.replace(fb, pos, quitar, texto, a);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }

    public static DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setSelectionBackground(Tema.VERDE);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(Tema.PERGAMINO);
        tabla.setShowVerticalLines(false);

        DefaultTableCellRenderer cabecera = new DefaultTableCellRenderer();
        cabecera.setBackground(Tema.TABACO);
        cabecera.setForeground(Tema.CREMA);
        cabecera.setFont(Tema.NEGRITA);
        cabecera.setHorizontalAlignment(SwingConstants.LEFT);
        cabecera.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        cabecera.setOpaque(true);
        tabla.getTableHeader().setDefaultRenderer(cabecera);

        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, sel, false, fila, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) {
                    setBackground(fila % 2 == 0 ? Color.WHITE : Tema.CREMA);
                    setForeground(Tema.TEXTO);
                }
                return this;
            }
        };
        tabla.setDefaultRenderer(Object.class, celdas);
        tabla.setDefaultRenderer(Number.class, celdas);
        tabla.setDefaultRenderer(Integer.class, celdas);
        tabla.setDefaultRenderer(Double.class, celdas);
        return tabla;
    }

    public static JScrollPane scrollTabla(JTable tabla, String titulo) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(Tema.bordeSeccion(titulo));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static void alCambiarSeleccion(JTable tabla, IntConsumer accion) {
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                accion.accept(tabla.getSelectedRow());
            }
        });
    }

    public static void deseleccionarAlTocarFuera(JTable tabla, JComponent panelRaiz) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (tabla.rowAtPoint(e.getPoint()) < 0) {
                    tabla.clearSelection();
                }
            }
        });
        panelRaiz.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                tabla.clearSelection();
            }
        });
    }

    public static JPanel botonera(JComponent... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setOpaque(false);
        for (JComponent c : componentes) {
            panel.add(c);
        }
        return panel;
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(Validador.FORMATO_FECHA);
    }

    public static String dinero(double valor) {
        return String.format("%.2f", valor).replace('.', ',');
    }

    public static String decimal(double valor) {
        String s = String.format("%.2f", valor).replace('.', ',');
        return s.endsWith(",00") ? s.substring(0, s.length() - 3) : s.endsWith("0") ? s.substring(0, s.length() - 1) : s;
    }

    public static <T> void llenarCombo(JComboBox<T> combo, T[] elementos) {
        combo.removeAllItems();
        for (T e : elementos) {
            combo.addItem(e);
        }
        combo.setSelectedIndex(-1);
    }

    public static JButton boton(String texto, Tema.TipoBoton tipo) {
        return Tema.boton(texto, tipo);
    }
}
