package modelo;

public class Cambio {
    public enum Tipo {
        REGISTRO, ANULACION, CORRECCION
    }

    private final Tipo tipo;
    private final Corte corte;

    private final String codRecAnterior;
    private final int hojasAnterior;
    private final String codCasaAnterior;

    private Cambio(Tipo tipo, Corte corte, String codRecAnterior, int hojasAnterior, String codCasaAnterior) {
        this.tipo = tipo;
        this.corte = corte;
        this.codRecAnterior = codRecAnterior;
        this.hojasAnterior = hojasAnterior;
        this.codCasaAnterior = codCasaAnterior;
    }

    public static Cambio registro(Corte corte) {
        return new Cambio(Tipo.REGISTRO, corte, null, 0, null);
    }

    public static Cambio anulacion(Corte corte) {
        return new Cambio(Tipo.ANULACION, corte, null, 0, null);
    }

    public static Cambio correccion(Corte corte) {
        return new Cambio(Tipo.CORRECCION, corte, corte.getCodRec(), corte.getCantidadHojas(), corte.getCodCasa());
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Corte getCorte() {
        return corte;
    }

    public String getCodRecAnterior() {
        return codRecAnterior;
    }

    public int getHojasAnterior() {
        return hojasAnterior;
    }

    public String getCodCasaAnterior() {
        return codCasaAnterior;
    }

    public String getDescripcion() {
        String accion = switch (tipo) {
            case REGISTRO -> "registro";
            case ANULACION -> "anulación";
            case CORRECCION -> "corrección";
        };
        return accion + " del corte Nº " + corte.getNumCorte();
    }
}
