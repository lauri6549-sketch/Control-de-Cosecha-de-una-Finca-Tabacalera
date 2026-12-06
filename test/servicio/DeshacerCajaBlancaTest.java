package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Cambio;
import modelo.Corte;
import modelo.PisoFoliar;

class DeshacerCajaBlancaTest {
    private CosechaService servicio;
    private Corte corte;

    @BeforeEach
    void preparar() {
        servicio = new CosechaService(DatosDePrueba.CAPATAZ);
        corte = DatosDePrueba.corte(21, DatosDePrueba.HOY, DatosDePrueba.LA_CEIBA, PisoFoliar.CENTRO_LIGERO,
                DatosDePrueba.R07, 1250, DatosDePrueba.CC02);
    }

    @Test
    @DisplayName("Camino 1: 1-2-8 (historial vacío)")
    void camino1() {
        ServicioException e = assertThrows(ServicioException.class, servicio::deshacer);
        assertEquals("No hay ningún cambio que deshacer.", e.getMessage());
    }

    @Test
    @DisplayName("Camino 2: 1-3-4-7-8 (el último cambio es un registro)")
    void camino2() throws ServicioException {
        DatosDePrueba.registrarEnMemoria(servicio, corte);
        assertEquals("registro del corte Nº 21", servicio.deshacer());
        assertTrue(servicio.getLista().estaVacia());
    }

    @Test
    @DisplayName("Camino 3: 1-3-5-7-8 (el último cambio es una anulación)")
    void camino3() throws ServicioException {
        servicio.getHistorial().apilar(Cambio.anulacion(corte));
        assertEquals("anulación del corte Nº 21", servicio.deshacer());
        assertSame(corte, servicio.getLista().buscar(21));
    }

    @Test
    @DisplayName("Camino 4: 1-3-6-7-8 (el último cambio es una corrección)")
    void camino4() throws ServicioException {
        servicio.getLista().agregar(corte);
        servicio.getHistorial().apilar(Cambio.correccion(corte));
        corte.setCantidadHojas(1400);
        assertEquals("corrección del corte Nº 21", servicio.deshacer());
        assertEquals(1250, corte.getCantidadHojas());
        assertTrue(servicio.getHistorial().estaVacia());
    }
}
