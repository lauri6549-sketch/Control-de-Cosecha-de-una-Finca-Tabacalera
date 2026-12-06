package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import modelo.Usuario;
import servicio.GestionService;
import servicio.ServicioException;

public class VentanaLogin extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField txtUsuario = new JTextField(18);

    private final JPasswordField txtClave = new JPasswordField(18);

    public VentanaLogin() {
        super("Control de cosecha - Iniciar sesión");

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        Componentes.limitar(txtUsuario, 30, null);

        JPanel form = Componentes.formulario(new String[] {"Usuario:", "Contraseña:"},
                new JComponent[] {txtUsuario, txtClave});
        form.setBorder(BorderFactory.createEmptyBorder(18, 26, 6, 26));

        JButton btnEntrar = Tema.botonPrincipal("Entrar");
        btnEntrar.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(btnEntrar);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(4, 0, 18, 0));
        botones.add(btnEntrar);

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Tema.CREMA);
        contenido.add(new Tema.Encabezado("Finca Tabacalera", "Control de cosecha · Vueltabajo"),
                BorderLayout.NORTH);
        contenido.add(form, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        setContentPane(contenido);

        pack();
        setMinimumSize(new java.awt.Dimension(420, getHeight()));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        try {
            Usuario u = GestionService.autenticar(txtUsuario.getText(), new String(txtClave.getPassword()));
            new VentanaPrincipal(u).setVisible(true);
            dispose();
        } catch (ServicioException ex) {
            txtClave.setText("");
            Componentes.error(this, ex.getMessage());
        }
    }
}
