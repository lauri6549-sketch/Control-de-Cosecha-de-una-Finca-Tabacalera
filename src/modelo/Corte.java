package modelo;

import java.time.LocalDate;

public class Corte {
    public static final int HOJAS_POR_CUJE = 100;

    private final int numCorte;
    private final LocalDate fecha;
    private final String codLote;
    private final String nombreLote;
    private final PisoFoliar piso;
    private String codRec;
    private int cantidadHojas;
    private String codCasa;
    private final int anio;
    private final int idUsuario;

    public Corte(int numCorte, LocalDate fecha, String codLote, String nombreLote, PisoFoliar piso,
                 String codRec, int cantidadHojas, String codCasa, int anio, int idUsuario) {
        this.numCorte = numCorte;
        this.fecha = fecha;
        this.codLote = codLote;
        this.nombreLote = nombreLote;
        this.piso = piso;
        this.codRec = codRec;
        this.cantidadHojas = cantidadHojas;
        this.codCasa = codCasa;
        this.anio = anio;
        this.idUsuario = idUsuario;
    }

    public static int calcularCujes(int cantidadHojas) {
        if (cantidadHojas <= 0) {
            return 0;
        }
        return (cantidadHojas + HOJAS_POR_CUJE - 1) / HOJAS_POR_CUJE;
    }

    public int getCantidadCujes() {
        return calcularCujes(cantidadHojas);
    }

    public int getNumCorte() {
        return numCorte;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getCodLote() {
        return codLote;
    }

    public String getNombreLote() {
        return nombreLote;
    }

    public PisoFoliar getPiso() {
        return piso;
    }

    public String getCodRec() {
        return codRec;
    }

    public int getCantidadHojas() {
        return cantidadHojas;
    }

    public String getCodCasa() {
        return codCasa;
    }

    public int getAnio() {
        return anio;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setCodRec(String codRec) {
        this.codRec = codRec;
    }

    public void setCantidadHojas(int cantidadHojas) {
        this.cantidadHojas = cantidadHojas;
    }

    public void setCodCasa(String codCasa) {
        this.codCasa = codCasa;
    }
}
