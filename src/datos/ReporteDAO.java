package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {
    public List<Object[]> rendimientoLotes(int anio) throws SQLException {
        String sql = "SELECT l.cod_lote, l.nombre, l.area, "
                   + "       COUNT(c.num_corte) AS cortes, "
                   + "       COALESCE(SUM(c.cantidad_hojas), 0) AS total_hojas, "
                   + "       COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0)::integer AS total_cujes, "
                   + "       ROUND(COALESCE(SUM(c.cantidad_hojas), 0) / l.area, 2) AS hojas_por_ha "
                   + "FROM lote l "

                   + "LEFT JOIN corte c ON c.cod_lote = l.cod_lote AND c.anio = ? "
                   + "GROUP BY l.cod_lote, l.nombre, l.area "
                   + "ORDER BY total_hojas DESC";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, anio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[] {
                        rs.getString("cod_lote"),
                        rs.getString("nombre"),
                        rs.getDouble("area"),
                        rs.getInt("cortes"),
                        rs.getInt("total_hojas"),
                        rs.getInt("total_cujes"),
                        rs.getDouble("hojas_por_ha")
                    });
                }
            }
        }
        return filas;
    }

    public List<Object[]> rendimientoPorCampana() throws SQLException {
        String sql = "SELECT l.cod_lote, l.nombre, c.anio, "
                   + "       SUM(c.cantidad_hojas) AS total_hojas, "
                   + "       SUM(CEIL(c.cantidad_hojas / 100.0))::integer AS total_cujes, "
                   + "       ROUND(SUM(c.cantidad_hojas) / l.area, 2) AS hojas_por_ha "
                   + "FROM corte c "
                   + "JOIN lote l ON l.cod_lote = c.cod_lote "
                   + "GROUP BY l.cod_lote, l.nombre, l.area, c.anio "
                   + "ORDER BY l.cod_lote, c.anio";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[] {
                    rs.getString("cod_lote"),
                    rs.getString("nombre"),
                    rs.getInt("anio"),
                    rs.getInt("total_hojas"),
                    rs.getInt("total_cujes"),
                    rs.getDouble("hojas_por_ha")
                });
            }
        }
        return filas;
    }
}
