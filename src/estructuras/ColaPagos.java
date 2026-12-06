package estructuras;

import modelo.Pago;

public class ColaPagos {
    private NodoPago frente;
    private NodoPago fin;
    private int tamano;

    public ColaPagos() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamano() {
        return tamano;
    }

    public NodoPago getFrente() {
        return frente;
    }

    public NodoPago getFin() {
        return fin;
    }

    public void encolar(Pago pago) {
        if (pago == null) {
            throw new IllegalArgumentException("No se puede encolar un pago nulo.");
        }
        NodoPago nuevo = new NodoPago(pago);
        if (estaVacia()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamano++;
    }

    public Pago desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola de pagos está vacía.");
        }
        Pago pago = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return pago;
    }

    public Pago verFrente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola de pagos está vacía.");
        }
        return frente.getDato();
    }

    public void vaciar() {
        frente = null;
        fin = null;
        tamano = 0;
    }
}
