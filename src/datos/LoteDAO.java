package datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.Lote;
import modelo.TipoCultivo;

public class LoteDAO {
    public List<Lote> listar() throws SQLException {
        String sql = "SELECT cod_lote, nombre, area, variedad, fecha_trasplante, tipo_cultivo "
                   + "FROM lote ORDER BY cod_lote";
        List<Lote> lotes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lotes.add(new Lote(
                        rs.getString("cod_lote"),
                        rs.getString("nombre"),
                        rs.getDouble("area"),
                        rs.getString("variedad"),
                        rs.getDate("fecha_trasplante").toLocalDate(),
                        TipoCultivo.desdeTexto(rs.getString("tipo_cultivo"))));
            }
        }
        return lotes;
    }

    public Lote buscar(String codLote) throws SQLException {
        String sql = "SELECT cod_lote, nombre, area, variedad, fecha_trasplante, tipo_cultivo "
                   + "FROM lote WHERE cod_lote = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codLote);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Lote(
                        rs.getString("cod_lote"),
                        rs.getString("nombre"),
                        rs.getDouble("area"),
                        rs.getString("variedad"),
                        rs.getDate("fecha_trasplante").toLocalDate(),
                        TipoCultivo.desdeTexto(rs.getString("tipo_cultivo")));
            }
        }
    }

    public void insertar(Lote lote) throws SQLException {
        String sql = "INSERT INTO lote (cod_lote, nombre, area, variedad, fecha_trasplante, tipo_cultivo) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, lote.getCodLote());
            ps.setString(2, lote.getNombre());
            ps.setDouble(3, lote.getArea());
            ps.setString(4, lote.getVariedad());
            ps.setDate(5, Date.valueOf(lote.getFechaTrasplante()));
            ps.setString(6, lote.getTipoCultivo().getTexto());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Lote lote) throws SQLException {
        String sql = "UPDATE lote SET nombre = ?, area = ?, variedad = ?, fecha_trasplante = ?, tipo_cultivo = ? "
                   + "WHERE cod_lote = ?";
        return Consultas.actualizar(sql, lote.getNombre(), lote.getArea(), lote.getVariedad(),
                lote.getFechaTrasplante(), lote.getTipoCultivo().getTexto(), lote.getCodLote()) == 1;
    }

    public boolean eliminar(String codLote) throws SQLException {
        return Consultas.actualizar("DELETE FROM lote WHERE cod_lote = ?", codLote) == 1;
    }

    public int contarCortes(String codLote) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM corte WHERE cod_lote = ?", codLote);
    }

    public LocalDate primerCorte(String codLote) throws SQLException {
        String sql = "SELECT MIN(fecha) FROM corte WHERE cod_lote = ? "
                   + "AND anio = (SELECT MAX(anio) FROM corte WHERE cod_lote = ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codLote);
            ps.setString(2, codLote);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Date d = rs.getDate(1);
                return d == null ? null : d.toLocalDate();
            }
        }
    }
}
