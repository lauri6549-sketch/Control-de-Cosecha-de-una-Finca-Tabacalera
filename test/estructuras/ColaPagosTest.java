package estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import modelo.Pago;

class ColaPagosTest {
    private ColaPagos cola;

    private static Pago pago(String codRec, int dia) {
        return new Pago(codRec, "Recolector " + codRec, LocalDate.of(2026, 11, dia), 2026, 10, 25.00, false);
    }

    @BeforeEach
    void crearCola() {
        cola = new ColaPagos();
    }

    @Nested
    @DisplayName("Cola vacía")
    class Vacia {
        @Test
        @DisplayName("está vacía, tamaño 0, frente y fin en null")
        void estadoInicial() {
            assertTrue(cola.estaVacia());
            assertEquals(0, cola.getTamano());
            assertNull(cola.getFrente());
            assertNull(cola.getFin());
        }

        @Test
        @DisplayName("desencolar y verFrente lanzan excepción con mensaje claro")
        void desencolarVacia() {
            IllegalStateException e = assertThrows(IllegalStateException.class, () -> cola.desencolar());
            assertEquals("La cola de pagos está vacía.", e.getMessage());
            assertThrows(IllegalStateException.class, () -> cola.verFrente());
        }

        @Test
        @DisplayName("no se puede encolar null")
        void encolarNulo() {
            assertThrows(IllegalArgumentException.class, () -> cola.encolar(null));
            assertTrue(cola.estaVacia());
        }

        @Test
        @DisplayName("vaciar una cola vacía no falla")
        void vaciarVacia() {
            cola.vaciar();
            assertTrue(cola.estaVacia());
        }
    }

    @Nested
    @DisplayName("Un solo elemento")
    class UnElemento {
        private Pago p;

        @BeforeEach
        void encolarUno() {
            p = pago("R-01", 28);
            cola.encolar(p);
        }

        @Test
        @DisplayName("frente y fin son el mismo nodo")
        void frenteIgualFin() {
            assertFalse(cola.estaVacia());
            assertEquals(1, cola.getTamano());
            assertSame(cola.getFrente(), cola.getFin());
            assertSame(p, cola.verFrente());
        }

        @Test
        @DisplayName("verFrente no quita el elemento")
        void verFrenteNoQuita() {
            cola.verFrente();
            assertEquals(1, cola.getTamano());
        }

        @Test
        @DisplayName("desencolar lo devuelve y deja frente y fin en null")
        void desencolarUnico() {
            assertSame(p, cola.desencolar());
            assertTrue(cola.estaVacia());
            assertNull(cola.getFrente());
            assertNull(cola.getFin());
            assertEquals(0, cola.getTamano());
        }

        @Test
        @DisplayName("después de vaciarse se puede volver a usar")
        void reutilizar() {
            cola.desencolar();
            Pago q = pago("R-03", 30);
            cola.encolar(q);
            assertSame(cola.getFrente(), cola.getFin());
            assertSame(q, cola.verFrente());
        }
    }

    @Nested
    @DisplayName("Varios elementos")
    class Varios {
        private Pago a;
        private Pago b;
        private Pago c;

        @BeforeEach
        void encolarTres() {
            a = pago("R-01", 28);
            b = pago("R-03", 29);
            c = pago("R-05", 30);
            cola.encolar(a);
            cola.encolar(b);
            cola.encolar(c);
        }

        @Test
        @DisplayName("salen en el mismo orden en que entraron (FIFO)")
        void ordenFifo() {
            assertSame(a, cola.desencolar());
            assertSame(b, cola.desencolar());
            assertSame(c, cola.desencolar());
            assertTrue(cola.estaVacia());
        }

        @Test
        @DisplayName("el fin se actualiza al encolar y el nodo anterior apunta al nuevo")
        void finActualizado() {
            assertSame(c, cola.getFin().getDato());
            Pago d = pago("R-07", 30);
            cola.encolar(d);
            assertSame(d, cola.getFin().getDato());
            assertNull(cola.getFin().getSiguiente());
            assertEquals(4, cola.getTamano());
            assertSame(a, cola.verFrente());
        }

        @Test
        @DisplayName("los nodos quedan enlazados de frente a fin")
        void enlaces() {
            NodoPago n = cola.getFrente();
            assertSame(a, n.getDato());
            assertSame(b, n.getSiguiente().getDato());
            assertSame(c, n.getSiguiente().getSiguiente().getDato());
            assertSame(cola.getFin(), n.getSiguiente().getSiguiente());
        }

        @Test
        @DisplayName("desencolar avanza el frente y reduce el tamaño")
        void avanzaFrente() {
            cola.desencolar();
            assertSame(b, cola.verFrente());
            assertEquals(2, cola.getTamano());
            assertSame(c, cola.getFin().getDato());
        }

        @Test
        @DisplayName("vaciar deja la cola vacía")
        void vaciar() {
            cola.vaciar();
            assertTrue(cola.estaVacia());
            assertNull(cola.getFin());
            assertEquals(0, cola.getTamano());
        }
    }
}
