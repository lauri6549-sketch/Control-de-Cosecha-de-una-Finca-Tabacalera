package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static servicio.DatosDePrueba.CAPATAZ;
import static servicio.DatosDePrueba.CC01;
import static servicio.DatosDePrueba.CC02;
import static servicio.DatosDePrueba.HOY;
import static servicio.DatosDePrueba.LA_CEIBA;
import static servicio.DatosDePrueba.R01;
import static servicio.DatosDePrueba.R07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Cambio;
import modelo.Corte;
import modelo.PisoFoliar;

class CasosPruebaDeshacerCambioTest {
    private CosechaService servicio;
    private Corte corte;

    @BeforeEach
    void prepararCorteDelDia() {
        servicio = new CosechaService(CAPATAZ);
        corte = DatosDePrueba.corte(21, HOY, LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, 1250, CC02);
    }

    @Test
    @DisplayName("EC 4.1 Deshacer el registro de un corte")
    void cp1DeshacerRegistro() throws Exception {
        DatosDePrueba.registrarEnMemoria(servicio, corte);
        assertEquals("registro del corte Nº 21", servicio.deshacer());
        assertTrue(servicio.getLista().estaVacia(), "se elimina el nodo del corte registrado");
        assertTrue(servicio.getHistorial().estaVacia());
    }

    @Test
    @DisplayName("EC 4.2 Deshacer la anulación de un corte")
    void cp2DeshacerAnulacion() throws Exception {
        Corte otro = DatosDePrueba.corte(22, HOY, LA_CEIBA, PisoFoliar.UNO_Y_MEDIO, R01, 600, CC01);
        DatosDePrueba.registrarEnMemoria(servicio, corte);
        DatosDePrueba.registrarEnMemoria(servicio, otro);
        servicio.anularCorte(21);
        assertEquals("anulación del corte Nº 21", servicio.deshacer());
        assertEquals(2, servicio.getLista().getTamano());
        assertSame(corte, servicio.getLista().getCola().getDato(), "el corte vuelve al final de la lista");
        assertEquals(2, servicio.getHistorial().getTamano(), "quedan los dos registros");
    }

    @Test
    @DisplayName("EC 4.3 Deshacer la corrección de un corte")
    void cp3DeshacerCorreccion() throws Exception {
        DatosDePrueba.registrarEnMemoria(servicio, corte);

        servicio.getHistorial().apilar(Cambio.correccion(corte));
        corte.setCodRec("R-01");
        corte.setCantidadHojas(1400);
        corte.setCodCasa("CC-01");
        assertEquals("corrección del corte Nº 21", servicio.deshacer());
        assertSame(corte, servicio.getLista().buscar(21));
        assertEquals("R-07", corte.getCodRec());
        assertEquals(1250, corte.getCantidadHojas());
        assertEquals(13, corte.getCantidadCujes());
        assertEquals("CC-02", corte.getCodCasa());
        assertEquals(1, servicio.getHistorial().getTamano());
    }

    @Test
    @DisplayName("EC 4.4 No hay cambios que deshacer")
    void cp4HistorialVacio() {
        ServicioException e = assertThrows(ServicioException.class, servicio::deshacer);
        assertEquals("No hay ningún cambio que deshacer.", e.getMessage());
        assertTrue(servicio.getLista().estaVacia());
    }
}
