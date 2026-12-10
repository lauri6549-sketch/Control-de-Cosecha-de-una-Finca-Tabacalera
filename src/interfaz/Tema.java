package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

public final class Tema {
    public static final Color TABACO = new Color(0x3B, 0x24, 0x16);

    public static final Color CARMELITA = new Color(0x8B, 0x5A, 0x2B);

    public static final Color CARAMELO = new Color(0xC0, 0x8A, 0x55);

    public static final Color VERDE = new Color(0x2E, 0x5E, 0x3A);

    public static final Color VERDE_CLARO = new Color(0x7C, 0xA3, 0x66);

    public static final Color CREMA = new Color(0xF6, 0xEF, 0xE2);

    public static final Color PERGAMINO = new Color(0xEA, 0xDC, 0xC3);

    public static final Color DORADO = new Color(0xC9, 0xA2, 0x4D);

    public static final Color ROJO_TIERRA = new Color(0x9A, 0x3B, 0x2E);

    public static final Color TEXTO = new Color(0x2B, 0x1D, 0x14);

    public static final Font TITULO = new Font("Georgia", Font.BOLD, 22);
    public static final Font SUBTITULO = new Font("Georgia", Font.ITALIC, 13);
    public static final Font SECCION = new Font("Georgia", Font.BOLD, 14);

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);

    public enum TipoBoton { PRINCIPAL, SECUNDARIO, PELIGRO, ACENTO }

    private Tema() {
    }

    public static void aplicar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }

        UIManager.put("control", new ColorUIResource(CREMA));
        UIManager.put("nimbusBase", new ColorUIResource(CARMELITA));
        UIManager.put("nimbusBlueGrey", new ColorUIResource(PERGAMINO));
        UIManager.put("nimbusFocus", new ColorUIResource(DORADO));
        UIManager.put("nimbusSelectionBackground", new ColorUIResource(VERDE));
        UIManager.put("nimbusSelectedText", new ColorUIResource(Color.WHITE));
        UIManager.put("nimbusLightBackground", new ColorUIResource(new Color(0xFF, 0xFC, 0xF6)));
        UIManager.put("text", new ColorUIResource(TEXTO));
        UIManager.put("info", new ColorUIResource(CREMA));
        UIManager.put("Table.alternateRowColor", new ColorUIResource(CREMA));

        FontUIResource fuente = new FontUIResource(NORMAL);
        for (String clave : new String[] {"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "Table.font", "TableHeader.font", "TabbedPane.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "TextArea.font", "TitledBorder.font", "ToolTip.font", "List.font"}) {
            UIManager.put(clave, fuente);
        }

        UIManager.put("Label.contentMargins", new javax.swing.plaf.InsetsUIResource(0, 0, 0, 4));

        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
    }

    public static JButton boton(String texto, TipoBoton tipo) {
        return new Boton(texto, tipo);
    }

    public static JButton botonPrincipal(String texto) {
        return boton(texto, TipoBoton.PRINCIPAL);
    }

    public static JButton botonSecundario(String texto) {
        return boton(texto, TipoBoton.SECUNDARIO);
    }

    public static JButton botonPeligro(String texto) {
        return boton(texto, TipoBoton.PELIGRO);
    }

    private static final class Boton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color base;

        Boton(String texto, TipoBoton tipo) {
            super(texto);
            base = switch (tipo) {
                case PRINCIPAL -> VERDE;
                case SECUNDARIO -> CARMELITA;
                case PELIGRO -> ROJO_TIERRA;
                case ACENTO -> DORADO;
            };
            setForeground(tipo == TipoBoton.ACENTO ? TABACO : Color.WHITE);
            setFont(NEGRITA);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setMargin(new Insets(7, 16, 7, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (!isEnabled()) {
                c = new Color(0xB8, 0xAD, 0x9C);
            } else if (getModel().isPressed()) {
                c = base.darker();
            } else if (getModel().isRollover()) {
                c = mezclar(base, Color.WHITE, 0.18);
            }
            g.setColor(c);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (isFocusOwner()) {
                g.setColor(DORADO);
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static Color mezclar(Color a, Color b, double proporcion) {
        double p = Math.max(0, Math.min(1, proporcion));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * p),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * p),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * p));
    }

    public static final class Encabezado extends JPanel {
        private static final long serialVersionUID = 1L;

        public Encabezado(String titulo, String subtitulo) {
            super(new java.awt.BorderLayout(12, 0));
            setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));
            JPanel textos = new JPanel(new java.awt.GridLayout(0, 1, 0, 2));
            textos.setOpaque(false);
            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(TITULO);
            lblTitulo.setForeground(CREMA);
            textos.add(lblTitulo);
            if (subtitulo != null) {
                JLabel lblSub = new JLabel(subtitulo);
                lblSub.setFont(SUBTITULO);
                lblSub.setForeground(DORADO);
                textos.add(lblSub);
            }
            add(textos, java.awt.BorderLayout.CENTER);
        }

        public void agregarDerecha(JComponent c) {
            c.setOpaque(false);
            add(c, java.awt.BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0;
            g.setPaint(new GradientPaint(0, 0, TABACO, getWidth(), getHeight(), CARMELITA));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(DORADO);
            g.fillRect(0, getHeight() - 3, getWidth(), 3);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 64));
        }
    }

    public static Border bordeSeccion(String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARAMELO, 1, true),
                        BorderFactory.createEmptyBorder(4, 6, 6, 6)),
                titulo);
        borde.setTitleFont(SECCION);
        borde.setTitleColor(CARMELITA);
        return borde;
    }

    public static JPanel seccion(String titulo, JComponent contenido) {
        JPanel p = new JPanel(new java.awt.BorderLayout());
        p.setBackground(CREMA);
        p.setBorder(bordeSeccion(titulo));
        p.add(contenido, java.awt.BorderLayout.CENTER);
        return p;
    }

    public static JLabel nota(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(NORMAL.deriveFont(Font.ITALIC));
        l.setForeground(CARMELITA);
        return l;
    }
}
