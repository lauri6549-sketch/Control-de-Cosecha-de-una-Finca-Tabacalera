package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static servicio.DatosDePrueba.AYER;
import static servicio.DatosDePrueba.CAPATAZ;
import static servicio.DatosDePrueba.CC01;
import static servicio.DatosDePrueba.CC02;
import static servicio.DatosDePrueba.HOY;
import static servicio.DatosDePrueba.LAS_CANAS;
import static servicio.DatosDePrueba.LA_CEIBA;
import static servicio.DatosDePrueba.R01;
import static servicio.DatosDePrueba.R07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Cambio;
import modelo.PisoFoliar;

class CasosPruebaAnularCorteTest {
    private CosechaService servicio;

    @BeforeEach
    void iniciarSesion() {
        servicio = new CosechaService(CAPATAZ);
    }

    @Test
    @DisplayName("EC 3.1 Anulación válida")
    void cp1AnulacionValida() throws Exception {
        DatosDePrueba.registrarEnMemoria(servicio,
                DatosDePrueba.corte(21, HOY, LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, 1250, CC02));
        servicio.anularCorte(21);
        assertNull(servicio.getLista().buscar(21), "se elimina el nodo del corte");
        assertTrue(servicio.getLista().estaVacia());
        assertEquals(Cambio.Tipo.ANULACION, servicio.getHistorial().verTope().getTipo());
        assertEquals("anulación del corte Nº 21", servicio.getHistorial().verTope().getDescripcion());
    }

    @Test
    @DisplayName("EC 3.4 El corte no es del día en curso")
    void cp4CorteDeOtroDia() {
        servicio.getLista().agregar(DatosDePrueba.corte(21, AYER, LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, 1250, CC02));
        ServicioException e = assertThrows(ServicioException.class, () -> servicio.anularCorte(21));
        assertEquals("Solo se anulan cortes de hoy. Este es del " + AYER.format(Validador.FORMATO_FECHA) + ".",
                e.getMessage());
        assertEquals(1, servicio.getLista().getTamano(), "el corte sigue en la lista");
        assertTrue(servicio.getHistorial().estaVacia());
    }

    @Test
    @DisplayName("EC 3.5 Otro corte del mismo lote depende del corte (necesita la BD)")
    void cp5OtroCorteDepende() {
        DatosDePrueba.exigirBaseDeDatos();

        DatosDePrueba.registrarEnMemoria(servicio,
                DatosDePrueba.corte(21, HOY, LAS_CANAS, PisoFoliar.UNO_Y_MEDIO, R01, 900, CC01));
        DatosDePrueba.registrarEnMemoria(servicio,
                DatosDePrueba.corte(22, HOY, LAS_CANAS, PisoFoliar.CENTRO_LIGERO, R01, 800, CC01));
        ServicioException e = assertThrows(ServicioException.class, () -> servicio.anularCorte(21));
        assertEquals("No se puede anular: el corte de centro ligero del mismo lote depende de este. Anule ese primero.",
                e.getMessage());
        assertEquals(2, servicio.getLista().getTamano(), "no se elimina ningún nodo");
        assertEquals(2, servicio.getHistorial().getTamano());
    }
}
