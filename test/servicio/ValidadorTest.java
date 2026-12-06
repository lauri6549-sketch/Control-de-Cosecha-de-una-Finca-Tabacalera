package servicio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import modelo.CasaCura;
import modelo.PisoFoliar;

class ValidadorTest {
    private static final LocalDate HOY = LocalDate.of(2026, 12, 5);

    @Nested
    @DisplayName("Cortes: hojas, orden de pisos y capacidad")
    class Cortes {
        @Test
        @DisplayName("Hojas válidas")
        void hojasValidas() throws ServicioException {
            assertEquals(1250, Validador.hojas("1250"));
            assertEquals(1250, Validador.hojas("  1250  "));
        }

        @Test
        @DisplayName("Hojas vacías, con letras, signos, decimales, cero o negativas se rechazan")
        void hojasInvalidas() {
            ServicioException vacio = assertThrows(ServicioException.class, () -> Validador.hojas(""));
            assertEquals("Escriba la cantidad de hojas.", vacio.getMessage());
            for (String malo : new String[] {"mil", "12.5", "0", "-5", "+5", "1.000", "100001"}) {
                assertThrows(ServicioException.class, () -> Validador.hojas(malo), malo);
            }
        }

        @Test
        @DisplayName("Ejemplo del enunciado: corona sin centro gordo se rechaza")
        void coronaSinCentroGordo() {
            ServicioException e = assertThrows(ServicioException.class,
                    () -> Validador.ordenPiso(PisoFoliar.CORONA, false, "La Ceiba"));
            assertTrue(e.getMessage().contains("corona"));
            assertTrue(e.getMessage().contains("centro gordo"));
            assertTrue(e.getMessage().contains("La Ceiba"));
        }

        @Test
        @DisplayName("Libra de pie siempre se puede; un piso con su anterior registrado también")
        void ordenCorrecto() {
            assertDoesNotThrow(() -> Validador.ordenPiso(PisoFoliar.LIBRA_DE_PIE, false, "La Ceiba"));
            assertDoesNotThrow(() -> Validador.ordenPiso(PisoFoliar.CENTRO_LIGERO, true, "La Ceiba"));
        }

        @Test
        @DisplayName("Capacidad: el ejemplo (13 cujes) cabe en la casa 2 con 24 libres")
        void capacidadSuficiente() {
            CasaCura casa2 = new CasaCura("CC-02", "Casa de cura Dos", 60, 36);
            assertDoesNotThrow(() -> Validador.capacidad(casa2, 0, 13));
        }

        @Test
        @DisplayName("Capacidad: se cuentan también los cujes del día que aún no están guardados")
        void capacidadInsuficiente() {
            CasaCura casa3 = new CasaCura("CC-03", "Casa de cura Tres", 30, 25);
            assertDoesNotThrow(() -> Validador.capacidad(casa3, 0, 5));
            assertThrows(ServicioException.class, () -> Validador.capacidad(casa3, 0, 6));

            assertThrows(ServicioException.class, () -> Validador.capacidad(casa3, 3, 3));
        }
    }

    @Nested
    @DisplayName("Códigos y nombres")
    class CodigosYNombres {
        @Test
        @DisplayName("Códigos: prefijo, guion y 2 o 3 dígitos; se pasan a mayúsculas")
        void codigos() throws ServicioException {
            assertEquals("L-05", Validador.codigoLote("l-05"));
            assertEquals("CC-12", Validador.codigoCasa(" cc-12 "));
            assertEquals("R-107", Validador.codigoRecolector("R-107"));
            for (String malo : new String[] {"L5", "L-5", "L-0005", "L-001", "LOTE-01", "X-01", "L-00", "L-ab", "CC-01"}) {
                assertThrows(ServicioException.class, () -> Validador.codigoLote(malo), malo);
            }
            assertThrows(ServicioException.class, () -> Validador.codigoCasa("C-01"));
            assertThrows(ServicioException.class, () -> Validador.codigoRecolector("RR-01"));
        }

        @Test
        @DisplayName("Nombres de lote y casa: solo letras y espacios (con tildes y ñ)")
        void soloLetras() throws ServicioException {
            assertEquals("Las Cañas", Validador.soloLetras("  Las   Cañas ", "el nombre", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.soloLetras("La Ceiba 2", "el nombre", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.soloLetras("Casa de cura 2", "el nombre", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.soloLetras("123", "el nombre", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.soloLetras("La-Ceiba", "el nombre", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.soloLetras("A", "el nombre", 2, 50));
        }

        @Test
        @DisplayName("Nombre de persona: solo letras y al menos nombre y un apellido")
        void nombrePersona() throws ServicioException {
            assertEquals("Alberto Suárez Rivero", Validador.nombrePersona("Alberto Suárez Rivero", "el nombre", 100));
            assertEquals("Juan de la Cruz", Validador.nombrePersona("Juan de la Cruz", "el nombre", 100));
            assertThrows(ServicioException.class, () -> Validador.nombrePersona("Alberto", "el nombre", 100));
            assertThrows(ServicioException.class, () -> Validador.nombrePersona("Pedro 2", "el nombre", 100));
            assertThrows(ServicioException.class, () -> Validador.nombrePersona("J Pérez", "el nombre", 100));
        }

        @Test
        @DisplayName("Variedad: letras y números, empezando por letra")
        void alfanumerico() throws ServicioException {
            assertEquals("Criollo 98", Validador.alfanumerico("Criollo 98", "la variedad", 2, 50));
            assertEquals("Habana 2000", Validador.alfanumerico("Habana 2000", "la variedad", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.alfanumerico("98 Criollo", "la variedad", 2, 50));
            assertThrows(ServicioException.class, () -> Validador.alfanumerico("Criollo#98", "la variedad", 2, 50));
        }
    }

    @Nested
    @DisplayName("Carné de identidad y teléfono")
    class Personas {
        @Test
        @DisplayName("Carné válido: 11 dígitos con fecha real; el 7.º dígito indica el siglo")
        void carneValido() throws ServicioException {
            assertEquals("92041245678", Validador.carne("92041245678", HOY));
            assertEquals("05030162345", Validador.carne("05030162345", HOY));
            assertEquals("00022962345", Validador.carne("00022962345", HOY));
        }

        @Test
        @DisplayName("Carné con día 40, mes 13 o 29 de febrero en año no bisiesto se rechaza")
        void carneFechaImposible() {
            assertThrows(ServicioException.class, () -> Validador.carne("92044045678", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("92130145678", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("93022945678", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("00000000001", HOY));
        }

        @Test
        @DisplayName("Carné: edad entre 18 y 75 años, con los límites exactos")
        void carneEdad() {
            assertDoesNotThrow(() -> Validador.carne("08120562345", HOY));
            ServicioException menor = assertThrows(ServicioException.class,
                    () -> Validador.carne("08120662345", HOY));
            assertTrue(menor.getMessage().contains("18"), menor.getMessage());
            assertDoesNotThrow(() -> Validador.carne("51120512345", HOY));
            ServicioException mayor = assertThrows(ServicioException.class,
                    () -> Validador.carne("50120512345", HOY));
            assertTrue(mayor.getMessage().contains("75"), mayor.getMessage());
        }

        @Test
        @DisplayName("Carné: longitud, letras, fecha futura y siglo equivocado")
        void carneOtrasReglas() {
            assertThrows(ServicioException.class, () -> Validador.carne("1234", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("9204124567A", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("30010165432", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("12010165432", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("20010145432", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("05030112345", HOY));
            assertThrows(ServicioException.class, () -> Validador.carne("00022912345", HOY));
        }

        @Test
        @DisplayName("Teléfono opcional: vacío se guarda como null; si se escribe, 8 dígitos exactos")
        void telefono() throws ServicioException {
            assertNull(Validador.telefonoOpcional("   "));
            assertEquals("52310007", Validador.telefonoOpcional("52310007"));
            assertThrows(ServicioException.class, () -> Validador.telefonoOpcional("52-31"));
            assertThrows(ServicioException.class, () -> Validador.telefonoOpcional("5231000"));
            assertThrows(ServicioException.class, () -> Validador.telefonoOpcional("523100071"));
            assertThrows(ServicioException.class, () -> Validador.telefonoOpcional("5231000A"));
        }
    }

    @Nested
    @DisplayName("Fechas y números")
    class FechasYNumeros {
        @Test
        @DisplayName("Fechas en formato dd/mm/aaaa; se rechazan fechas imposibles")
        void fechas() throws ServicioException {
            assertEquals(LocalDate.of(2026, 9, 28), Validador.fecha("28/09/2026", "la fecha"));

            assertThrows(ServicioException.class, () -> Validador.fecha("31/02/2026", "la fecha"));
            assertThrows(ServicioException.class, () -> Validador.fecha("2026-09-28", "la fecha"));
            assertThrows(ServicioException.class, () -> Validador.fecha("1/9/2026", "la fecha"));
        }

        @Test
        @DisplayName("Fecha de trasplante: no futura y no anterior al año 2000")
        void fechaTrasplante() throws ServicioException {
            assertEquals(HOY, Validador.fechaTrasplante("05/12/2026", HOY));
            assertThrows(ServicioException.class, () -> Validador.fechaTrasplante("06/12/2026", HOY));
            assertThrows(ServicioException.class, () -> Validador.fechaTrasplante("31/12/1999", HOY));
        }

        @Test
        @DisplayName("Campaña: inicio en su año, fin posterior y duración máxima de un año")
        void fechasCampana() {
            assertDoesNotThrow(() -> Validador.fechasCampana(2026,
                    LocalDate.of(2026, 9, 1), LocalDate.of(2027, 4, 30)));
            assertThrows(ServicioException.class, () -> Validador.fechasCampana(2026,
                    LocalDate.of(2025, 9, 1), LocalDate.of(2026, 4, 30)));
            assertThrows(ServicioException.class, () -> Validador.fechasCampana(2026,
                    LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 1)));
            assertThrows(ServicioException.class, () -> Validador.fechasCampana(2026,
                    LocalDate.of(2026, 1, 1), LocalDate.of(2027, 6, 1)));
        }

        @Test
        @DisplayName("Decimales: coma o punto, máximo 2 decimales, mayor que cero; rechaza NaN e Infinity")
        void decimales() throws ServicioException {
            assertEquals(2.5, Validador.decimalPositivo("2,5", "el área", 1000));
            assertEquals(25.0, Validador.decimalPositivo("25.00", "el precio", 1000));
            for (String malo : new String[] {"0", "2,555", "NaN", "Infinity", "1e3", "-3", "abc", "1001"}) {
                assertThrows(ServicioException.class, () -> Validador.decimalPositivo(malo, "el área", 1000), malo);
            }
        }

        @Test
        @DisplayName("Enteros: solo dígitos y dentro del rango")
        void enteros() throws ServicioException {
            assertEquals(60, Validador.entero("60", "la capacidad", 1, 100000));
            assertThrows(ServicioException.class, () -> Validador.entero("6O", "la capacidad", 1, 100000));
            assertThrows(ServicioException.class, () -> Validador.entero("0", "la capacidad", 1, 100000));
            assertThrows(ServicioException.class, () -> Validador.entero("99999999999", "la capacidad", 1, 100000));
        }
    }

    @Test
    @DisplayName("SHA-256 coincide con el de PostgreSQL (encode(sha256(...), 'hex'))")
    void sha256() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Seguridad.sha256("abc"));
        assertEquals(64, Seguridad.sha256("capataz123").length());
    }
}
