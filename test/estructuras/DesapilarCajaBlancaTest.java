package estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Cambio;
import modelo.PisoFoliar;
import servicio.DatosDePrueba;

class DesapilarCajaBlancaTest {
    @Test
    @DisplayName("Camino 1: 1-2-4 (pila vacía)")
    void camino1() {
        PilaCambios pila = new PilaCambios();
        IllegalStateException e = assertThrows(IllegalStateException.class, pila::desapilar);
        assertEquals("La pila de cambios está vacía.", e.getMessage());
        assertEquals(0, pila.getTamano());
    }

    @Test
    @DisplayName("Camino 2: 1-3-4 (pila con un solo cambio)")
    void camino2() {
        PilaCambios pila = new PilaCambios();
        Cambio registro = Cambio.registro(DatosDePrueba.corte(21, DatosDePrueba.HOY, DatosDePrueba.LA_CEIBA,
                PisoFoliar.CENTRO_LIGERO, DatosDePrueba.R07, 1250, DatosDePrueba.CC02));
        pila.apilar(registro);
        assertSame(registro, pila.desapilar());
        assertTrue(pila.estaVacia());
        assertEquals(0, pila.getTamano());
    }
}
