package estructuras;

import modelo.Corte;
import modelo.PisoFoliar;

public class ListaCortes {
    private NodoCorte cabeza;
    private NodoCorte cola;
    private int tamano;

    public ListaCortes() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public int getTamano() {
        return tamano;
    }

    public NodoCorte getCabeza() {
        return cabeza;
    }

    public NodoCorte getCola() {
        return cola;
    }

    public void agregar(Corte corte) {
        if (corte == null) {
            throw new IllegalArgumentException("No se puede agregar un corte nulo.");
        }
        NodoCorte nuevo = new NodoCorte(corte);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamano++;
    }

    public Corte buscar(int numCorte) {
        NodoCorte actual = cabeza;
        while (actual != null) {
            if (actual.getDato().getNumCorte() == numCorte) {
                return actual.getDato();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public boolean eliminar(int numCorte) {
        if (estaVacia()) {
            return false;
        }

        if (cabeza.getDato().getNumCorte() == numCorte) {
            cabeza = cabeza.getSiguiente();
            if (cabeza == null) {
                cola = null;
            }
            tamano--;
            return true;
        }

        NodoCorte anterior = cabeza;
        NodoCorte actual = cabeza.getSiguiente();
        while (actual != null && actual.getDato().getNumCorte() != numCorte) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        if (actual == null) {
            return false;
        }
        anterior.setSiguiente(actual.getSiguiente());
        if (actual == cola) {
            cola = anterior;
        }
        tamano--;
        return true;
    }

    public void vaciar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    public int totalHojasLote(String codLote) {
        return totalHojasLote(cabeza, codLote);
    }

    private int totalHojasLote(NodoCorte nodo, String codLote) {
        if (nodo == null) {
            return 0;
        }
        Corte c = nodo.getDato();
        int hojasDeEsteNodo = c.getCodLote().equals(codLote) ? c.getCantidadHojas() : 0;
        return hojasDeEsteNodo + totalHojasLote(nodo.getSiguiente(), codLote);
    }

    public int totalCujesLote(String codLote) {
        int total = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            if (c.getCodLote().equals(codLote)) {
                total += c.getCantidadCujes();
            }
            actual = actual.getSiguiente();
        }
        return total;
    }

    public int totalHojasPiso(PisoFoliar piso) {
        int total = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            if (c.getPiso() == piso) {
                total += c.getCantidadHojas();
            }
            actual = actual.getSiguiente();
        }
        return total;
    }

    public int totalCujesPiso(PisoFoliar piso) {
        int total = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            if (c.getPiso() == piso) {
                total += c.getCantidadCujes();
            }
            actual = actual.getSiguiente();
        }
        return total;
    }

    public int[] hojasPorPiso() {
        int[] acumulado = new int[PisoFoliar.CANTIDAD];
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            acumulado[c.getPiso().getIndice()] += c.getCantidadHojas();
            actual = actual.getSiguiente();
        }
        return acumulado;
    }

    public int[] cujesPorPiso() {
        int[] acumulado = new int[PisoFoliar.CANTIDAD];
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            acumulado[c.getPiso().getIndice()] += c.getCantidadCujes();
            actual = actual.getSiguiente();
        }
        return acumulado;
    }

    public int cujesRecolector(String codRec) {
        return cujesRecolector(cabeza, codRec);
    }

    private int cujesRecolector(NodoCorte nodo, String codRec) {
        if (nodo == null) {
            return 0;
        }
        Corte c = nodo.getDato();
        int cujesDeEsteNodo = c.getCodRec().equals(codRec) ? c.getCantidadCujes() : 0;
        return cujesDeEsteNodo + cujesRecolector(nodo.getSiguiente(), codRec);
    }

    public double pagoRecolector(String codRec, double precioCuje) {
        return cujesRecolector(codRec) * precioCuje;
    }

    public int cujesCasa(String codCasa) {
        int total = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            if (c.getCodCasa().equals(codCasa)) {
                total += c.getCantidadCujes();
            }
            actual = actual.getSiguiente();
        }
        return total;
    }

    public boolean existePiso(String codLote, PisoFoliar piso) {
        return contarPiso(codLote, piso) > 0;
    }

    public int contarPiso(String codLote, PisoFoliar piso) {
        int cantidad = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            if (c.getCodLote().equals(codLote) && c.getPiso() == piso) {
                cantidad++;
            }
            actual = actual.getSiguiente();
        }
        return cantidad;
    }

    public int mayorNumero() {
        int mayor = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            if (actual.getDato().getNumCorte() > mayor) {
                mayor = actual.getDato().getNumCorte();
            }
            actual = actual.getSiguiente();
        }
        return mayor;
    }

    public String[] lotesDistintos() {
        return distintos(true);
    }

    public String[] recolectoresDistintos() {
        return distintos(false);
    }

    private String[] distintos(boolean porLote) {
        String[] temporal = new String[tamano];
        int cantidad = 0;
        NodoCorte actual = cabeza;
        while (actual != null) {
            Corte c = actual.getDato();
            String codigo = porLote ? c.getCodLote() : c.getCodRec();
            boolean yaEsta = false;
            for (int i = 0; i < cantidad; i++) {
                if (temporal[i].equals(codigo)) {
                    yaEsta = true;
                    break;
                }
            }
            if (!yaEsta) {
                temporal[cantidad] = codigo;
                cantidad++;
            }
            actual = actual.getSiguiente();
        }
        String[] resultado = new String[cantidad];
        for (int i = 0; i < cantidad; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }
}
