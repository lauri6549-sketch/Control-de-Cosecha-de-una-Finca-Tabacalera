package datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.Pago;

public class PagoDAO {
    public List<Pago> listarPendientes() throws SQLException {
        String sql = "SELECT p.cod_rec, r.nombre, p.fecha, p.anio, p.total_cujes, ca.precio_cuje, p.aprobado "
                   + "FROM pago p "
                   + "JOIN recolector r ON r.cod_rec = p.cod_rec "
                   + "JOIN campana ca   ON ca.anio   = p.anio "
                   + "WHERE NOT p.aprobado "
                   + "ORDER BY p.fecha, p.cod_rec";
        List<Pago> pagos = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pagos.add(new Pago(
                        rs.getString("cod_rec"),
                        rs.getString("nombre"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getInt("anio"),
                        rs.getInt("total_cujes"),
                        rs.getDouble("precio_cuje"),
                        rs.getBoolean("aprobado")));
            }
        }
        return pagos;
    }

    public boolean estaAprobado(String codRec, LocalDate fecha) throws SQLException {
        return Consultas.contar("SELECT COUNT(*) FROM pago WHERE cod_rec = ? AND fecha = ? AND aprobado",
                codRec, fecha) > 0;
    }

    public boolean aprobar(String codRec, LocalDate fecha, int idVeguero) throws SQLException {
        String sql = "UPDATE pago SET aprobado = true, id_usuario = ? "
                   + "WHERE cod_rec = ? AND fecha = ? AND aprobado = false";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeguero);
            ps.setString(2, codRec);
            ps.setDate(3, Date.valueOf(fecha));
            return ps.executeUpdate() == 1;
        }
    }
}
