package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import servicio.ServicioException;
import servicio.SinCambiosException;

public class DialogoFormulario extends JDialog {
    private static final long serialVersionUID = 1L;

    public interface Accion {
        void ejecutar() throws ServicioException;
    }

    private final JComponent[] campos;
    private transient Accion accion;
    private transient Runnable alLimpiar;
    private boolean aceptado;

    public DialogoFormulario(Component padre, String titulo, String indicacion,
                             String[] etiquetas, JComponent[] campos, String textoGuardar) {
        super(SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
        this.campos = campos;

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Tema.CREMA);
        contenido.add(new Tema.Encabezado(titulo, indicacion), BorderLayout.NORTH);

        JPanel form = Componentes.formulario(etiquetas, campos);
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));
        contenido.add(form, BorderLayout.CENTER);

        JButton btnGuardar = Tema.botonPrincipal(textoGuardar);
        JButton btnLimpiar = Tema.botonSecundario("Limpiar");
        JButton btnCancelar = Tema.botonSecundario("Cancelar");
        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(6, 18, 14, 18));
        botones.add(btnGuardar);
        botones.add(btnLimpiar);
        botones.add(btnCancelar);
        contenido.add(botones, BorderLayout.SOUTH);
        setContentPane(contenido);

        getRootPane().setDefaultButton(btnGuardar);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setMinimumSize(new java.awt.Dimension(Math.max(getWidth(), 460), getHeight()));
        Window w = SwingUtilities.getWindowAncestor(padre);
        setLocationRelativeTo(w);
    }

    public void setAccion(Accion accion) {
        this.accion = accion;
    }

    public void setAlLimpiar(Runnable alLimpiar) {
        this.alLimpiar = alLimpiar;
    }

    public boolean mostrar() {
        aceptado = false;
        setVisible(true);
        return aceptado;
    }

    private void guardar() {
        try {
            accion.ejecutar();
            aceptado = true;
            dispose();
        } catch (SinCambiosException ex) {
            Componentes.aviso(this, ex.getMessage());
        } catch (ServicioException ex) {
            Componentes.error(this, ex.getMessage());
        }
    }

    private void limpiar() {
        for (JComponent c : campos) {
            limpiarCampo(c);
        }
        if (alLimpiar != null) {
            alLimpiar.run();
        }
    }

    private void limpiarCampo(Component c) {
        if (c instanceof JTextField t) {
            if (t.isEditable() && t.isEnabled()) {
                t.setText("");
            }
        } else if (c instanceof JComboBox<?> combo) {
            if (combo.isEnabled()) {
                combo.setSelectedIndex(-1);
            }
        } else if (c instanceof java.awt.Container cont) {
            for (Component hijo : cont.getComponents()) {
                limpiarCampo(hijo);
            }
        }
    }
}
