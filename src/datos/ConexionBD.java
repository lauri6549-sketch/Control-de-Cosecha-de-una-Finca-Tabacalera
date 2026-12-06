package datos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String ARCHIVO = "config/bd.config";

    private ConexionBD() {
    }

    public static Connection obtener() throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/finca";
        String usuario = "postgres";
        String clave = "";

        File archivo = buscarArchivo();
        if (archivo == null) {
            throw new SQLException("No se encontró el archivo de configuración " + ARCHIVO
                    + ". Abra en VS Code la carpeta FincaTabacalera (la que contiene src, lib y config).");
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                linea = linea.replace("﻿", "").trim();
                int igual = linea.indexOf('=');
                if (linea.isEmpty() || linea.startsWith("#") || igual < 0) {
                    continue;
                }
                String nombre = linea.substring(0, igual).trim().toLowerCase();
                String valor = quitarComillas(linea.substring(igual + 1).trim());
                switch (nombre) {
                    case "url" -> url = valor;
                    case "usuario" -> usuario = valor;
                    case "clave" -> clave = valor;
                    default -> {   }
                }
            }
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el archivo de configuración " + archivo.getAbsolutePath(), e);
        }

        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            String detalle = "Archivo leído: " + archivo.getAbsolutePath() + "\nURL: " + url + "\nUsuario: " + usuario
                    + (clave.equals("CAMBIAR_AQUI") ? "\nLa clave sigue siendo CAMBIAR_AQUI: escriba la suya." : "");
            throw new SQLException(e.getMessage() + "\n\n" + detalle, e.getSQLState(), e);
        }
    }

    private static File buscarArchivo() {
        File encontrado = buscarHaciaArriba(new File("").getAbsoluteFile());
        if (encontrado != null) {
            return encontrado;
        }

        File hijo = new File(new File("FincaTabacalera"), ARCHIVO);
        if (hijo.isFile()) {
            return hijo;
        }
        try {
            File clases = new File(ConexionBD.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return buscarHaciaArriba(clases);
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            return null;
        }
    }

    private static File buscarHaciaArriba(File carpeta) {
        for (File actual = carpeta; actual != null; actual = actual.getParentFile()) {
            File candidato = new File(actual, ARCHIVO);
            if (candidato.isFile()) {
                return candidato;
            }
        }
        return null;
    }

    private static String quitarComillas(String valor) {
        if (valor.length() >= 2
                && ((valor.startsWith("\"") && valor.endsWith("\"")) || (valor.startsWith("'") && valor.endsWith("'")))) {
            return valor.substring(1, valor.length() - 1);
        }
        return valor;
    }
}
