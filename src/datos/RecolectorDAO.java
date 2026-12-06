package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.Recolector;

public class RecolectorDAO {
    public List<Recolector> listar() throws SQLException {
        String sql = "SELECT cod_rec, nombre, ci, telefono FROM recolector ORDER BY cod_rec";
        List<Recolector> recolectores = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                recolectores.add(new Recolector(
                        rs.getString("cod_rec"),
                        rs.getString("nombre"),
                        rs.getString("ci"),
                        rs.getString("telefono")));
            }
        }
        return recolectores;
    }

    public Recolector buscar(String codRec) throws SQLException {
        String sql = "SELECT cod_rec, nombre, ci, telefono FROM recolector WHERE cod_rec = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codRec);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? new Recolector(rs.getString("cod_rec"), rs.getString("nombre"),
                                         rs.getString("ci"), rs.getString("telefono"))
                        : null;
            }
        }
    }

    public void insertar(Recolector r) throws SQLException {
        String sql = "INSERT INTO recolector (cod_rec, nombre, ci, telefono) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getCodRec());
            ps.setString(2, r.getNombre());
            ps.setString(3, r.getCi());
            ps.setString(4, r.getTelefono());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Recolector r) throws SQLException {
        String sql = "UPDATE recolector SET nombre = ?, ci = ?, telefono = ? WHERE cod_rec = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getNombre());
            ps.setString(2, r.getCi());
            ps.setString(3, r.getTelefono());
            ps.setString(4, r.getCodRec());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(String codRec) throws SQLException {
        return Consultas.actualizar("DELETE FROM recolector WHERE cod_rec = ?", codRec) == 1;
    }

    public int contarCortes(String codRec) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM corte WHERE cod_rec = ?", codRec);
    }

    public int contarPagos(String codRec) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM pago WHERE cod_rec = ?", codRec);
    }
}
