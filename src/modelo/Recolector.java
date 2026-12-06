package modelo;

public class Recolector {
    private final String codRec;
    private final String nombre;
    private final String ci;
    private final String telefono;

    public Recolector(String codRec, String nombre, String ci, String telefono) {
        this.codRec = codRec;
        this.nombre = nombre;
        this.ci = ci;
        this.telefono = telefono;
    }

    public String getCodRec() {
        return codRec;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCi() {
        return ci;
    }

    public String getTelefono() {
        return telefono;
    }

    @Override
    public String toString() {
        return codRec + " - " + nombre;
    }
}
