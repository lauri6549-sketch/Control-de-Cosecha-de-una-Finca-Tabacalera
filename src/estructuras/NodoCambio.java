package estructuras;

import modelo.Cambio;

public class NodoCambio {
    private final Cambio dato;
    private NodoCambio abajo;

    public NodoCambio(Cambio dato) {
        this.dato = dato;
        this.abajo = null;
    }

    public Cambio getDato() {
        return dato;
    }

    public NodoCambio getAbajo() {
        return abajo;
    }

    public void setAbajo(NodoCambio abajo) {
        this.abajo = abajo;
    }
}
