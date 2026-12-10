package modelo;

public enum Rol {
    VEGUERO("veguero"),
    CAPATAZ("capataz");

    private final String texto;

    Rol(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    public static Rol desdeTexto(String texto) {
        for (Rol r : values()) {
            if (r.texto.equalsIgnoreCase(texto)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
