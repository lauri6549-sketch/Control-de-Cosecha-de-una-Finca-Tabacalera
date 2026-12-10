package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import datos.ConexionBD;
import modelo.TipoCultivo;
import modelo.Usuario;

class GestionBDTest {
    private static Usuario capataz;
    private static Usuario veguero;

    @BeforeAll
    static void conectar() {
        try (Connection cn = ConexionBD.obtener()) {
            assumeTrue(cn.isValid(2), "Sin conexión a la base de datos");
        } catch (SQLException e) {
            assumeTrue(false, "Prueba omitida: no hay conexión con PostgreSQL (" + e.getMessage() + ")");
        }
        try {
            capataz = GestionService.autenticar("capataz", "capataz123");
            veguero = GestionService.autenticar("veguero", "veguero123");
        } catch (ServicioException e) {
            assumeTrue(false, "Prueba omitida: no están los usuarios del script 02 (" + e.getMessage() + ")");
        }
        borrarTemporales();
    }

    @AfterAll
    static void limpiar() {
        if (capataz != null) {
            borrarTemporales();
        }
    }

    @Test
    @DisplayName("Gestionar lote: registrar, modificar, eliminar; no se elimina un lote con cortes")
    void gestionarLote() throws Exception {
        GestionService g = new GestionService(veguero);
        g.registrarLote("L-999", "Lote temporal", "1,5", "Corojo", "01/10/2026", TipoCultivo.SOL);
        g.modificarLote("L-999", "Lote cambiado", "2.25", "Criollo", "02/10/2026", TipoCultivo.TAPADO);
        assertEquals("Lote cambiado", texto("SELECT nombre FROM lote WHERE cod_lote = 'L-999'"));
        assertEquals("tapado", texto("SELECT tipo_cultivo FROM lote WHERE cod_lote = 'L-999'"));

        assertThrows(SinCambiosException.class,
                () -> g.modificarLote("L-999", "Lote cambiado", "2,25", "Criollo", "02/10/2026", TipoCultivo.TAPADO));

        assertThrows(ServicioException.class,
                () -> g.registrarLote("LOTE9", "Lote temporal", "1", "Corojo", "01/10/2026", TipoCultivo.SOL));
        assertThrows(ServicioException.class,
                () -> g.registrarLote("L-996", "Lote 2", "1", "Corojo", "01/10/2026", TipoCultivo.SOL));
        g.eliminarLote("L-999");
        assertEquals(0, entero("SELECT COUNT(*) FROM lote WHERE cod_lote = 'L-999'"));

        ServicioException e = assertThrows(ServicioException.class, () -> g.eliminarLote("L-01"));
        assertTrue(e.getMessage().contains("cortes"), e.getMessage());
        assertThrows(ServicioException.class, () -> g.modificarLote("NO-EXISTE", "x", "1", "x", "01/10/2026", TipoCultivo.SOL));
    }

    @Test
    @DisplayName("Gestionar casa de cura: registrar, modificar, liberar cujes, eliminar")
    void gestionarCasa() throws Exception {
        GestionService g = new GestionService(veguero);

        assertThrows(ServicioException.class, () -> g.registrarCasa("CC-999", "Casa 5", "10"));
        g.registrarCasa("CC-999", "Casa temporal", "10");
        assertEquals(0, entero("SELECT cujes_ocupados FROM casa_cura WHERE cod_casa = 'CC-999'"));
        g.modificarCasa("CC-999", "Casa grande", "10");
        assertEquals("Casa grande", texto("SELECT nombre FROM casa_cura WHERE cod_casa = 'CC-999'"));
        assertThrows(SinCambiosException.class, () -> g.modificarCasa("CC-999", "Casa grande", "10"));

        g.modificarCasa("CC-999", "Casa grande", "40");
        assertEquals(40, entero("SELECT capacidad FROM casa_cura WHERE cod_casa = 'CC-999'"));
        assertThrows(ServicioException.class, () -> g.modificarCasa("CC-999", "Casa grande", "0"));

        ejecutar("UPDATE casa_cura SET cujes_ocupados = 5 WHERE cod_casa = 'CC-999'");

        ServicioException menor = assertThrows(ServicioException.class,
                () -> g.modificarCasa("CC-999", "Casa grande", "4"));
        assertTrue(menor.getMessage().contains("cujes ocupados"), menor.getMessage());
        assertEquals(40, entero("SELECT capacidad FROM casa_cura WHERE cod_casa = 'CC-999'"));
        g.modificarCasa("CC-999", "Casa grande", "5");
        assertEquals(5, entero("SELECT capacidad FROM casa_cura WHERE cod_casa = 'CC-999'"));

        assertThrows(SQLException.class,
                () -> ejecutarSinAtrapar("UPDATE casa_cura SET capacidad = 4 WHERE cod_casa = 'CC-999'"));

        assertThrows(ServicioException.class, () -> g.liberarCujes("CC-999", "9"));
        assertThrows(ServicioException.class, () -> g.eliminarCasa("CC-999"));
        g.liberarCujes("CC-999", "5");
        assertEquals(0, entero("SELECT cujes_ocupados FROM casa_cura WHERE cod_casa = 'CC-999'"));
        g.eliminarCasa("CC-999");
        assertEquals(0, entero("SELECT COUNT(*) FROM casa_cura WHERE cod_casa = 'CC-999'"));

        assertThrows(ServicioException.class, () -> g.eliminarCasa("CC-01"));

        assertThrows(ServicioException.class, () -> new GestionService(capataz).registrarCasa("CC-998", "x", "5"));
    }

    @Test
    @DisplayName("Gestionar campaña: registrar, modificar, eliminar; sin solapes ni borrar campañas con cortes")
    void gestionarCampana() throws Exception {
        GestionService g = new GestionService(veguero);

        ServicioException antigua = assertThrows(ServicioException.class,
                () -> g.registrarCampana("2024", "01/09/2024", "30/04/2025", "30"));
        assertTrue(antigua.getMessage().contains("2025"), antigua.getMessage());
        g.registrarCampana("2099", "01/09/2099", "30/04/2100", "30");
        g.modificarCampana("2099", "15/09/2099", "15/04/2100", "32.50");
        assertEquals(32.50, Double.parseDouble(texto("SELECT precio_cuje FROM campana WHERE anio = 2099")), 0.001);
        assertThrows(SinCambiosException.class, () -> g.modificarCampana("2099", "15/09/2099", "15/04/2100", "32,50"));

        g.registrarCampana("2098", "01/09/2098", "30/04/2099", "30");
        ServicioException solape = assertThrows(ServicioException.class,
                () -> g.modificarCampana("2099", "01/01/2099", "15/04/2099", "30"));
        assertTrue(solape.getMessage().contains("solapan"), solape.getMessage());

        assertThrows(ServicioException.class, () -> g.modificarCampana("2099", "01/12/2098", "15/04/2099", "30"));
        g.eliminarCampana(2098);
        g.eliminarCampana(2099);
        assertEquals(0, entero("SELECT COUNT(*) FROM campana WHERE anio = 2099"));

        ServicioException e = assertThrows(ServicioException.class, () -> g.eliminarCampana(2026));
        assertTrue(e.getMessage().contains("cortes"), e.getMessage());
    }

    @Test
    @DisplayName("Gestionar recolector: registrar, modificar, eliminar; no se elimina uno con cortes")
    void gestionarRecolector() throws Exception {
        GestionService g = new GestionService(capataz);
        g.registrarRecolector("R-999", "Recolector Temporal", "95061512340", "");
        g.modificarRecolector("R-999", "Recolector Cambiado", "96071812341", "55555555");
        assertEquals("96071812341", texto("SELECT ci FROM recolector WHERE cod_rec = 'R-999'"));
        assertThrows(SinCambiosException.class,
                () -> g.modificarRecolector("R-999", "Recolector Cambiado", "96071812341", "55555555"));

        assertThrows(ServicioException.class, () -> g.modificarRecolector("R-999", "Recolector Cambiado", "96074012341", ""));
        assertThrows(ServicioException.class, () -> g.modificarRecolector("R-999", "Recolector Cambiado", "96071812341", "5555555"));
        g.eliminarRecolector("R-999", null);
        assertEquals(0, entero("SELECT COUNT(*) FROM recolector WHERE cod_rec = 'R-999'"));

        ServicioException e = assertThrows(ServicioException.class, () -> g.eliminarRecolector("R-01", null));
        assertTrue(e.getMessage().contains("cortes"), e.getMessage());
    }

    @Test
    @DisplayName("Pago es entidad DÉBIL: se identifica por (cod_rec, fecha) y se borra con su recolector")
    void pagoEntidadDebil() throws Exception {
        ejecutar("INSERT INTO recolector (cod_rec, nombre, ci) VALUES ('R-998', 'Dueño del pago', '97081912342')");
        ejecutar("INSERT INTO pago (cod_rec, fecha, anio, total_cujes) VALUES ('R-998', DATE '2026-11-01', 2026, 5)");

        SQLException dup = assertThrows(SQLException.class, () -> ejecutarSinAtrapar(
                "INSERT INTO pago (cod_rec, fecha, anio, total_cujes) VALUES ('R-998', DATE '2026-11-01', 2026, 3)"));
        assertEquals("23505", dup.getSQLState());

        ejecutar("INSERT INTO pago (cod_rec, fecha, anio, total_cujes) VALUES ('R-998', DATE '2026-11-02', 2026, 3)");

        SQLException fk = assertThrows(SQLException.class, () -> ejecutarSinAtrapar(
                "INSERT INTO pago (cod_rec, fecha, anio, total_cujes) VALUES ('NO-EXISTE', DATE '2026-11-01', 2026, 3)"));
        assertEquals("23503", fk.getSQLState());

        new GestionService(capataz).eliminarRecolector("R-998", null);
        assertEquals(0, entero("SELECT COUNT(*) FROM pago WHERE cod_rec = 'R-998'"));
    }

    private static void borrarTemporales() {
        ejecutar("DELETE FROM pago WHERE cod_rec IN ('R-998', 'R-999')");
        ejecutar("DELETE FROM recolector WHERE cod_rec IN ('R-998', 'R-999')");
        ejecutar("DELETE FROM lote WHERE cod_lote IN ('L-996', 'L-999')");
        ejecutar("DELETE FROM casa_cura WHERE cod_casa IN ('CC-998', 'CC-999')");
        ejecutar("DELETE FROM campana WHERE anio IN (2098, 2099)");
    }

    private static void ejecutar(String sql) {
        try {
            ejecutarSinAtrapar(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Error en la prueba: " + e.getMessage(), e);
        }
    }

    private static void ejecutarSinAtrapar(String sql) throws SQLException {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    private static int entero(String sql) throws SQLException {
        return Integer.parseInt(texto(sql));
    }

    private static String texto(String sql) throws SQLException {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next(), "la consulta no devolvió filas: " + sql);
            return rs.getString(1);
        }
    }
}
