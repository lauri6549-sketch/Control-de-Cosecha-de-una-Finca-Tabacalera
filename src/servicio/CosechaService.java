package servicio;

import java.sql.SQLException;
import java.time.LocalDate;

import datos.CampanaDAO;
import datos.CasaCuraDAO;
import datos.CorteDAO;
import datos.PagoDAO;
import estructuras.ListaCortes;
import estructuras.PilaCambios;
import modelo.Cambio;
import modelo.Campana;
import modelo.CasaCura;
import modelo.Corte;
import modelo.Lote;
import modelo.PisoFoliar;
import modelo.Recolector;
import modelo.Usuario;

public class CosechaService {
    private final Usuario usuario;
    private final ListaCortes lista = new ListaCortes();
    private final PilaCambios historial = new PilaCambios();
    private final CorteDAO corteDAO = new CorteDAO();
    private final CasaCuraDAO casaDAO = new CasaCuraDAO();
    private final CampanaDAO campanaDAO = new CampanaDAO();
    private final PagoDAO pagoDAO = new PagoDAO();

    public CosechaService(Usuario usuario) {
        this.usuario = usuario;
    }

    public ListaCortes getLista() {
        return lista;
    }

    public PilaCambios getHistorial() {
        return historial;
    }

    public Campana getCampanaActiva() throws ServicioException {
        LocalDate hoy = LocalDate.now();
        Campana campana;
        try {
            campana = campanaDAO.buscarPorFecha(hoy);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "buscar la campaña activa");
        }
        if (campana == null) {
            throw new ServicioException("No hay campaña activa para hoy. El veguero debe registrarla.");
        }
        return campana;
    }

    public Corte registrarCorte(Lote lote, PisoFoliar piso, Recolector recolector,
                                String hojasTexto, CasaCura casaElegida) throws ServicioException {
        exigirCapataz();
        if (lote == null) {
            throw new ServicioException("Seleccione el lote.");
        }
        if (piso == null) {
            throw new ServicioException("Seleccione el piso foliar.");
        }
        if (recolector == null) {
            throw new ServicioException("Seleccione el recolector.");
        }
        if (casaElegida == null) {
            throw new ServicioException("Seleccione la casa de cura de destino.");
        }

        LocalDate hoy = LocalDate.now();
        if (!lista.estaVacia()) {
            LocalDate fechaJornada = lista.getCabeza().getDato().getFecha();
            if (!fechaJornada.equals(hoy)) {
                throw new ServicioException("Hay cortes del " + fechaJornada.format(Validador.FORMATO_FECHA)
                        + " sin guardar. Cierre esa jornada primero.");
            }
        }

        int hojas = Validador.hojas(hojasTexto);
        int cujes = Corte.calcularCujes(hojas);
        Campana camp = getCampanaActiva();

        try {
            PisoFoliar anterior = piso.anterior();
            boolean anteriorRegistrado = anterior == null
                    || lista.existePiso(lote.getCodLote(), anterior)
                    || corteDAO.existePiso(lote.getCodLote(), anterior, camp.getAnio());
            Validador.ordenPiso(piso, anteriorRegistrado, lote.getNombre());

            CasaCura casa = casaDAO.buscar(casaElegida.getCodCasa());
            if (casa == null) {
                throw new ServicioException("La casa de cura elegida ya no existe.");
            }
            Validador.capacidad(casa, lista.cujesCasa(casa.getCodCasa()), cujes);

            Corte corte = new Corte(siguienteNumero(), hoy, lote.getCodLote(), lote.getNombre(),
                    piso, recolector.getCodRec(), hojas, casa.getCodCasa(), camp.getAnio(),
                    usuario.getIdUsuario());
            lista.agregar(corte);
            historial.apilar(Cambio.registro(corte));
            return corte;
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "registrar el corte");
        }
    }

    public void anularCorte(int numCorte) throws ServicioException {
        exigirCapataz();
        Corte corte = lista.buscar(numCorte);
        if (corte == null) {
            throw new ServicioException("El corte Nº " + numCorte + " no está en la lista del día.");
        }

        if (!corte.getFecha().equals(LocalDate.now())) {
            throw new ServicioException("Solo se anulan cortes de hoy. Este es del "
                    + corte.getFecha().format(Validador.FORMATO_FECHA)
                    + ".");
        }

        PisoFoliar siguiente = corte.getPiso().siguiente();
        if (siguiente != null && lista.existePiso(corte.getCodLote(), siguiente)
                && lista.contarPiso(corte.getCodLote(), corte.getPiso()) == 1) {
            boolean enBD;
            try {
                enBD = corteDAO.existePiso(corte.getCodLote(), corte.getPiso(), corte.getAnio());
            } catch (SQLException e) {
                throw ServicioException.desdeSQL(e, "anular el corte");
            }
            if (!enBD) {
                throw new ServicioException("No se puede anular: el corte de " + siguiente.getTexto()
                        + " del mismo lote depende de este. Anule ese primero.");
            }
        }
        lista.eliminar(numCorte);
        historial.apilar(Cambio.anulacion(corte));
    }

    public void corregirCorte(int numCorte, Recolector recolector, String hojasTexto, CasaCura casaElegida)
            throws ServicioException {
        exigirCapataz();
        Corte corte = lista.buscar(numCorte);
        if (corte == null) {
            throw new ServicioException("El corte Nº " + numCorte + " no está en la lista del día.");
        }
        if (recolector == null) {
            throw new ServicioException("Seleccione el recolector.");
        }
        if (casaElegida == null) {
            throw new ServicioException("Seleccione la casa de cura de destino.");
        }
        int hojas = Validador.hojas(hojasTexto);
        int cujes = Corte.calcularCujes(hojas);

        if (corte.getCodRec().equals(recolector.getCodRec()) && corte.getCantidadHojas() == hojas
                && corte.getCodCasa().equals(casaElegida.getCodCasa())) {
            throw new SinCambiosException();
        }

        try {
            CasaCura casa = casaDAO.buscar(casaElegida.getCodCasa());
            if (casa == null) {
                throw new ServicioException("La casa de cura elegida ya no existe.");
            }

            int enLista = lista.cujesCasa(casa.getCodCasa());
            if (corte.getCodCasa().equals(casa.getCodCasa())) {
                enLista -= corte.getCantidadCujes();
            }
            Validador.capacidad(casa, enLista, cujes);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "corregir el corte");
        }

        historial.apilar(Cambio.correccion(corte));

        corte.setCodRec(recolector.getCodRec());
        corte.setCantidadHojas(hojas);
        corte.setCodCasa(casaElegida.getCodCasa());
    }

    public String deshacer() throws ServicioException {
        exigirCapataz();
        if (historial.estaVacia()) {
            throw new ServicioException("No hay ningún cambio que deshacer.");
        }
        Cambio cambio = historial.desapilar();
        Corte corte = cambio.getCorte();

        switch (cambio.getTipo()) {
            case REGISTRO -> lista.eliminar(corte.getNumCorte());
            case ANULACION -> lista.agregar(corte);
            case CORRECCION -> {
                corte.setCodRec(cambio.getCodRecAnterior());
                corte.setCantidadHojas(cambio.getHojasAnterior());
                corte.setCodCasa(cambio.getCodCasaAnterior());
            }
        }
        return cambio.getDescripcion();
    }

    public String resumenJornada() throws ServicioException {
        return totalHojasPorLote() + "\n" + totalHojasPorPiso() + "\n" + pagoRecolectoresDelDia();
    }

    public String totalHojasPorLote() throws ServicioException {
        exigirListaConCortes();
        StringBuilder sb = new StringBuilder("TOTAL POR LOTE\n");
        for (String codLote : lista.lotesDistintos()) {
            sb.append(String.format("  %-6s %6d hojas  %4d cujes%n",
                    codLote, lista.totalHojasLote(codLote), lista.totalCujesLote(codLote)));
        }
        return sb.toString();
    }

    public String totalHojasPorPiso() throws ServicioException {
        exigirListaConCortes();
        StringBuilder sb = new StringBuilder("TOTAL POR PISO FOLIAR\n");
        int[] hojas = lista.hojasPorPiso();
        int[] cujes = lista.cujesPorPiso();
        for (PisoFoliar p : PisoFoliar.values()) {
            sb.append(String.format("  %-14s %6d hojas  %4d cujes%n",
                    p.getTexto(), hojas[p.getIndice()], cujes[p.getIndice()]));
        }
        return sb.toString();
    }

    public String pagoRecolectoresDelDia() throws ServicioException {
        exigirListaConCortes();
        double precio = getCampanaActiva().getPrecioCuje();
        StringBuilder sb = new StringBuilder(String.format("PAGO DE CADA RECOLECTOR (%.2f por cuje)%n", precio));
        for (String codRec : lista.recolectoresDistintos()) {
            sb.append(String.format("  %-6s %4d cujes  %10.2f%n",
                    codRec, lista.cujesRecolector(codRec), lista.pagoRecolector(codRec, precio)));
        }
        return sb.toString();
    }

    private void exigirListaConCortes() throws ServicioException {
        if (lista.estaVacia()) {
            throw new ServicioException("Todavía no hay cortes registrados hoy.");
        }
    }

    public void cerrarJornada() throws ServicioException {
        exigirCapataz();
        if (lista.estaVacia()) {
            throw new ServicioException("No hay cortes que guardar.");
        }
        try {
            LocalDate fecha = lista.getCabeza().getDato().getFecha();
            for (String codRec : lista.recolectoresDistintos()) {
                if (pagoDAO.estaAprobado(codRec, fecha)) {
                    throw new ServicioException("El pago de " + codRec + " de ese día ya está aprobado. "
                            + "Anule sus cortes antes de cerrar.");
                }
            }
            corteDAO.guardarJornada(lista);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "guardar los cortes del día");
        }
        lista.vaciar();
        historial.vaciar();
    }

    private int siguienteNumero() throws SQLException {
        return Math.max(corteDAO.mayorNumCorte(), lista.mayorNumero()) + 1;
    }

    private void exigirCapataz() throws ServicioException {
        if (usuario == null || !usuario.esCapataz()) {
            throw new ServicioException("Solo el capataz puede registrar, corregir o anular cortes.");
        }
    }
}
