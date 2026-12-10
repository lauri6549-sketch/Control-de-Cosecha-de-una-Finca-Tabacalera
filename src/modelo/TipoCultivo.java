package modelo;

public enum TipoCultivo {
    SOL("sol"),
    TAPADO("tapado");

    private final String texto;

    TipoCultivo(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    public static TipoCultivo desdeTexto(String texto) {
        for (TipoCultivo t : values()) {
            if (t.texto.equalsIgnoreCase(texto)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de cultivo desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
