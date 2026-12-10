package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import modelo.CasaCura;
import modelo.PisoFoliar;

public class PanelBarras extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color COLOR_PISO = Tema.VERDE;
    private static final Color COLOR_GUARDADO = Tema.CARMELITA;
    private static final Color COLOR_HOY = Tema.VERDE_CLARO;
    private static final Color COLOR_LIBRE = Tema.CREMA;

    private static final String[] ABREVIATURAS = {"Libra", "1 y ½", "C. lig.", "C. fino", "C. gordo", "Corona"};

    private int[] cujesPorPiso = new int[PisoFoliar.CANTIDAD];
    private transient CasaCura[] casas = new CasaCura[0];
    private int[] cujesHoyPorCasa = new int[0];

    public PanelBarras() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 230));
    }

    public void setDatos(int[] cujesPorPiso, CasaCura[] casas, int[] cujesHoyPorCasa) {
        this.cujesPorPiso = cujesPorPiso;
        this.casas = casas;
        this.cujesHoyPorCasa = cujesHoyPorCasa;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int mitad = getWidth() / 2;
        dibujarPisos(g, 10, mitad - 20);
        dibujarCasas(g, mitad + 10, getWidth() - mitad - 20);
    }

    private void dibujarPisos(Graphics2D g, int x0, int ancho) {
        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Cujes por piso foliar (cortes del día)", x0, 20);

        int maximo = 1;
        for (int v : cujesPorPiso) {
            maximo = Math.max(maximo, v);
        }
        int base = getHeight() - 30;
        int altoMax = base - 50;
        int anchoBarra = Math.max(ancho / PisoFoliar.CANTIDAD - 14, 20);

        g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        for (int i = 0; i < PisoFoliar.CANTIDAD; i++) {
            int x = x0 + i * (anchoBarra + 14);

            int alto = (int) Math.round((double) cujesPorPiso[i] / maximo * altoMax);
            g.setColor(COLOR_PISO);
            g.fillRect(x, base - alto, anchoBarra, alto);
            g.setColor(Tema.TABACO);
            g.drawString(String.valueOf(cujesPorPiso[i]), x + anchoBarra / 2 - 6, base - alto - 4);
            g.drawString(ABREVIATURAS[i], x, base + 15);
        }
        g.drawLine(x0, base, x0 + PisoFoliar.CANTIDAD * (anchoBarra + 14), base);
    }

    private void dibujarCasas(Graphics2D g, int x0, int ancho) {
        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Ocupación de las casas de cura", x0, 20);

        int anchoEtiqueta = 110;
        int anchoBarra = Math.max(ancho - anchoEtiqueta - 110, 60);
        int y = 40;
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        for (int i = 0; i < casas.length; i++) {
            CasaCura casa = casas[i];
            int guardados = casa.getCujesOcupados();
            int hoy = cujesHoyPorCasa[i];
            double cap = Math.max(casa.getCapacidad(), 1);
            int largoGuardado = (int) Math.round(guardados / cap * anchoBarra);
            int largoHoy = (int) Math.round(hoy / cap * anchoBarra);

            int xb = x0 + anchoEtiqueta;

            g.setColor(COLOR_LIBRE);
            g.fillRect(xb, y, anchoBarra, 22);
            g.setColor(COLOR_GUARDADO);
            g.fillRect(xb, y, largoGuardado, 22);
            g.setColor(COLOR_HOY);

            g.fillRect(xb + largoGuardado, y, Math.min(largoHoy, anchoBarra - largoGuardado), 22);
            g.setColor(Tema.CARAMELO);
            g.drawRect(xb, y, anchoBarra, 22);

            g.setColor(Tema.TABACO);
            g.drawString(casa.getNombre(), x0, y + 16);
            int ocupadosTotal = guardados + hoy;
            int libres = casa.getCapacidad() - ocupadosTotal;
            g.drawString(ocupadosTotal + " / " + casa.getCapacidad() + "  (" + libres + " libres)",
                    xb + anchoBarra + 8, y + 16);
            y += 38;
        }

        int yl = getHeight() - 18;
        g.setColor(COLOR_GUARDADO);
        g.fillRect(x0, yl - 10, 12, 12);
        g.setColor(Tema.TABACO);
        g.drawString("Guardados en la base de datos", x0 + 16, yl);
        g.setColor(COLOR_HOY);
        g.fillRect(x0 + 220, yl - 10, 12, 12);
        g.setColor(Tema.TABACO);
        g.drawString("Cortes del día", x0 + 236, yl);
    }
}
