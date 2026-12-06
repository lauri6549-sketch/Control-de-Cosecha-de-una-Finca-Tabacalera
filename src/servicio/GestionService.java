package servicio;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import datos.CampanaDAO;
import datos.CasaCuraDAO;
import datos.LoteDAO;
import datos.PagoDAO;
import datos.RecolectorDAO;
import datos.ReporteDAO;
import datos.UsuarioDAO;
import estructuras.ColaPagos;
import estructuras.ListaCortes;
import modelo.Campana;
import modelo.CasaCura;
import modelo.Lote;
import modelo.Pago;
import modelo.Recolector;
import modelo.TipoCultivo;
import modelo.Usuario;

public class GestionService {
    private final Usuario usuario;

    private final LoteDAO loteDAO = new LoteDAO();
    private final CampanaDAO campanaDAO = new CampanaDAO();
    private final RecolectorDAO recolectorDAO = new RecolectorDAO();
    private final CasaCuraDAO casaDAO = new CasaCuraDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final ReporteDAO reporteDAO = new ReporteDAO();

    public GestionService(Usuario usuario) {
        this.usuario = usuario;
    }

    public static Usuario autenticar(String nombreUsuario, String contrasena) throws ServicioException {
        String login = Validador.obligatorio(nombreUsuario, "el usuario", 30);
        if (contrasena == null || contrasena.isEmpty()) {
            throw new ServicioException("Escriba la contraseña.");
        }
        Usuario u;
        try {
            u = new UsuarioDAO().buscarPorNombreUsuario(login);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "iniciar sesión");
        }
        if (u == null || !u.getContrasenaHash().equals(Seguridad.sha256(contrasena))) {
            throw new ServicioException("Usuario o contraseña incorrectos.");
        }
        return u;
    }

    public List<Lote> listarLotes() throws ServicioException {
        try {
            return loteDAO.listar();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "cargar los lotes");
        }
    }

    public List<Recolector> listarRecolectores() throws ServicioException {
        try {
            return recolectorDAO.listar();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "cargar los recolectores");
        }
    }

    public List<CasaCura> listarCasas() throws ServicioException {
        try {
            return casaDAO.listar();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "cargar las casas de cura");
        }
    }

    public List<Campana> listarCampanas() throws ServicioException {
        try {
            return campanaDAO.listar();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "cargar las campañas");
        }
    }

    public void registrarLote(String codigo, String nombre, String area, String variedad,
                              String fechaTrasplante, TipoCultivo tipo) throws ServicioException {
        exigirVeguero();
        Lote lote = validarLote(Validador.codigoLote(codigo), nombre, area, variedad, fechaTrasplante, tipo);
        try {
            loteDAO.insertar(lote);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ServicioException("Ya existe un lote con el código " + lote.getCodLote() + ".");
            }
            throw ServicioException.desdeSQL(e, "registrar el lote");
        }
    }

    public void modificarLote(String codigo, String nombre, String area, String variedad,
                              String fechaTrasplante, TipoCultivo tipo) throws ServicioException {
        exigirVeguero();

        String cod = Validador.obligatorio(codigo, "el código del lote", 10).toUpperCase();
        Lote lote = validarLote(cod, nombre, area, variedad, fechaTrasplante, tipo);
        try {
            Lote actual = loteDAO.buscar(cod);
            if (actual == null) {
                throw new ServicioException("El lote " + cod + " ya no existe.");
            }
            if (actual.getNombre().equals(lote.getNombre())
                    && Math.abs(actual.getArea() - lote.getArea()) < 0.001
                    && actual.getVariedad().equals(lote.getVariedad())
                    && actual.getFechaTrasplante().equals(lote.getFechaTrasplante())
                    && actual.getTipoCultivo() == lote.getTipoCultivo()) {
                throw new SinCambiosException();
            }
            LocalDate primerCorte = loteDAO.primerCorte(lote.getCodLote());
            if (primerCorte != null && lote.getFechaTrasplante().isAfter(primerCorte)) {
                throw new ServicioException("La fecha de trasplante no puede ser posterior al primer corte ("
                        + primerCorte.format(Validador.FORMATO_FECHA) + ").");
            }
            if (!loteDAO.actualizar(lote)) {
                throw new ServicioException("El lote " + lote.getCodLote() + " ya no existe.");
            }
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "modificar el lote");
        }
    }

    public void eliminarLote(String codigo) throws ServicioException {
        exigirVeguero();
        String cod = Validador.obligatorio(codigo, "el lote a eliminar", 10);
        try {
            int cortes = loteDAO.contarCortes(cod);
            if (cortes > 0) {
                throw new ServicioException("No se puede eliminar el lote " + cod + ": tiene " + cortes
                        + " cortes.");
            }
            if (!loteDAO.eliminar(cod)) {
                throw new ServicioException("El lote " + cod + " ya no existe.");
            }
        } catch (SQLException e) {
            throw errorAlEliminar(e, "el lote");
        }
    }

    private Lote validarLote(String cod, String nombre, String area, String variedad,
                             String fechaTrasplante, TipoCultivo tipo) throws ServicioException {
        String nom = Validador.soloLetras(nombre, "el nombre del lote", 2, 50);
        double hectareas = Validador.decimalPositivo(area, "el área", Validador.MAX_AREA);
        String var = Validador.alfanumerico(variedad, "la variedad", 2, 50);
        LocalDate fecha = Validador.fechaTrasplante(fechaTrasplante, LocalDate.now());
        if (tipo == null) {
            throw new ServicioException("Seleccione el tipo de cultivo.");
        }
        return new Lote(cod, nom, hectareas, var, fecha, tipo);
    }

    public void registrarCasa(String codigo, String nombre, String capacidad) throws ServicioException {
        exigirVeguero();
        String cod = Validador.codigoCasa(codigo);
        String nom = Validador.soloLetras(nombre, "el nombre de la casa", 2, 50);
        int cap = Validador.entero(capacidad, "la capacidad en cujes", 1, Validador.MAX_CAPACIDAD);
        try {
            casaDAO.insertar(new CasaCura(cod, nom, cap, 0));
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ServicioException("Ya existe una casa de cura con el código " + cod + ".");
            }
            throw ServicioException.desdeSQL(e, "registrar la casa de cura");
        }
    }

    public void modificarCasa(String codigo, String nombre, String capacidad) throws ServicioException {
        exigirVeguero();
        String cod = Validador.obligatorio(codigo, "el código de la casa", 10);
        String nom = Validador.soloLetras(nombre, "el nombre de la casa", 2, 50);
        int cap = Validador.entero(capacidad, "la capacidad en cujes", 1, Validador.MAX_CAPACIDAD);
        try {
            CasaCura actual = casaDAO.buscar(cod);
            if (actual == null) {
                throw new ServicioException("La casa de cura " + cod + " ya no existe.");
            }
            if (actual.getNombre().equals(nom) && actual.getCapacidad() == cap) {
                throw new SinCambiosException();
            }
            if (cap < actual.getCujesOcupados()) {
                throw new ServicioException("La capacidad no puede ser menor que los cujes ocupados: en "
                        + actual.getNombre() + " se están curando " + actual.getCujesOcupados() + " cujes.");
            }

            if (!casaDAO.actualizar(cod, nom, cap)) {
                throw new ServicioException("La capacidad no puede ser menor que los cujes ocupados de "
                        + actual.getNombre() + ". Actualice la tabla e intente de nuevo.");
            }
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "modificar la casa de cura");
        }
    }

    public void liberarCujes(String codigo, String cantidad) throws ServicioException {
        exigirVeguero();
        String cod = Validador.obligatorio(codigo, "la casa de cura", 10);
        int cujes = Validador.entero(cantidad, "los cujes a liberar", 1, Validador.MAX_CAPACIDAD);
        try {
            CasaCura actual = casaDAO.buscar(cod);
            if (actual == null) {
                throw new ServicioException("La casa de cura " + cod + " ya no existe.");
            }
            if (cujes > actual.getCujesOcupados() || !casaDAO.liberarCujes(cod, cujes)) {
                throw new ServicioException("Solo hay "
                        + actual.getCujesOcupados() + " cujes ocupados en " + actual.getNombre() + ".");
            }
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "liberar los cujes");
        }
    }

    public void eliminarCasa(String codigo) throws ServicioException {
        exigirVeguero();
        String cod = Validador.obligatorio(codigo, "la casa a eliminar", 10);
        try {
            CasaCura actual = casaDAO.buscar(cod);
            if (actual == null) {
                throw new ServicioException("La casa de cura " + cod + " ya no existe.");
            }
            if (actual.getCujesOcupados() > 0) {
                throw new ServicioException("No se puede eliminar: tiene "
                        + actual.getCujesOcupados() + " cujes curándose.");
            }
            int cortes = casaDAO.contarCortes(cod);
            if (cortes > 0) {
                throw new ServicioException("No se puede eliminar: la usaron " + cortes + " cortes.");
            }
            casaDAO.eliminar(cod);
        } catch (SQLException e) {
            throw errorAlEliminar(e, "la casa de cura");
        }
    }

    public void registrarCampana(String anioTexto, String inicioTexto, String finTexto, String precioTexto)
            throws ServicioException {
        exigirVeguero();
        Campana c = validarCampana(anioTexto, inicioTexto, finTexto, precioTexto);
        try {
            if (campanaDAO.seSolapa(c.getFechaInicio(), c.getFechaFin())) {
                throw new ServicioException("Las fechas se solapan con otra campaña.");
            }
            campanaDAO.insertar(c);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ServicioException("Ya existe la campaña " + c.getAnio() + ".");
            }
            throw ServicioException.desdeSQL(e, "registrar la campaña");
        }
    }

    public void modificarCampana(String anioTexto, String inicioTexto, String finTexto, String precioTexto)
            throws ServicioException {
        exigirVeguero();
        Campana nueva = validarCampana(anioTexto, inicioTexto, finTexto, precioTexto);
        int anio = nueva.getAnio();
        try {
            Campana actual = buscarCampana(anio);
            if (actual == null) {
                throw new ServicioException("La campaña " + anio + " ya no existe.");
            }
            if (actual.getFechaInicio().equals(nueva.getFechaInicio())
                    && actual.getFechaFin().equals(nueva.getFechaFin())
                    && Math.abs(actual.getPrecioCuje() - nueva.getPrecioCuje()) < 0.001) {
                throw new SinCambiosException();
            }
            if (campanaDAO.seSolapaConOtra(anio, nueva.getFechaInicio(), nueva.getFechaFin())) {
                throw new ServicioException("Las nuevas fechas se solapan con otra campaña.");
            }
            int fuera = campanaDAO.contarCortesFuera(anio, nueva.getFechaInicio(), nueva.getFechaFin());
            if (fuera > 0) {
                throw new ServicioException("Con esas fechas quedarían " + fuera + " cortes fuera de la campaña.");
            }
            if (Math.abs(actual.getPrecioCuje() - nueva.getPrecioCuje()) > 0.001
                    && campanaDAO.contarPagosAprobados(anio) > 0) {
                throw new ServicioException("No se puede cambiar el precio: ya hay pagos aprobados.");
            }
            campanaDAO.actualizar(nueva);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "modificar la campaña");
        }
    }

    public void eliminarCampana(int anio) throws ServicioException {
        exigirVeguero();
        try {
            int cortes = campanaDAO.contarCortes(anio);
            int pagos = campanaDAO.contarPagos(anio);
            if (cortes > 0 || pagos > 0) {
                throw new ServicioException("No se puede eliminar: tiene " + cortes
                        + " cortes y " + pagos + " pagos.");
            }
            if (!campanaDAO.eliminar(anio)) {
                throw new ServicioException("La campaña " + anio + " ya no existe.");
            }
        } catch (SQLException e) {
            throw errorAlEliminar(e, "la campaña");
        }
    }

    private Campana validarCampana(String anioTexto, String inicioTexto, String finTexto, String precioTexto)
            throws ServicioException {
        int anio = Validador.entero(anioTexto, "el año de la campaña", Validador.ANIO_MINIMO_CAMPANA,
                Validador.ANIO_MAXIMO_CAMPANA);
        LocalDate inicio = Validador.fecha(inicioTexto, "la fecha de inicio");
        LocalDate fin = Validador.fecha(finTexto, "la fecha de fin");
        Validador.fechasCampana(anio, inicio, fin);
        double precio = Validador.decimalPositivo(precioTexto, "el precio por cuje", Validador.MAX_PRECIO);
        return new Campana(anio, inicio, fin, precio);
    }

    private Campana buscarCampana(int anio) throws SQLException {
        for (Campana c : campanaDAO.listar()) {
            if (c.getAnio() == anio) {
                return c;
            }
        }
        return null;
    }

    public void registrarRecolector(String codigo, String nombre, String ci, String telefono)
            throws ServicioException {
        exigirCapataz();
        Recolector r = validarRecolector(Validador.codigoRecolector(codigo), nombre, ci, telefono);
        try {
            recolectorDAO.insertar(r);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ServicioException("Ya existe ese código o ese carné.");
            }
            throw ServicioException.desdeSQL(e, "registrar el recolector");
        }
    }

    public void modificarRecolector(String codigo, String nombre, String ci, String telefono)
            throws ServicioException {
        exigirCapataz();
        String cod = Validador.obligatorio(codigo, "el código del recolector", 10).toUpperCase();
        Recolector r = validarRecolector(cod, nombre, ci, telefono);
        try {
            Recolector actual = recolectorDAO.buscar(cod);
            if (actual == null) {
                throw new ServicioException("El recolector " + cod + " ya no existe.");
            }

            if (actual.getNombre().equals(r.getNombre()) && actual.getCi().equals(r.getCi())
                    && java.util.Objects.equals(actual.getTelefono(), r.getTelefono())) {
                throw new SinCambiosException();
            }
            if (!recolectorDAO.actualizar(r)) {
                throw new ServicioException("El recolector " + r.getCodRec() + " ya no existe.");
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ServicioException("Ya hay otro recolector con el carné " + r.getCi() + ".");
            }
            throw ServicioException.desdeSQL(e, "modificar el recolector");
        }
    }

    public void eliminarRecolector(String codigo, ListaCortes listaDelDia) throws ServicioException {
        exigirCapataz();
        String cod = Validador.obligatorio(codigo, "el recolector a eliminar", 10);
        if (listaDelDia != null && listaDelDia.cujesRecolector(cod) > 0) {
            throw new ServicioException("No se puede eliminar: tiene cortes en la lista del día.");
        }
        try {
            int cortes = recolectorDAO.contarCortes(cod);
            if (cortes > 0) {
                throw new ServicioException("No se puede eliminar: tiene " + cortes + " cortes registrados.");
            }
            if (!recolectorDAO.eliminar(cod)) {
                throw new ServicioException("El recolector " + cod + " ya no existe.");
            }
        } catch (SQLException e) {
            throw errorAlEliminar(e, "el recolector");
        }
    }

    private Recolector validarRecolector(String cod, String nombre, String ci, String telefono)
            throws ServicioException {
        String nom = Validador.nombrePersona(nombre, "el nombre del recolector", 100);
        String carne = Validador.carne(ci);
        String tel = Validador.telefonoOpcional(telefono);
        return new Recolector(cod, nom, carne, tel);
    }

    private static ServicioException errorAlEliminar(SQLException e, String que) {
        if ("23503".equals(e.getSQLState())) {
            return new ServicioException("No se puede eliminar " + que + ": otros registros dependen de él.");
        }
        return ServicioException.desdeSQL(e, "eliminar " + que);
    }

    public ColaPagos cargarColaPagos() throws ServicioException {
        exigirVeguero();
        List<Pago> pendientes;
        try {
            pendientes = pagoDAO.listarPendientes();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "cargar los pagos pendientes");
        }

        ColaPagos cola = new ColaPagos();
        for (Pago p : pendientes) {
            cola.encolar(p);
        }
        return cola;
    }

    public Pago aprobarSiguientePago(ColaPagos cola) throws ServicioException {
        exigirVeguero();
        if (cola == null || cola.estaVacia()) {
            throw new ServicioException("No hay pagos pendientes de aprobación.");
        }
        Pago siguiente = cola.verFrente();
        boolean aprobado;
        try {
            aprobado = pagoDAO.aprobar(siguiente.getCodRec(), siguiente.getFecha(), usuario.getIdUsuario());
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "aprobar el pago");
        }
        cola.desencolar();
        if (!aprobado) {
            throw new ServicioException("El pago de " + siguiente.getNombreRecolector()
                    + " ya estaba aprobado; se quitó de la cola.");
        }
        return siguiente;
    }

    public List<Object[]> rendimientoLotes(int anio) throws ServicioException {
        exigirVeguero();
        try {
            return reporteDAO.rendimientoLotes(anio);
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "consultar el rendimiento");
        }
    }

    public List<Object[]> rendimientoPorCampana() throws ServicioException {
        exigirVeguero();
        try {
            return reporteDAO.rendimientoPorCampana();
        } catch (SQLException e) {
            throw ServicioException.desdeSQL(e, "consultar el rendimiento por campaña");
        }
    }

    private void exigirVeguero() throws ServicioException {
        if (usuario == null || !usuario.esVeguero()) {
            throw new ServicioException("Esta operación solo la puede hacer el veguero.");
        }
    }

    private void exigirCapataz() throws ServicioException {
        if (usuario == null || !usuario.esCapataz()) {
            throw new ServicioException("Esta operación solo la puede hacer el capataz.");
        }
    }
}
