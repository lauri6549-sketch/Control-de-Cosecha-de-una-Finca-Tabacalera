package modelo;

import java.time.LocalDate;

public class Pago {
    private final String codRec;
    private final String nombreRecolector;
    private final LocalDate fecha;
    private final int anio;
    private final int totalCujes;
    private final double precioCuje;
    private final boolean aprobado;

    public Pago(String codRec, String nombreRecolector, LocalDate fecha, int anio,
                int totalCujes, double precioCuje, boolean aprobado) {
        this.codRec = codRec;
        this.nombreRecolector = nombreRecolector;
        this.fecha = fecha;
        this.anio = anio;
        this.totalCujes = totalCujes;
        this.precioCuje = precioCuje;
        this.aprobado = aprobado;
    }

    public double getMonto() {
        return totalCujes * precioCuje;
    }

    public String getCodRec() {
        return codRec;
    }

    public String getNombreRecolector() {
        return nombreRecolector;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getAnio() {
        return anio;
    }

    public int getTotalCujes() {
        return totalCujes;
    }

    public double getPrecioCuje() {
        return precioCuje;
    }

    public boolean isAprobado() {
        return aprobado;
    }
}
