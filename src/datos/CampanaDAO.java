package datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.Campana;

public class CampanaDAO {
    public List<Campana> listar() throws SQLException {
        String sql = "SELECT anio, fecha_inicio, fecha_fin, precio_cuje FROM campana ORDER BY anio DESC";
        List<Campana> campanas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                campanas.add(leer(rs));
            }
        }
        return campanas;
    }

    public Campana buscarPorFecha(LocalDate fecha) throws SQLException {
        String sql = "SELECT anio, fecha_inicio, fecha_fin, precio_cuje FROM campana "
                   + "WHERE ? BETWEEN fecha_inicio AND fecha_fin";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    public boolean seSolapa(LocalDate inicio, LocalDate fin) throws SQLException {
        String sql = "SELECT 1 FROM campana WHERE fecha_inicio <= ? AND fecha_fin >= ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fin));
            ps.setDate(2, Date.valueOf(inicio));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insertar(Campana c) throws SQLException {
        String sql = "INSERT INTO campana (anio, fecha_inicio, fecha_fin, precio_cuje) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getAnio());
            ps.setDate(2, Date.valueOf(c.getFechaInicio()));
            ps.setDate(3, Date.valueOf(c.getFechaFin()));
            ps.setDouble(4, c.getPrecioCuje());
            ps.executeUpdate();
        }
    }

    public boolean seSolapaConOtra(int anio, LocalDate inicio, LocalDate fin) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM campana WHERE anio <> ? AND fecha_inicio <= ? AND fecha_fin >= ?",
                anio, fin, inicio) > 0;
    }

    public boolean actualizar(Campana c) throws SQLException {
        String sql = "UPDATE campana SET fecha_inicio = ?, fecha_fin = ?, precio_cuje = ? WHERE anio = ?";
        return Consultas.actualizar(sql, c.getFechaInicio(), c.getFechaFin(), c.getPrecioCuje(), c.getAnio()) == 1;
    }

    public boolean eliminar(int anio) throws SQLException {
        return Consultas.actualizar("DELETE FROM campana WHERE anio = ?", anio) == 1;
    }

    public int contarCortes(int anio) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM corte WHERE anio = ?", anio);
    }

    public int contarPagos(int anio) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM pago WHERE anio = ?", anio);
    }

    public int contarPagosAprobados(int anio) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM pago WHERE anio = ? AND aprobado", anio);
    }

    public int contarCortesFuera(int anio, LocalDate inicio, LocalDate fin) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM corte WHERE anio = ? AND (fecha < ? OR fecha > ?)",
                anio, inicio, fin);
    }

    private Campana leer(ResultSet rs) throws SQLException {
        return new Campana(
                rs.getInt("anio"),
                rs.getDate("fecha_inicio").toLocalDate(),
                rs.getDate("fecha_fin").toLocalDate(),
                rs.getDouble("precio_cuje"));
    }
}
