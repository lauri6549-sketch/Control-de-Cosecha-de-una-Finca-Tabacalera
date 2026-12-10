package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import estructuras.ColaPagos;
import estructuras.NodoPago;
import modelo.Pago;

public class PanelCola extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int ANCHO = 150;
    private static final int ALTO = 88;
    private static final int SEPARACION = 50;
    private static final int X0 = 30;
    private static final int Y0 = 45;

    private static final Color COLOR_NODO = Tema.PERGAMINO;
    private static final Color COLOR_FRENTE = Tema.mezclar(Tema.DORADO, Color.WHITE, 0.45);
    private static final Color COLOR_BORDE = Tema.VERDE;

    private transient ColaPagos cola = new ColaPagos();

    public PanelCola() {
        setBackground(Color.WHITE);
    }

    public void setCola(ColaPagos cola) {
        this.cola = cola == null ? new ColaPagos() : cola;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int nodos = Math.max(cola.getTamano(), 1);
        return new Dimension(X0 + nodos * (ANCHO + SEPARACION) + 60, Y0 + ALTO + 45);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (cola.estaVacia()) {
            g.setColor(Tema.CARMELITA);
            g.setFont(getFont().deriveFont(Font.ITALIC, 14f));
            g.drawString("La cola está vacía (frente = fin = null): no hay pagos pendientes.", X0, Y0 + ALTO / 2);
            return;
        }

        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString("frente", X0 + ANCHO / 2 - 18, 15);
        flecha(g, X0 + ANCHO / 2, 20, X0 + ANCHO / 2, Y0 - 2);

        NodoPago actual = cola.getFrente();
        int x = X0;
        boolean primero = true;
        while (actual != null) {
            dibujarNodo(g, actual.getDato(), x, primero);
            int yMedio = Y0 + ALTO / 2;
            g.setColor(Tema.TABACO);
            if (actual.getSiguiente() != null) {
                flecha(g, x + ANCHO, yMedio, x + ANCHO + SEPARACION - 4, yMedio);
            } else {
                flecha(g, x + ANCHO, yMedio, x + ANCHO + 25, yMedio);
                g.setFont(getFont().deriveFont(Font.BOLD, 12f));
                g.drawString("null", x + ANCHO + 29, yMedio + 4);
                g.drawString("fin", x + ANCHO / 2 - 8, Y0 + ALTO + 20);
            }
            primero = false;
            x += ANCHO + SEPARACION;
            actual = actual.getSiguiente();
        }
    }

    private void dibujarNodo(Graphics2D g, Pago p, int x, boolean esFrente) {
        g.setColor(esFrente ? COLOR_FRENTE : COLOR_NODO);
        g.fillRoundRect(x, Y0, ANCHO, ALTO, 14, 14);
        g.setColor(COLOR_BORDE);
        g.setStroke(new BasicStroke(esFrente ? 3f : 1.5f));
        g.drawRoundRect(x, Y0, ANCHO, ALTO, 14, 14);
        g.setStroke(new BasicStroke(1f));

        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString(Componentes.fecha(p.getFecha()), x + 10, Y0 + 19);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g.drawString(p.getCodRec() + " " + recortar(p.getNombreRecolector(), 12), x + 10, Y0 + 38);
        g.drawString(p.getTotalCujes() + " cujes", x + 10, Y0 + 55);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(Componentes.dinero(p.getMonto()), x + 10, Y0 + 74);
    }

    private static String recortar(String texto, int largo) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= largo ? texto : texto.substring(0, largo - 1) + "…";
    }

    private static void flecha(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.drawLine(x1, y1, x2, y2);
        double angulo = Math.atan2(y2 - y1, x2 - x1);
        int largo = 8;
        int xa = (int) (x2 - largo * Math.cos(angulo - Math.PI / 6));
        int ya = (int) (y2 - largo * Math.sin(angulo - Math.PI / 6));
        int xb = (int) (x2 - largo * Math.cos(angulo + Math.PI / 6));
        int yb = (int) (y2 - largo * Math.sin(angulo + Math.PI / 6));
        g.fillPolygon(new int[] {x2, xa, xb}, new int[] {y2, ya, yb}, 3);
    }
}
