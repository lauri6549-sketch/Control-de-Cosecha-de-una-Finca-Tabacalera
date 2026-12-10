package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static servicio.DatosDePrueba.AYER;
import static servicio.DatosDePrueba.CAPATAZ;
import static servicio.DatosDePrueba.CC02;
import static servicio.DatosDePrueba.LA_CEIBA;
import static servicio.DatosDePrueba.R07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modelo.Campana;
import modelo.Corte;
import modelo.PisoFoliar;

class CasosPruebaRegistrarCorteTest {
    private CosechaService servicio;

    @BeforeEach
    void iniciarSesion() {
        servicio = new CosechaService(CAPATAZ);
    }

    private void comprobarRechazo(String mensaje, Executable accion) {
        ServicioException e = assertThrows(ServicioException.class, accion::ejecutar);
        assertEquals(mensaje, e.getMessage());
        assertTrue(servicio.getLista().estaVacia(), "no se agrega ningún nodo a la lista");
        assertTrue(servicio.getHistorial().estaVacia(), "no se apila ningún cambio");
    }

    @FunctionalInterface
    interface Executable {
        void ejecutar() throws Throwable;
    }

    @Test
    @DisplayName("EC 1.1 Corte válido (necesita la BD)")
    void cp1CorteValido() throws Exception {
        DatosDePrueba.exigirBaseDeDatos();
        int esperado = DatosDePrueba.mayorNumCorteBD() + 1;
        Corte c = servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "1250", CC02);
        assertEquals(esperado, c.getNumCorte());
        assertEquals(1250, c.getCantidadHojas());
        assertEquals(13, c.getCantidadCujes(), "1250 / 100 redondeado hacia arriba = 13 cujes");
        assertEquals("CC-02", c.getCodCasa());
        assertEquals(DatosDePrueba.HOY, c.getFecha());
        assertEquals(1, servicio.getLista().getTamano());
        assertEquals(c, servicio.getLista().getCola().getDato(), "se agrega al final de la lista");
        assertEquals("registro del corte Nº " + c.getNumCorte(), servicio.getHistorial().verTope().getDescripcion());
    }

    @Test
    @DisplayName("EC 1.2 Falta seleccionar un dato")
    void cp2FaltaSeleccionarDato() {
        comprobarRechazo("Seleccione el lote.",
                () -> servicio.registrarCorte(null, PisoFoliar.CENTRO_LIGERO, R07, "1250", CC02));
        comprobarRechazo("Seleccione el piso foliar.",
                () -> servicio.registrarCorte(LA_CEIBA, null, R07, "1250", CC02));
        comprobarRechazo("Seleccione el recolector.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, null, "1250", CC02));
        comprobarRechazo("Seleccione la casa de cura de destino.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "1250", null));
    }

    @Test
    @DisplayName("EC 1.3 Cantidad de hojas vacía")
    void cp3HojasVacia() {
        comprobarRechazo("Escriba la cantidad de hojas.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "", CC02));
        comprobarRechazo("Escriba la cantidad de hojas.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "   ", CC02));
    }

    @Test
    @DisplayName("EC 1.4 Cantidad de hojas que no es un número entero")
    void cp4HojasNoNumerica() {
        for (String hojas : new String[] {"12a0", "-50", "12.5"}) {
            comprobarRechazo("La cantidad de hojas: escriba solo dígitos.",
                    () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, hojas, CC02));
        }
    }

    @Test
    @DisplayName("EC 1.5 Cantidad de hojas fuera del rango 1..100000")
    void cp5HojasFueraDeRango() {
        for (String hojas : new String[] {"0", "100001"}) {
            comprobarRechazo("La cantidad de hojas debe estar entre 1 y 100000.",
                    () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, hojas, CC02));
        }
    }

    @Test
    @DisplayName("EC 1.6 Falta el piso foliar anterior (necesita la BD)")
    void cp6FaltaPisoAnterior() {
        DatosDePrueba.exigirBaseDeDatos();
        comprobarRechazo("No se puede cortar centro fino en La Ceiba: falta el centro ligero en esta campaña.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_FINO, R07, "1250", CC02));
    }

    @Test
    @DisplayName("EC 1.7 La casa de cura no tiene capacidad (necesita la BD)")
    void cp7SinCapacidad() {
        DatosDePrueba.exigirBaseDeDatos();
        comprobarRechazo("Sin capacidad en Casa de cura Dos: quedan 24 cujes libres y se necesitan 30.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "3000", CC02));

        comprobarRechazo("Sin capacidad en Casa de cura Dos: quedan 24 cujes libres y se necesitan 25.",
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "2401", CC02));
    }

    @Test
    @DisplayName("EC 1.8 Hay cortes de un día anterior sin guardar")
    void cp8CortesDeDiaAnterior() {
        Corte deAyer = DatosDePrueba.corte(21, AYER, LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, 1250, CC02);
        servicio.getLista().agregar(deAyer);
        ServicioException e = assertThrows(ServicioException.class,
                () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_FINO, R07, "900", CC02));
        assertEquals("Hay cortes del " + AYER.format(Validador.FORMATO_FECHA)
                + " sin guardar. Cierre esa jornada primero.", e.getMessage());
        assertEquals(1, servicio.getLista().getTamano(), "la lista sigue solo con el corte de ayer");
        assertTrue(servicio.getHistorial().estaVacia());
    }

    @Test
    @DisplayName("EC 1.9 No hay campaña activa para la fecha actual (necesita la BD)")
    void cp9SinCampanaActiva() throws Exception {
        DatosDePrueba.exigirBaseDeDatos();
        Campana activa = servicio.getCampanaActiva();

        DatosDePrueba.ejecutar("UPDATE campana SET fecha_inicio = CURRENT_DATE + 1 WHERE anio = " + activa.getAnio());
        try {
            comprobarRechazo("No hay campaña activa para hoy. El veguero debe registrarla.",
                    () -> servicio.registrarCorte(LA_CEIBA, PisoFoliar.CENTRO_LIGERO, R07, "1250", CC02));
        } finally {
            DatosDePrueba.ejecutar("UPDATE campana SET fecha_inicio = DATE '" + activa.getFechaInicio()
                    + "' WHERE anio = " + activa.getAnio());
        }
        assertEquals(activa.getAnio(), servicio.getCampanaActiva().getAnio(), "la campaña quedó restaurada");
    }
}
