package estructuras;

import modelo.Corte;

public class NodoCorte {
    private Corte dato;
    private NodoCorte siguiente;

    public NodoCorte(Corte dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public Corte getDato() {
        return dato;
    }

    public void setDato(Corte dato) {
        this.dato = dato;
    }

    public NodoCorte getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoCorte siguiente) {
        this.siguiente = siguiente;
    }
}
