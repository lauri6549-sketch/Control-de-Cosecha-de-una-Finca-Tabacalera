package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import estructuras.ListaCortes;
import estructuras.NodoCorte;
import modelo.Corte;

public class PanelLista extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int ANCHO = 140;
    private static final int ALTO = 88;
    private static final int SEPARACION = 50;
    private static final int X0 = 30;
    private static final int Y0 = 55;

    private static final Color COLOR_NODO = Tema.PERGAMINO;
    private static final Color COLOR_SELECCION = Tema.mezclar(Tema.DORADO, Color.WHITE, 0.45);
    private static final Color COLOR_BORDE = Tema.CARMELITA;

    public interface SeleccionListener {
        void corteSeleccionado(Corte corte);
    }

    private final transient ListaCortes lista;
    private int numSeleccionado = -1;
    private transient SeleccionListener listener;

    public PanelLista(ListaCortes lista) {
        this.lista = lista;
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int posicion = (e.getX() - X0) / (ANCHO + SEPARACION);

                int dentroDelNodo = (e.getX() - X0) % (ANCHO + SEPARACION);
                boolean enFila = e.getY() >= Y0 && e.getY() <= Y0 + ALTO;
                Corte corte = null;
                if (e.getX() >= X0 && dentroDelNodo <= ANCHO && enFila) {
                    corte = corteEnPosicion(posicion);
                }

                numSeleccionado = corte == null ? -1 : corte.getNumCorte();
                repaint();
                if (listener != null) {
                    listener.corteSeleccionado(corte);
                }
            }
        });
    }

    public void setSeleccionListener(SeleccionListener listener) {
        this.listener = listener;
    }

    public void limpiarSeleccion() {
        numSeleccionado = -1;
        repaint();
    }

    public void actualizar() {
        if (lista.buscar(numSeleccionado) == null) {
            numSeleccionado = -1;
        }
        revalidate();
        repaint();
    }

    private Corte corteEnPosicion(int posicion) {
        NodoCorte actual = lista.getCabeza();
        int i = 0;
        while (actual != null) {
            if (i == posicion) {
                return actual.getDato();
            }
            actual = actual.getSiguiente();
            i++;
        }
        return null;
    }

    @Override
    public Dimension getPreferredSize() {
        int nodos = Math.max(lista.getTamano(), 1);
        return new Dimension(X0 + nodos * (ANCHO + SEPARACION) + 60, Y0 + ALTO + 50);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (lista.estaVacia()) {
            g.setColor(Tema.CARMELITA);
            g.setFont(getFont().deriveFont(Font.ITALIC, 14f));
            g.drawString("La lista del día está vacía (cabeza = null). Registre un corte para agregar el primer nodo.",
                    X0, Y0 + ALTO / 2);
            return;
        }

        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString("cabeza", X0 + ANCHO / 2 - 20, 18);
        flecha(g, X0 + ANCHO / 2, 24, X0 + ANCHO / 2, Y0 - 2);

        NodoCorte actual = lista.getCabeza();
        int x = X0;
        while (actual != null) {
            Corte c = actual.getDato();
            dibujarNodo(g, c, x);

            int xFlechaInicio = x + ANCHO;
            int xFlechaFin = x + ANCHO + SEPARACION - 4;
            int yMedio = Y0 + ALTO / 2;
            g.setColor(Tema.TABACO);
            if (actual.getSiguiente() != null) {
                flecha(g, xFlechaInicio, yMedio, xFlechaFin, yMedio);
            } else {
                flecha(g, xFlechaInicio, yMedio, xFlechaInicio + 25, yMedio);
                g.setFont(getFont().deriveFont(Font.BOLD, 12f));
                g.drawString("null", xFlechaInicio + 29, yMedio + 4);
                g.drawString("cola", x + ANCHO / 2 - 12, Y0 + ALTO + 20);
            }
            x += ANCHO + SEPARACION;
            actual = actual.getSiguiente();
        }
    }

    private void dibujarNodo(Graphics2D g, Corte c, int x) {
        boolean seleccionado = c.getNumCorte() == numSeleccionado;
        g.setColor(seleccionado ? COLOR_SELECCION : COLOR_NODO);
        g.fillRoundRect(x, Y0, ANCHO, ALTO, 14, 14);
        g.setColor(seleccionado ? Tema.DORADO.darker() : COLOR_BORDE);
        g.setStroke(new BasicStroke(seleccionado ? 3f : 1.5f));
        g.drawRoundRect(x, Y0, ANCHO, ALTO, 14, 14);
        g.setStroke(new BasicStroke(1f));

        g.setColor(Tema.TABACO);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Corte Nº " + c.getNumCorte(), x + 10, Y0 + 19);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g.drawString("Lote: " + recortar(c.getNombreLote(), 14), x + 10, Y0 + 38);
        g.drawString("Piso: " + c.getPiso().getTexto(), x + 10, Y0 + 55);
        g.setColor(Tema.VERDE);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(c.getCantidadCujes() + " cujes", x + 10, Y0 + 74);
    }

    private static String recortar(String texto, int largo) {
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
