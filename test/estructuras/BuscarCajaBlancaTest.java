package estructuras;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Corte;
import modelo.PisoFoliar;
import servicio.DatosDePrueba;

class BuscarCajaBlancaTest {
    private ListaCortes lista;
    private Corte c21;

    @BeforeEach
    void preparar() {
        lista = new ListaCortes();
        c21 = DatosDePrueba.corte(21, DatosDePrueba.HOY, DatosDePrueba.LA_CEIBA, PisoFoliar.CENTRO_LIGERO,
                DatosDePrueba.R07, 1250, DatosDePrueba.CC02);
    }

    @Test
    @DisplayName("Camino 1: 1-2-6-7 (lista vacía)")
    void camino1() {
        assertNull(lista.buscar(21));
    }

    @Test
    @DisplayName("Camino 2: 1-2-3-4-7 (el corte está en el primer nodo)")
    void camino2() {
        lista.agregar(c21);
        assertSame(c21, lista.buscar(21));
    }

    @Test
    @DisplayName("Camino 3: 1-2-3-5-2-6-7 (un nodo con otro número)")
    void camino3() {
        lista.agregar(c21);
        assertNull(lista.buscar(99));
    }
}
