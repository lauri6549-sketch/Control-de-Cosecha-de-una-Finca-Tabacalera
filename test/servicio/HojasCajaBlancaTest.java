package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HojasCajaBlancaTest {
    private static String mensaje(String hojas) {
        return assertThrows(ServicioException.class, () -> Validador.hojas(hojas)).getMessage();
    }

    @Test
    @DisplayName("Camino 1: 1-2-6 (el texto no es solo dígitos)")
    void camino1() {
        assertEquals("La cantidad de hojas: escriba solo dígitos.", mensaje("12a0"));
    }

    @Test
    @DisplayName("Camino 2: 1-3a-4-6 (menor que el mínimo)")
    void camino2() {
        assertEquals("La cantidad de hojas debe estar entre 1 y 100000.", mensaje("0"));
    }

    @Test
    @DisplayName("Camino 3: 1-3a-3b-4-6 (mayor que el máximo)")
    void camino3() {
        assertEquals("La cantidad de hojas debe estar entre 1 y 100000.", mensaje("100001"));
    }

    @Test
    @DisplayName("Camino 4: 1-3a-3b-5-6 (dentro del rango)")
    void camino4() throws ServicioException {
        assertEquals(1250, Validador.hojas("1250"));
    }
}
