package estructuras;

import modelo.Cambio;

public class PilaCambios {
    private NodoCambio tope;
    private int tamano;

    public PilaCambios() {
        tope = null;
        tamano = 0;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int getTamano() {
        return tamano;
    }

    public void apilar(Cambio cambio) {
        if (cambio == null) {
            throw new IllegalArgumentException("No se puede apilar un cambio nulo.");
        }
        NodoCambio nuevo = new NodoCambio(cambio);
        nuevo.setAbajo(tope);
        tope = nuevo;
        tamano++;
    }

    public Cambio desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila de cambios está vacía.");
        }
        Cambio cambio = tope.getDato();
        tope = tope.getAbajo();
        tamano--;
        return cambio;
    }

    public Cambio verTope() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila de cambios está vacía.");
        }
        return tope.getDato();
    }

    public void vaciar() {
        tope = null;
        tamano = 0;
    }
}
