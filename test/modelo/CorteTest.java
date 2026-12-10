package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CorteTest {
    @Test
    @DisplayName("Cujes = hojas / 100 redondeando hacia arriba")
    void calcularCujes() {
        assertEquals(13, Corte.calcularCujes(1250));
        assertEquals(1, Corte.calcularCujes(1));
        assertEquals(1, Corte.calcularCujes(100));
        assertEquals(2, Corte.calcularCujes(101));
        assertEquals(0, Corte.calcularCujes(0));
    }

    @Test
    @DisplayName("Orden de los pisos: anterior y siguiente")
    void ordenPisos() {
        assertNull(PisoFoliar.LIBRA_DE_PIE.anterior());
        assertEquals(PisoFoliar.CENTRO_GORDO, PisoFoliar.CORONA.anterior());
        assertEquals(PisoFoliar.CENTRO_LIGERO, PisoFoliar.UNO_Y_MEDIO.siguiente());
        assertNull(PisoFoliar.CORONA.siguiente());
    }

    @Test
    @DisplayName("Conversión entre el texto de la base de datos y el enum")
    void desdeTexto() {
        assertEquals(PisoFoliar.CENTRO_LIGERO, PisoFoliar.desdeTexto("centro ligero"));
        assertEquals("centro gordo", PisoFoliar.CENTRO_GORDO.getTexto());
    }
}
