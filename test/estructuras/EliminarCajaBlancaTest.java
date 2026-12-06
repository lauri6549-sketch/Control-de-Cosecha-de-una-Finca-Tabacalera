package estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Corte;
import modelo.PisoFoliar;
import servicio.DatosDePrueba;

class EliminarCajaBlancaTest {
    private ListaCortes lista;
    private Corte c21;
    private Corte c22;
    private Corte c23;

    private static Corte corte(int num, PisoFoliar piso) {
        return DatosDePrueba.corte(num, DatosDePrueba.HOY, DatosDePrueba.LA_CEIBA, piso,
                DatosDePrueba.R07, 1000, DatosDePrueba.CC02);
    }

    @BeforeEach
    void preparar() {
        lista = new ListaCortes();
        c21 = corte(21, PisoFoliar.CENTRO_LIGERO);
        c22 = corte(22, PisoFoliar.CENTRO_FINO);
        c23 = corte(23, PisoFoliar.CENTRO_GORDO);
    }

    @Test
    @DisplayName("Camino 1: 1-2-17 (lista vacía)")
    void camino1() {
        assertFalse(lista.eliminar(21));
        assertEquals(0, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 2: 1-3-4-5-6-7-17 (se elimina el único nodo)")
    void camino2() {
        lista.agregar(c21);
        assertTrue(lista.eliminar(21));
        assertNull(lista.getCabeza());
        assertNull(lista.getCola());
        assertEquals(0, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 3: 1-3-4-5-7-17 (se elimina el primero de dos nodos)")
    void camino3() {
        lista.agregar(c21);
        lista.agregar(c22);
        assertTrue(lista.eliminar(21));
        assertSame(c22, lista.getCabeza().getDato());
        assertSame(c22, lista.getCola().getDato());
        assertEquals(1, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 4: 1-3-8-9a-11-12-17 (un nodo con otro número)")
    void camino4() {
        lista.agregar(c21);
        assertFalse(lista.eliminar(99));
        assertEquals(1, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 5: 1-3-8-9a-9b-11-13-14-15-16-17 (se elimina el último de dos nodos)")
    void camino5() {
        lista.agregar(c21);
        lista.agregar(c22);
        assertTrue(lista.eliminar(22));
        assertSame(c21, lista.getCola().getDato());
        assertNull(lista.getCabeza().getSiguiente());
        assertEquals(1, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 6: 1-3-8-9a-9b-11-13-14-16-17 (se elimina el nodo del medio)")
    void camino6() {
        lista.agregar(c21);
        lista.agregar(c22);
        lista.agregar(c23);
        assertTrue(lista.eliminar(22));
        assertSame(c23, lista.getCabeza().getSiguiente().getDato());
        assertSame(c23, lista.getCola().getDato());
        assertEquals(2, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 7: 1-3-8-9a-9b-10-9a-11-12-17 (dos nodos, ninguno tiene el número)")
    void camino7() {
        lista.agregar(c21);
        lista.agregar(c22);
        assertFalse(lista.eliminar(99));
        assertEquals(2, lista.getTamano());
    }

    @Test
    @DisplayName("Camino 8: 1-3-8-9a-9b-10-9a-9b-11-13-14-15-16-17 (se recorre la lista y se elimina el último de tres)")
    void camino8() {
        lista.agregar(c21);
        lista.agregar(c22);
        lista.agregar(c23);
        assertTrue(lista.eliminar(23));
        assertSame(c22, lista.getCola().getDato());
        assertNull(lista.getCola().getSiguiente());
        assertEquals(2, lista.getTamano());
    }
}
