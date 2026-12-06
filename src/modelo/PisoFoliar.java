package modelo;

public enum PisoFoliar {
    LIBRA_DE_PIE("libra de pie"),
    UNO_Y_MEDIO("uno y medio"),
    CENTRO_LIGERO("centro ligero"),
    CENTRO_FINO("centro fino"),
    CENTRO_GORDO("centro gordo"),
    CORONA("corona");

    public static final int CANTIDAD = 6;

    private final String texto;

    PisoFoliar(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    public int getIndice() {
        return ordinal();
    }

    public PisoFoliar anterior() {
        if (ordinal() == 0) {
            return null;
        }
        return values()[ordinal() - 1];
    }

    public PisoFoliar siguiente() {
        if (ordinal() == CANTIDAD - 1) {
            return null;
        }
        return values()[ordinal() + 1];
    }

    public static PisoFoliar desdeTexto(String texto) {
        for (PisoFoliar p : values()) {
            if (p.texto.equalsIgnoreCase(texto)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Piso foliar desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
