package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.CasaCura;

public class CasaCuraDAO {
    public List<CasaCura> listar() throws SQLException {
        String sql = "SELECT cod_casa, nombre, capacidad, cujes_ocupados FROM casa_cura ORDER BY cod_casa";
        List<CasaCura> casas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                casas.add(leer(rs));
            }
        }
        return casas;
    }

    public CasaCura buscar(String codCasa) throws SQLException {
        String sql = "SELECT cod_casa, nombre, capacidad, cujes_ocupados FROM casa_cura WHERE cod_casa = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codCasa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    public void insertar(CasaCura casa) throws SQLException {
        String sql = "INSERT INTO casa_cura (cod_casa, nombre, capacidad, cujes_ocupados) VALUES (?, ?, ?, 0)";
        Consultas.actualizar(sql, casa.getCodCasa(), casa.getNombre(), casa.getCapacidad());
    }

    public boolean actualizar(String codCasa, String nombre, int capacidad) throws SQLException {
        String sql = "UPDATE casa_cura SET nombre = ?, capacidad = ? WHERE cod_casa = ? AND cujes_ocupados <= ?";
        return Consultas.actualizar(sql, nombre, capacidad, codCasa, capacidad) == 1;
    }

    public boolean liberarCujes(String codCasa, int cujes) throws SQLException {
        String sql = "UPDATE casa_cura SET cujes_ocupados = cujes_ocupados - ? "
                   + "WHERE cod_casa = ? AND cujes_ocupados >= ?";
        return Consultas.actualizar(sql, cujes, codCasa, cujes) == 1;
    }

    public boolean eliminar(String codCasa) throws SQLException {
        return Consultas.actualizar("DELETE FROM casa_cura WHERE cod_casa = ?", codCasa) == 1;
    }

    public int contarCortes(String codCasa) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM corte WHERE cod_casa = ?", codCasa);
    }

    private CasaCura leer(ResultSet rs) throws SQLException {
        return new CasaCura(
                rs.getString("cod_casa"),
                rs.getString("nombre"),
                rs.getInt("capacidad"),
                rs.getInt("cujes_ocupados"));
    }
}
