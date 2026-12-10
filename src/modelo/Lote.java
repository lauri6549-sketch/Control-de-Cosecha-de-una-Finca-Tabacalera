package modelo;

import java.time.LocalDate;

public class Lote {
    private final String codLote;
    private final String nombre;
    private final double area;
    private final String variedad;
    private final LocalDate fechaTrasplante;
    private final TipoCultivo tipoCultivo;

    public Lote(String codLote, String nombre, double area, String variedad,
                LocalDate fechaTrasplante, TipoCultivo tipoCultivo) {
        this.codLote = codLote;
        this.nombre = nombre;
        this.area = area;
        this.variedad = variedad;
        this.fechaTrasplante = fechaTrasplante;
        this.tipoCultivo = tipoCultivo;
    }

    public String getCodLote() {
        return codLote;
    }

    public String getNombre() {
        return nombre;
    }

    public double getArea() {
        return area;
    }

    public String getVariedad() {
        return variedad;
    }

    public LocalDate getFechaTrasplante() {
        return fechaTrasplante;
    }

    public TipoCultivo getTipoCultivo() {
        return tipoCultivo;
    }

    @Override
    public String toString() {
        return codLote + " - " + nombre;
    }
}
