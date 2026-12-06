package servicio;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import datos.ConexionBD;
import modelo.Cambio;
import modelo.CasaCura;
import modelo.Corte;
import modelo.Lote;
import modelo.PisoFoliar;
import modelo.Recolector;
import modelo.Rol;
import modelo.TipoCultivo;
import modelo.Usuario;

public final class DatosDePrueba {
    public static final Usuario CAPATAZ = new Usuario(2, "capataz", "-", Rol.CAPATAZ, "Capataz de prueba");

    public static final Lote LA_CEIBA = new Lote("L-01", "La Ceiba", 2.50, "Criollo 98",
            LocalDate.of(2026, 9, 28), TipoCultivo.TAPADO);
    public static final Lote LAS_CANAS = new Lote("L-03", "Las Cañas", 1.80, "Habana 2000",
            LocalDate.of(2026, 10, 2), TipoCultivo.SOL);

    public static final Recolector R01 = new Recolector("R-01", "Pedro Martínez Cruz", "85031512345", "52310001");
    public static final Recolector R07 = new Recolector("R-07", "Alberto Suárez Rivero", "92041245678", "52310007");

    public static final CasaCura CC01 = new CasaCura("CC-01", "Casa de cura Uno", 100, 17);
    public static final CasaCura CC02 = new CasaCura("CC-02", "Casa de cura Dos", 60, 36);

    public static final LocalDate HOY = LocalDate.now();
    public static final LocalDate AYER = HOY.minusDays(1);

    private DatosDePrueba() {
    }

    public static Corte corte(int num, LocalDate fecha, Lote lote, PisoFoliar piso, Recolector rec,
                              int hojas, CasaCura casa) {
        return new Corte(num, fecha, lote.getCodLote(), lote.getNombre(), piso, rec.getCodRec(),
                hojas, casa.getCodCasa(), 2026, CAPATAZ.getIdUsuario());
    }

    public static Corte registrarEnMemoria(CosechaService servicio, Corte corte) {
        servicio.getLista().agregar(corte);
        servicio.getHistorial().apilar(Cambio.registro(corte));
        return corte;
    }

    public static void exigirBaseDeDatos() {
        try (Connection cn = ConexionBD.obtener()) {
            assumeTrue(cn.isValid(2), "Prueba omitida: sin conexión con la base de datos");
        } catch (SQLException e) {
            assumeTrue(false, "Prueba omitida: no hay conexión con PostgreSQL (" + e.getMessage() + ")");
        }
        try {
            new CosechaService(CAPATAZ).getCampanaActiva();
        } catch (ServicioException e) {
            assumeTrue(false, "Prueba omitida: " + e.getMessage());
        }
    }

    public static int mayorNumCorteBD() throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("SELECT COALESCE(MAX(num_corte), 0) FROM corte");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void ejecutar(String sql) throws SQLException {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }
}
