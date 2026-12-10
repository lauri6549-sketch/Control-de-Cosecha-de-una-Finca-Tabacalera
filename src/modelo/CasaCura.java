package modelo;

public class CasaCura {
    private final String codCasa;
    private final String nombre;
    private final int capacidad;
    private final int cujesOcupados;

    public CasaCura(String codCasa, String nombre, int capacidad, int cujesOcupados) {
        this.codCasa = codCasa;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.cujesOcupados = cujesOcupados;
    }

    public String getCodCasa() {
        return codCasa;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getCujesOcupados() {
        return cujesOcupados;
    }

    public int getDisponibles() {
        return capacidad - cujesOcupados;
    }

    @Override
    public String toString() {
        return codCasa + " - " + nombre;
    }
}
