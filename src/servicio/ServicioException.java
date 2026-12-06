package servicio;

import java.sql.SQLException;

public class ServicioException extends Exception {
    private static final long serialVersionUID = 1L;

    public ServicioException(String mensaje) {
        super(mensaje);
    }

    public ServicioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public static ServicioException desdeSQL(SQLException e, String accion) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        String mensaje;
        if (estado.equals("23505")) {
            mensaje = "No se pudo " + accion + ": ese dato ya existe.";
        } else if (estado.equals("23514")) {
            mensaje = "No se pudo " + accion + ": los datos no cumplen las reglas.";
        } else if (estado.equals("23503")) {
            mensaje = "No se pudo " + accion + ": un dato relacionado no existe.";
        } else if (estado.equals("28P01")) {
            mensaje = "La contraseña de PostgreSQL es incorrecta. Revise la línea clave= del archivo config/bd.config "
                    + "(sin espacios de más) y guárdelo." + detalleConexion(e);
        } else if (estado.equals("3D000")) {
            mensaje = "La base de datos no existe. Créela en pgAdmin y revise config/bd.config." + detalleConexion(e);
        } else if (estado.startsWith("08")) {
            mensaje = "No se pudo conectar con PostgreSQL. Compruebe que el servidor esté encendido "
                    + "y que el puerto de la URL sea el de su instalación (5432 o 5433)." + detalleConexion(e);
        } else if (e.getMessage() != null && e.getMessage().contains("config/bd.config")) {
            mensaje = e.getMessage();
        } else {
            mensaje = "No se pudo " + accion + " por un error de la base de datos: " + e.getMessage();
        }
        return new ServicioException(mensaje, e);
    }

    private static String detalleConexion(SQLException e) {
        String m = e.getMessage();
        int i = m == null ? -1 : m.indexOf("Archivo leído:");
        return i < 0 ? "" : "\n\n" + m.substring(i);
    }
}
