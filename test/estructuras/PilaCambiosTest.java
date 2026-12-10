package estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import modelo.Cambio;
import modelo.Corte;
import modelo.PisoFoliar;

class PilaCambiosTest {
    private PilaCambios pila;

    private static Corte corte(int num) {
        return new Corte(num, LocalDate.now(), "L-01", "La Ceiba", PisoFoliar.LIBRA_DE_PIE,
                "R-01", 1250, "CC-01", 2026, 2);
    }

    @BeforeEach
    void crearPila() {
        pila = new PilaCambios();
    }

    @Nested
    @DisplayName("Pila vacía")
    class Vacia {
        @Test
        @DisplayName("está vacía y tiene tamaño 0")
        void estadoInicial() {
            assertTrue(pila.estaVacia());
            assertEquals(0, pila.getTamano());
        }

        @Test
        @DisplayName("desapilar y verTope lanzan excepción con mensaje claro")
        void desapilarVacia() {
            IllegalStateException e = assertThrows(IllegalStateException.class, () -> pila.desapilar());
            assertEquals("La pila de cambios está vacía.", e.getMessage());
            assertThrows(IllegalStateException.class, () -> pila.verTope());
        }

        @Test
        @DisplayName("no se puede apilar null")
        void apilarNulo() {
            assertThrows(IllegalArgumentException.class, () -> pila.apilar(null));
            assertTrue(pila.estaVacia());
        }
    }

    @Nested
    @DisplayName("Un solo elemento")
    class UnElemento {
        private Cambio cambio;

        @BeforeEach
        void apilarUno() {
            cambio = Cambio.registro(corte(21));
            pila.apilar(cambio);
        }

        @Test
        @DisplayName("verTope lo devuelve sin quitarlo")
        void verTope() {
            assertSame(cambio, pila.verTope());
            assertEquals(1, pila.getTamano());
            assertFalse(pila.estaVacia());
        }

        @Test
        @DisplayName("desapilar lo devuelve y deja la pila vacía")
        void desapilar() {
            assertSame(cambio, pila.desapilar());
            assertTrue(pila.estaVacia());
            assertEquals(0, pila.getTamano());
        }

        @Test
        @DisplayName("la descripción indica el tipo y el número de corte")
        void descripcion() {
            assertEquals("registro del corte Nº 21", pila.verTope().getDescripcion());
        }
    }

    @Nested
    @DisplayName("Varios elementos")
    class Varios {
        private Cambio primero;
        private Cambio segundo;
        private Cambio tercero;

        @BeforeEach
        void apilarTres() {
            Corte c = corte(21);
            primero = Cambio.registro(c);
            segundo = Cambio.correccion(c);
            tercero = Cambio.anulacion(c);
            pila.apilar(primero);
            pila.apilar(segundo);
            pila.apilar(tercero);
        }

        @Test
        @DisplayName("salen en orden inverso al que entraron (LIFO)")
        void ordenLifo() {
            assertEquals(3, pila.getTamano());
            assertSame(tercero, pila.desapilar());
            assertSame(segundo, pila.desapilar());
            assertSame(primero, pila.desapilar());
            assertTrue(pila.estaVacia());
        }

        @Test
        @DisplayName("el tope es siempre el último apilado")
        void tope() {
            assertSame(tercero, pila.verTope());
            pila.desapilar();
            assertSame(segundo, pila.verTope());
        }

        @Test
        @DisplayName("vaciar deja la pila vacía")
        void vaciar() {
            pila.vaciar();
            assertTrue(pila.estaVacia());
            assertEquals(0, pila.getTamano());
        }
    }

    @Test
    @DisplayName("Cambio.correccion guarda los valores ANTERIORES aunque luego se modifique el corte")
    void correccionGuardaValoresAnteriores() {
        Corte c = corte(22);
        Cambio cambio = Cambio.correccion(c);
        c.setCodRec("R-03");
        c.setCantidadHojas(500);
        c.setCodCasa("CC-02");
        assertEquals("R-01", cambio.getCodRecAnterior());
        assertEquals(1250, cambio.getHojasAnterior());
        assertEquals("CC-01", cambio.getCodCasaAnterior());
        assertEquals(Cambio.Tipo.CORRECCION, cambio.getTipo());
    }
}
