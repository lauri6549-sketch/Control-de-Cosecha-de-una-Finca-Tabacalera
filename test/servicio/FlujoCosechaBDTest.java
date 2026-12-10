package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import datos.ConexionBD;
import estructuras.ColaPagos;
import estructuras.NodoPago;
import modelo.CasaCura;
import modelo.Corte;
import modelo.Lote;
import modelo.Pago;
import modelo.PisoFoliar;
import modelo.Recolector;
import modelo.TipoCultivo;
import modelo.Usuario;

class FlujoCosechaBDTest {
    private static final String LOTE = "L-997";
    private static final String CASA = "CC-997";
    private static final String REC = "R-997";

    private static Usuario capataz;
    private static Usuario veguero;

    @BeforeAll
    static void prepararDatos() {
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

        try {
            new CosechaService(capataz).getCampanaActiva();
        } catch (ServicioException e) {
            assumeTrue(false, "Prueba omitida: " + e.getMessage());
        }

        borrarDatosTemporales();
        ejecutar("INSERT INTO lote (cod_lote, nombre, area, variedad, fecha_trasplante, tipo_cultivo) "
                + "VALUES ('" + LOTE + "', 'Lote de prueba', 1.00, 'Corojo', DATE '2026-10-01', 'sol')");
        ejecutar("INSERT INTO casa_cura (cod_casa, nombre, capacidad, cujes_ocupados) "
                + "VALUES ('" + CASA + "', 'Casa de prueba', 20, 0)");
        ejecutar("INSERT INTO recolector (cod_rec, nombre, ci, telefono) "
                + "VALUES ('" + REC + "', 'Recolector de prueba', '98010112343', NULL)");
    }

    @AfterAll
    static void limpiar() {
        if (capataz != null) {
            borrarDatosTemporales();
        }
    }

    @Test
    @DisplayName("Flujo completo: lista + pila (deshacer) + recursividad + cola de pagos")
    void flujoCompleto() throws Exception {
        CosechaService cosecha = new CosechaService(capataz);
        Lote lote = new Lote(LOTE, "Lote de prueba", 1.00, "Corojo", LocalDate.of(2026, 10, 1), TipoCultivo.SOL);
        CasaCura casa = new CasaCura(CASA, "Casa de prueba", 20, 0);
        Recolector rec = new Recolector(REC, "Recolector de prueba", "98010112343", null);

        Corte c1 = cosecha.registrarCorte(lote, PisoFoliar.LIBRA_DE_PIE, rec, "1250", casa);
        assertEquals(13, c1.getCantidadCujes());
        assertEquals(1, cosecha.getLista().getTamano());
        assertEquals(1, cosecha.getHistorial().getTamano());

        ServicioException orden = assertThrows(ServicioException.class,
                () -> cosecha.registrarCorte(lote, PisoFoliar.CORONA, rec, "100", casa));
        assertTrue(orden.getMessage().contains("centro gordo"), orden.getMessage());

        ServicioException cap = assertThrows(ServicioException.class,
                () -> cosecha.registrarCorte(lote, PisoFoliar.UNO_Y_MEDIO, rec, "1000", casa));
        assertTrue(cap.getMessage().contains("capacidad"), cap.getMessage());
        assertEquals(1, cosecha.getHistorial().getTamano(), "un error no se apila");

        Corte c2 = cosecha.registrarCorte(lote, PisoFoliar.UNO_Y_MEDIO, rec, "500", casa);
        assertEquals(1250 + 500, cosecha.getLista().totalHojasLote(LOTE));
        assertEquals(13 + 5, cosecha.getLista().cujesRecolector(REC));
        assertEquals("registro del corte Nº " + c2.getNumCorte(), cosecha.deshacer());
        assertEquals("registro del corte Nº " + c1.getNumCorte(), cosecha.deshacer());
        assertTrue(cosecha.getLista().estaVacia());
        ServicioException nada = assertThrows(ServicioException.class, cosecha::deshacer);
        assertEquals("No hay ningún cambio que deshacer.", nada.getMessage());

        Corte c3 = cosecha.registrarCorte(lote, PisoFoliar.LIBRA_DE_PIE, rec, "1250", casa);
        cosecha.anularCorte(c3.getNumCorte());
        assertTrue(cosecha.getLista().estaVacia());
        cosecha.deshacer();
        assertSame(c3, cosecha.getLista().buscar(c3.getNumCorte()));

        cosecha.corregirCorte(c3.getNumCorte(), rec, "700", casa);
        assertEquals(7, c3.getCantidadCujes());
        cosecha.deshacer();
        assertEquals(1250, c3.getCantidadHojas());
        assertEquals(13, c3.getCantidadCujes());
        assertEquals(1, cosecha.getHistorial().getTamano());

        cosecha.cerrarJornada();
        assertTrue(cosecha.getLista().estaVacia());
        assertTrue(cosecha.getHistorial().estaVacia());
        assertEquals(1, entero("SELECT COUNT(*) FROM corte WHERE cod_lote = '" + LOTE + "'"));
        assertEquals(13, entero("SELECT cujes_ocupados FROM casa_cura WHERE cod_casa = '" + CASA + "'"));
        assertEquals(13, entero("SELECT total_cujes FROM pago WHERE cod_rec = '" + REC
                + "' AND aprobado = false"));

        GestionService gestion = new GestionService(veguero);
        ColaPagos cola = gestion.cargarColaPagos();
        Pago pagoPrueba = null;
        LocalDate anterior = LocalDate.MIN;
        for (NodoPago n = cola.getFrente(); n != null; n = n.getSiguiente()) {
            assertFalse(n.getDato().getFecha().isBefore(anterior), "la cola debe ir de la fecha más antigua a la más nueva");
            anterior = n.getDato().getFecha();
            if (REC.equals(n.getDato().getCodRec())) {
                pagoPrueba = n.getDato();
            }
        }
        assertNotNull(pagoPrueba, "el pago del recolector de prueba debe estar en la cola");

        ColaPagos soloPrueba = new ColaPagos();
        soloPrueba.encolar(pagoPrueba);
        assertSame(pagoPrueba, gestion.aprobarSiguientePago(soloPrueba));
        assertTrue(soloPrueba.estaVacia());
        assertEquals(1, entero("SELECT COUNT(*) FROM pago WHERE cod_rec = '" + REC + "' AND aprobado = true"));
        assertThrows(ServicioException.class, () -> gestion.aprobarSiguientePago(soloPrueba));

        assertThrows(ServicioException.class, () -> new GestionService(capataz).cargarColaPagos());
    }

    private static void borrarDatosTemporales() {
        ejecutar("DELETE FROM pago WHERE cod_rec = '" + REC + "'");
        ejecutar("DELETE FROM corte WHERE cod_lote = '" + LOTE + "' OR cod_rec = '" + REC + "' OR cod_casa = '" + CASA + "'");
        ejecutar("DELETE FROM recolector WHERE cod_rec = '" + REC + "'");
        ejecutar("DELETE FROM lote WHERE cod_lote = '" + LOTE + "'");
        ejecutar("DELETE FROM casa_cura WHERE cod_casa = '" + CASA + "'");
    }

    private static void ejecutar(String sql) {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error preparando la prueba: " + e.getMessage(), e);
        }
    }

    private static int entero(String sql) throws SQLException {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next(), "la consulta no devolvió filas: " + sql);
            return rs.getInt(1);
        }
    }
}
