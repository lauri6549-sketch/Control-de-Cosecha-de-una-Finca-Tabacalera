import javax.swing.SwingUtilities;

import interfaz.Tema;
import interfaz.VentanaLogin;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new VentanaLogin().setVisible(true);
        });
    }
}
