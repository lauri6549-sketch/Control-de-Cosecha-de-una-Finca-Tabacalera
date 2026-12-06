package estructuras;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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

import modelo.Corte;
import modelo.PisoFoliar;

class ListaCortesTest {
    private static final double PRECIO = 25.00;
    private ListaCortes lista;

    private static Corte corte(int num, String lote, PisoFoliar piso, String rec, int hojas, String casa) {
        return new Corte(num, LocalDate.now(), lote, "Lote " + lote, piso, rec, hojas, casa, 2026, 2);
    }

    @BeforeEach
    void crearLista() {
        lista = new ListaCortes();
    }

    @Nested
    @DisplayName("Estructura vacía")
    class Vacia {
        @Test
        @DisplayName("Una lista nueva está vacía, con cabeza y cola en null")
        void listaNuevaVacia() {
            assertTrue(lista.estaVacia());
            assertEquals(0, lista.getTamano());
            assertNull(lista.getCabeza());
            assertNull(lista.getCola());
        }

        @Test
        @DisplayName("Eliminar en una lista vacía devuelve false y no falla")
        void eliminarEnVacia() {
            assertFalse(lista.eliminar(1));
            assertEquals(0, lista.getTamano());
        }

        @Test
        @DisplayName("Buscar en una lista vacía devuelve null")
        void buscarEnVacia() {
            assertNull(lista.buscar(1));
        }

        @Test
        @DisplayName("Todos los totales de una lista vacía son cero")
        void totalesEnCero() {
            assertEquals(0, lista.totalHojasLote("L-01"));
            assertEquals(0, lista.totalCujesLote("L-01"));
            assertEquals(0, lista.totalHojasPiso(PisoFoliar.CORONA));
            assertEquals(0, lista.totalCujesPiso(PisoFoliar.CORONA));
            assertEquals(0.0, lista.pagoRecolector("R-07", PRECIO));

            assertArrayEquals(new int[6], lista.cujesPorPiso());
            assertArrayEquals(new int[6], lista.hojasPorPiso());
            assertEquals(0, lista.mayorNumero());
            assertEquals(0, lista.recolectoresDistintos().length);
        }

        @Test
        @DisplayName("Vaciar una lista vacía la deja vacía")
        void vaciarVacia() {
            lista.vaciar();
            assertTrue(lista.estaVacia());
        }

        @Test
        @DisplayName("No se puede agregar un corte nulo")
        void agregarNulo() {
            assertThrows(IllegalArgumentException.class, () -> lista.agregar(null));
        }
    }

    @Nested
    @DisplayName("Un solo elemento")
    class UnElemento {
        private Corte unico;

        @BeforeEach
        void agregarUno() {
            unico = corte(21, "L-01", PisoFoliar.CENTRO_LIGERO, "R-07", 1250, "CC-02");
            lista.agregar(unico);
        }

        @Test
        @DisplayName("Con un elemento, cabeza y cola son el mismo nodo")
        void cabezaIgualACola() {
            assertFalse(lista.estaVacia());
            assertEquals(1, lista.getTamano());
            assertSame(lista.getCabeza(), lista.getCola());
            assertSame(unico, lista.getCabeza().getDato());
            assertNull(lista.getCabeza().getSiguiente());
        }

        @Test
        @DisplayName("Los totales corresponden al único corte (ejemplo del enunciado: 13 cujes)")
        void totales() {
            assertEquals(1250, lista.totalHojasLote("L-01"));
            assertEquals(13, lista.totalCujesLote("L-01"));
            assertEquals(1250, lista.totalHojasPiso(PisoFoliar.CENTRO_LIGERO));
            assertEquals(13, lista.totalCujesPiso(PisoFoliar.CENTRO_LIGERO));
            assertEquals(0, lista.totalCujesPiso(PisoFoliar.CORONA));
            assertEquals(13 * PRECIO, lista.pagoRecolector("R-07", PRECIO));
            assertEquals(13, lista.cujesCasa("CC-02"));
        }

        @Test
        @DisplayName("Eliminar el único elemento deja la lista vacía (cabeza y cola en null)")
        void eliminarUnico() {
            assertTrue(lista.eliminar(21));
            assertTrue(lista.estaVacia());
            assertEquals(0, lista.getTamano());
            assertNull(lista.getCabeza());
            assertNull(lista.getCola());
        }

        @Test
        @DisplayName("Eliminar un número que no existe no cambia la lista")
        void eliminarInexistente() {
            assertFalse(lista.eliminar(99));
            assertEquals(1, lista.getTamano());
        }

        @Test
        @DisplayName("Después de eliminar el único, se puede volver a agregar")
        void agregarTrasEliminar() {
            lista.eliminar(21);
            Corte otro = corte(22, "L-02", PisoFoliar.LIBRA_DE_PIE, "R-01", 300, "CC-01");
            lista.agregar(otro);
            assertSame(otro, lista.getCabeza().getDato());
            assertSame(lista.getCabeza(), lista.getCola());
        }
    }

    @Nested
    @DisplayName("Varios elementos")
    class Varios {
        @BeforeEach
        void agregarVarios() {
            lista.agregar(corte(1, "L-01", PisoFoliar.LIBRA_DE_PIE, "R-01", 850, "CC-01"));
            lista.agregar(corte(2, "L-02", PisoFoliar.LIBRA_DE_PIE, "R-03", 790, "CC-01"));
            lista.agregar(corte(3, "L-01", PisoFoliar.UNO_Y_MEDIO, "R-07", 1150, "CC-02"));
            lista.agregar(corte(4, "L-02", PisoFoliar.UNO_Y_MEDIO, "R-01", 1020, "CC-02"));
        }

        @Test
        @DisplayName("Los cortes se agregan al final, en orden")
        void ordenDeInsercion() {
            NodoCorte n = lista.getCabeza();
            int esperado = 1;
            while (n != null) {
                assertEquals(esperado, n.getDato().getNumCorte());
                esperado++;
                n = n.getSiguiente();
            }
            assertEquals(4, lista.getCola().getDato().getNumCorte());
        }

        @Test
        @DisplayName("Total de un lote y de un piso")
        void totalesLoteYPiso() {
            assertEquals(2000, lista.totalHojasLote("L-01"));
            assertEquals(21, lista.totalCujesLote("L-01"));
            assertEquals(1640, lista.totalHojasPiso(PisoFoliar.LIBRA_DE_PIE));
            assertEquals(17, lista.totalCujesPiso(PisoFoliar.LIBRA_DE_PIE));
        }

        @Test
        @DisplayName("Arreglo de cujes indexado por piso foliar")
        void arregloPorPiso() {
            assertArrayEquals(new int[] {17, 23, 0, 0, 0, 0}, lista.cujesPorPiso());
        }

        @Test
        @DisplayName("Pago de un recolector con varios cortes: (9 + 11) x 25 = 500")
        void pagoRecolector() {
            assertEquals(20, lista.cujesRecolector("R-01"));
            assertEquals(500.0, lista.pagoRecolector("R-01", PRECIO));
            assertEquals(0.0, lista.pagoRecolector("R-99", PRECIO));
        }

        @Test
        @DisplayName("Eliminar el primero mueve la cabeza")
        void eliminarPrimero() {
            assertTrue(lista.eliminar(1));
            assertEquals(2, lista.getCabeza().getDato().getNumCorte());
            assertEquals(3, lista.getTamano());
        }

        @Test
        @DisplayName("Eliminar uno del medio enlaza el anterior con el siguiente")
        void eliminarDelMedio() {
            assertTrue(lista.eliminar(2));
            assertEquals(3, lista.getCabeza().getSiguiente().getDato().getNumCorte());
            assertNull(lista.buscar(2));
        }

        @Test
        @DisplayName("Eliminar el último mueve la cola y se puede seguir agregando al final")
        void eliminarUltimo() {
            assertTrue(lista.eliminar(4));
            assertEquals(3, lista.getCola().getDato().getNumCorte());
            assertNull(lista.getCola().getSiguiente());
            lista.agregar(corte(5, "L-03", PisoFoliar.LIBRA_DE_PIE, "R-05", 640, "CC-03"));
            assertEquals(5, lista.getCola().getDato().getNumCorte());
        }

        @Test
        @DisplayName("Recolectores y lotes distintos, sin repetir")
        void distintos() {
            assertArrayEquals(new String[] {"R-01", "R-03", "R-07"}, lista.recolectoresDistintos());
            assertArrayEquals(new String[] {"L-01", "L-02"}, lista.lotesDistintos());
        }

        @Test
        @DisplayName("Consultas de apoyo: existe piso, mayor número")
        void apoyo() {
            assertTrue(lista.existePiso("L-01", PisoFoliar.UNO_Y_MEDIO));
            assertFalse(lista.existePiso("L-01", PisoFoliar.CENTRO_LIGERO));
            assertEquals(4, lista.mayorNumero());
        }

        @Test
        @DisplayName("Vaciar deja la lista vacía")
        void vaciar() {
            lista.vaciar();
            assertTrue(lista.estaVacia());
            assertNull(lista.getCabeza());
            assertNull(lista.getCola());
        }
    }

    @Nested
    @DisplayName("Recursividad")
    class Recursividad {
        @Test
        @DisplayName("Caso base: lista vacía devuelve 0")
        void casoBase() {
            assertEquals(0, lista.totalHojasLote("L-01"));
            assertEquals(0, lista.cujesRecolector("R-01"));
        }

        @Test
        @DisplayName("Un nodo: cuenta solo si coincide el lote o el recolector")
        void unNodo() {
            lista.agregar(corte(1, "L-01", PisoFoliar.LIBRA_DE_PIE, "R-01", 1250, "CC-01"));
            assertEquals(1250, lista.totalHojasLote("L-01"));
            assertEquals(0, lista.totalHojasLote("L-02"));
            assertEquals(13, lista.cujesRecolector("R-01"));
            assertEquals(0, lista.cujesRecolector("R-03"));
        }

        @Test
        @DisplayName("Varios nodos: suma solo los que coinciden, sin importar su posición")
        void variosNodos() {
            lista.agregar(corte(1, "L-01", PisoFoliar.LIBRA_DE_PIE, "R-01", 1250, "CC-01"));
            lista.agregar(corte(2, "L-02", PisoFoliar.LIBRA_DE_PIE, "R-03", 800, "CC-01"));
            lista.agregar(corte(3, "L-01", PisoFoliar.UNO_Y_MEDIO, "R-03", 101, "CC-02"));
            lista.agregar(corte(4, "L-01", PisoFoliar.CENTRO_LIGERO, "R-01", 100, "CC-02"));
            assertEquals(1250 + 101 + 100, lista.totalHojasLote("L-01"));
            assertEquals(800, lista.totalHojasLote("L-02"));
            assertEquals(13 + 1, lista.cujesRecolector("R-01"));
            assertEquals(8 + 2, lista.cujesRecolector("R-03"));
        }

        @Test
        @DisplayName("Lista larga (1000 nodos): la recursión llega al final sin desbordar la pila")
        void listaLarga() {
            for (int i = 1; i <= 1000; i++) {
                lista.agregar(corte(i, "L-01", PisoFoliar.LIBRA_DE_PIE, "R-01", 100, "CC-01"));
            }
            assertEquals(100_000, lista.totalHojasLote("L-01"));
            assertEquals(1000, lista.cujesRecolector("R-01"));
        }

        @Test
        @DisplayName("Después de eliminar un nodo, la recursión ya no lo cuenta")
        void despuesDeEliminar() {
            lista.agregar(corte(1, "L-01", PisoFoliar.LIBRA_DE_PIE, "R-01", 1250, "CC-01"));
            lista.agregar(corte(2, "L-01", PisoFoliar.UNO_Y_MEDIO, "R-01", 300, "CC-01"));
            lista.eliminar(1);
            assertEquals(300, lista.totalHojasLote("L-01"));
            assertEquals(3, lista.cujesRecolector("R-01"));
        }
    }
}
