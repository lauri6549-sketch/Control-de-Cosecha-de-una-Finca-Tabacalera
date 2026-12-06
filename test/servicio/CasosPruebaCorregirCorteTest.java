package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static servicio.DatosDePrueba.CAPATAZ;
import static servicio.DatosDePrueba.CC02;
import static servicio.DatosDePrueba.HOY;
import static servicio.DatosDePrueba.LA_CEIBA;
import static servicio.DatosDePrueba.R01;
import static servicio.DatosDePrueba.R07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Corte;
import modelo.PisoFoliar;

class CasosPruebaCorregirCorteTest {
    private CosechaService servicio;
    private Corte corte;

    @BeforeEach
    void prepararCorteDelDia() {
        servicio = new CosechaService(CAPATAZ);
        corte = DatosDePrueba.registrarEnMemoria(servicio,
                DatosDePrueba.corte(21, HOY, LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, 1250, CC02));
    }

    private void comprobarSinCambios() {
        assertEquals("R-07", corte.getCodRec());
        assertEquals(1250, corte.getCantidadHojas());
        assertEquals(13, corte.getCantidadCujes());
        assertEquals("CC-02", corte.getCodCasa());
        assertEquals(1, servicio.getHistorial().getTamano());
    }

    @Test
    @DisplayName("EC 2.1 Corrección válida (necesita la BD)")
    void cp1CorreccionValida() throws Exception {
        DatosDePrueba.exigirBaseDeDatos();
        servicio.corregirCorte(21, R01, "1400", CC02);
        assertSame(corte, servicio.getLista().buscar(21), "el corte sigue en el mismo nodo");
        assertEquals("R-01", corte.getCodRec());
        assertEquals(1400, corte.getCantidadHojas());
        assertEquals(14, corte.getCantidadCujes());
        assertEquals(2, servicio.getHistorial().getTamano());
        assertEquals("corrección del corte Nº 21", servicio.getHistorial().verTope().getDescripcion());
    }

    @Test
    @DisplayName("EC 2.3 No se cambió ningún dato")
    void cp3SinCambios() {
        ServicioException e = assertThrows(ServicioException.class,
                () -> servicio.corregirCorte(21, R07, "1250", CC02));
        assertInstanceOf(SinCambiosException.class, e, "se muestra como aviso (Pantalla 6)");
        assertEquals("No se ha modificado ningún dato.", e.getMessage());
        comprobarSinCambios();
    }

    @Test
    @DisplayName("EC 2.4 Cantidad de hojas no válida")
    void cp4HojasNoValidas() {
        ServicioException e = assertThrows(ServicioException.class,
                () -> servicio.corregirCorte(21, R07, "mil", CC02));
        assertEquals("La cantidad de hojas: escriba solo dígitos.", e.getMessage());
        e = assertThrows(ServicioException.class, () -> servicio.corregirCorte(21, R07, "0", CC02));
        assertEquals("La cantidad de hojas debe estar entre 1 y 100000.", e.getMessage());
        comprobarSinCambios();
    }

    @Test
    @DisplayName("EC 2.5 La casa de cura no tiene capacidad (necesita la BD)")
    void cp5SinCapacidad() {
        DatosDePrueba.exigirBaseDeDatos();

        ServicioException e = assertThrows(ServicioException.class,
                () -> servicio.corregirCorte(21, R07, "3800", CC02));
        assertEquals("Sin capacidad en Casa de cura Dos: quedan 24 cujes libres y se necesitan 38.", e.getMessage());
        comprobarSinCambios();
    }
}
