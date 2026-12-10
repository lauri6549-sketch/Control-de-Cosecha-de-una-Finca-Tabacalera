package estructuras;

import modelo.Pago;

public class NodoPago {
    private final Pago dato;
    private NodoPago siguiente;

    public NodoPago(Pago dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public Pago getDato() {
        return dato;
    }

    public NodoPago getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoPago siguiente) {
        this.siguiente = siguiente;
    }
}
