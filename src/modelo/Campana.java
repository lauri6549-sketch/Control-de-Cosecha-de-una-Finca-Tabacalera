package modelo;

import java.time.LocalDate;

public class Campana {
    private final int anio;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final double precioCuje;

    public Campana(int anio, LocalDate fechaInicio, LocalDate fechaFin, double precioCuje) {
        this.anio = anio;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.precioCuje = precioCuje;
    }

    public int getAnio() {
        return anio;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public double getPrecioCuje() {
        return precioCuje;
    }

    public boolean contiene(LocalDate fecha) {
        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
    }

    @Override
    public String toString() {
        return "Campaña " + anio;
    }
}
