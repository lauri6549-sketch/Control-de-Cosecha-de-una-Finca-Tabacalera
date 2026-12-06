package servicio;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import modelo.CasaCura;
import modelo.PisoFoliar;

public class Validador {
    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final int MAX_HOJAS = 100000;

    public static final LocalDate FECHA_MINIMA = LocalDate.of(2000, 1, 1);

    public static final int EDAD_MINIMA = 18;
    public static final int EDAD_MAXIMA = 75;

    public static final int ANIO_MINIMO_CAMPANA = 2025;
    public static final int ANIO_MAXIMO_CAMPANA = 2100;

    public static final double MAX_AREA = 1000;
    public static final int MAX_CAPACIDAD = 100000;
    public static final double MAX_PRECIO = 10000;

    private Validador() {
    }

    public static String obligatorio(String texto, String campo, int largoMaximo) throws ServicioException {
        String valor = limpiar(texto);
        if (valor.isEmpty()) {
            throw new ServicioException("Escriba " + campo + ".");
        }
        if (valor.length() > largoMaximo) {
            throw new ServicioException(primeraMayuscula(campo) + ": máximo "
                    + largoMaximo + " caracteres.");
        }
        return valor;
    }

    public static String codigo(String texto, String prefijo, String campo) throws ServicioException {
        String valor = obligatorio(texto, campo, 10).toUpperCase().replace(" ", "");
        if (!valor.matches("\\Q" + prefijo + "\\E-([0-9]{2}|[1-9][0-9]{2})") || valor.endsWith("-00")) {
            throw new ServicioException(primeraMayuscula(campo) + " no es válido. Ejemplo: " + prefijo
                    + "-01 o " + prefijo + "-105.");
        }
        return valor;
    }

    public static String codigoLote(String texto) throws ServicioException {
        return codigo(texto, "L", "el código del lote");
    }

    public static String codigoCasa(String texto) throws ServicioException {
        return codigo(texto, "CC", "el código de la casa de cura");
    }

    public static String codigoRecolector(String texto) throws ServicioException {
        return codigo(texto, "R", "el código del recolector");
    }

    public static String soloLetras(String texto, String campo, int minimo, int maximo) throws ServicioException {
        String valor = obligatorio(texto, campo, maximo);
        if (!valor.matches("\\p{L}+( \\p{L}+)*")) {
            throw new ServicioException(primeraMayuscula(campo)
                    + ": solo letras y espacios.");
        }
        if (valor.length() < minimo) {
            throw new ServicioException(primeraMayuscula(campo) + ": mínimo " + minimo + " letras.");
        }
        return valor;
    }

    public static String nombrePersona(String texto, String campo, int maximo) throws ServicioException {
        String valor = soloLetras(texto, campo, 5, maximo);
        String[] palabras = valor.split(" ");
        if (palabras.length < 2) {
            throw new ServicioException("Escriba nombre y apellido.");
        }
        if (palabras[0].length() < 2 || palabras[palabras.length - 1].length() < 2) {
            throw new ServicioException("El nombre y el apellido deben tener al menos 2 letras.");
        }
        return valor;
    }

    public static String alfanumerico(String texto, String campo, int minimo, int maximo) throws ServicioException {
        String valor = obligatorio(texto, campo, maximo);
        if (!valor.matches("\\p{L}[\\p{L}0-9]*( [\\p{L}0-9]+)*")) {
            throw new ServicioException(primeraMayuscula(campo)
                    + ": letras, números y espacios, empezando por letra.");
        }
        if (valor.length() < minimo) {
            throw new ServicioException(primeraMayuscula(campo) + ": mínimo " + minimo + " caracteres.");
        }
        return valor;
    }

    public static int entero(String texto, String campo, int minimo, int maximo) throws ServicioException {
        String valor = obligatorio(texto, campo, 12);
        if (!valor.matches("[0-9]{1,9}")) {
            throw new ServicioException(primeraMayuscula(campo)
                    + ": escriba solo dígitos.");
        }
        int numero = Integer.parseInt(valor);
        if (numero < minimo || numero > maximo) {
            throw new ServicioException(primeraMayuscula(campo) + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return numero;
    }

    public static double decimalPositivo(String texto, String campo, double maximo) throws ServicioException {
        String valor = obligatorio(texto, campo, 15).replace(" ", "");
        if (!valor.matches("[0-9]{1,9}([.,][0-9]{1,2})?")) {
            throw new ServicioException(primeraMayuscula(campo)
                    + ": número con hasta 2 decimales (ej. 2,5).");
        }
        double numero = Double.parseDouble(valor.replace(',', '.'));
        if (numero <= 0) {
            throw new ServicioException(primeraMayuscula(campo) + " debe ser mayor que cero.");
        }
        if (numero > maximo) {
            throw new ServicioException(primeraMayuscula(campo) + " no puede ser mayor que "
                    + String.format("%.2f", maximo) + ".");
        }
        return numero;
    }

    public static int hojas(String texto) throws ServicioException {
        return entero(texto, "la cantidad de hojas", 1, MAX_HOJAS);
    }

    public static LocalDate fecha(String texto, String campo) throws ServicioException {
        String valor = obligatorio(texto, campo, 10);
        try {
            return LocalDate.parse(valor, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new ServicioException(primeraMayuscula(campo)
                    + ": fecha no válida (dd/mm/aaaa).");
        }
    }

    public static LocalDate fechaTrasplante(String texto, LocalDate hoy) throws ServicioException {
        LocalDate f = fecha(texto, "la fecha de trasplante");
        if (f.isAfter(hoy)) {
            throw new ServicioException("La fecha de trasplante no puede ser futura.");
        }
        if (f.isBefore(FECHA_MINIMA)) {
            throw new ServicioException("La fecha de trasplante es anterior al "
                    + FECHA_MINIMA.format(FORMATO_FECHA) + ".");
        }
        return f;
    }

    public static void fechasCampana(int anio, LocalDate inicio, LocalDate fin) throws ServicioException {
        if (inicio.getYear() != anio) {
            throw new ServicioException("La fecha de inicio debe ser del año " + anio + ".");
        }
        if (!fin.isAfter(inicio)) {
            throw new ServicioException("La fecha de fin debe ser posterior al inicio.");
        }
        if (fin.isAfter(inicio.plusYears(1))) {
            throw new ServicioException("Una campaña dura como máximo un año (fin hasta el "
                    + inicio.plusYears(1).format(FORMATO_FECHA) + ").");
        }
    }

    public static String carne(String texto) throws ServicioException {
        return carne(texto, LocalDate.now());
    }

    public static String carne(String texto, LocalDate hoy) throws ServicioException {
        String valor = obligatorio(texto, "el carné de identidad", 11).replace(" ", "");

        if (!valor.matches("[0-9]{11}")) {
            throw new ServicioException("El carné debe tener 11 dígitos.");
        }
        int aa = Integer.parseInt(valor.substring(0, 2));
        int mm = Integer.parseInt(valor.substring(2, 4));
        int dd = Integer.parseInt(valor.substring(4, 6));
        int siglo = valor.charAt(6) - '0';
        int anio = (siglo == 9 ? 1800 : siglo <= 5 ? 1900 : 2000) + aa;

        LocalDate nacimiento;
        try {
            nacimiento = LocalDate.of(anio, mm, dd);
        } catch (java.time.DateTimeException e) {
            throw new ServicioException("Carné no válido: " + String.format("%02d/%02d/%d", dd, mm, anio)
                    + " no es una fecha real.");
        }
        if (nacimiento.isAfter(hoy)) {
            throw new ServicioException("Carné no válido: nacimiento en el futuro. Revise el 7.º dígito (siglo).");
        }
        int edad = Period.between(nacimiento, hoy).getYears();
        if (edad < EDAD_MINIMA) {
            throw new ServicioException("Según el carné tiene " + edad + " años (mínimo " + EDAD_MINIMA + ").");
        }
        if (edad > EDAD_MAXIMA) {
            throw new ServicioException("Según el carné tiene " + edad + " años (máximo " + EDAD_MAXIMA
                    + "). Revise el 7.º dígito (siglo).");
        }
        return valor;
    }

    public static String telefonoOpcional(String texto) throws ServicioException {
        String valor = limpiar(texto).replace(" ", "");
        if (valor.isEmpty()) {
            return null;
        }
        if (!valor.matches("[0-9]{8}")) {
            throw new ServicioException("El teléfono debe tener 8 dígitos o quedar vacío.");
        }
        return valor;
    }

    public static void ordenPiso(PisoFoliar piso, boolean anteriorRegistrado, String nombreLote)
            throws ServicioException {
        PisoFoliar anterior = piso.anterior();
        if (anterior != null && !anteriorRegistrado) {
            throw new ServicioException("No se puede cortar " + piso.getTexto() + " en " + nombreLote
                    + ": falta el " + anterior.getTexto() + " en esta campaña.");
        }
    }

    public static void capacidad(CasaCura casa, int cujesEnLista, int cujesNuevos) throws ServicioException {
        int libres = casa.getCapacidad() - casa.getCujesOcupados() - cujesEnLista;
        if (cujesNuevos > libres) {
            throw new ServicioException("Sin capacidad en " + casa.getNombre() + ": quedan "
                    + Math.max(libres, 0) + " cujes libres y se necesitan " + cujesNuevos + ".");
        }
    }

    public static String limpiar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
    }

    private static String primeraMayuscula(String texto) {
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
