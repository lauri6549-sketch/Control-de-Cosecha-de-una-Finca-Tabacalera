package datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import estructuras.ListaCortes;
import estructuras.NodoCorte;
import modelo.Corte;
import modelo.PisoFoliar;

public class CorteDAO {
    public boolean existePiso(String codLote, PisoFoliar piso, int anio) throws SQLException {
        String sql = "SELECT 1 FROM corte WHERE cod_lote = ? AND piso_foliar = ? AND anio = ? LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codLote);
            ps.setString(2, piso.getTexto());
            ps.setInt(3, anio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int mayorNumCorte() throws SQLException {
        String sql = "SELECT COALESCE(MAX(num_corte), 0) FROM corte";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void guardarJornada(ListaCortes lista) throws SQLException {
        String sqlCorte = "INSERT INTO corte (num_corte, fecha, piso_foliar, cantidad_hojas, anio, "
                        + "cod_casa, cod_lote, id_usuario, cod_rec) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlCasa = "UPDATE casa_cura SET cujes_ocupados = cujes_ocupados + ? WHERE cod_casa = ?";

        String sqlPago = "INSERT INTO pago (cod_rec, fecha, anio, total_cujes, aprobado, id_usuario) "
                       + "VALUES (?, ?, ?, ?, false, NULL) "
                       + "ON CONFLICT (cod_rec, fecha) DO UPDATE "
                       + "SET total_cujes = pago.total_cujes + EXCLUDED.total_cujes "
                       + "WHERE pago.aprobado = false";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement psCorte = con.prepareStatement(sqlCorte);
                 PreparedStatement psCasa = con.prepareStatement(sqlCasa);
                 PreparedStatement psPago = con.prepareStatement(sqlPago)) {
                NodoCorte actual = lista.getCabeza();
                while (actual != null) {
                    Corte c = actual.getDato();
                    psCorte.setInt(1, c.getNumCorte());
                    psCorte.setDate(2, Date.valueOf(c.getFecha()));
                    psCorte.setString(3, c.getPiso().getTexto());
                    psCorte.setInt(4, c.getCantidadHojas());
                    psCorte.setInt(5, c.getAnio());
                    psCorte.setString(6, c.getCodCasa());
                    psCorte.setString(7, c.getCodLote());
                    psCorte.setInt(8, c.getIdUsuario());
                    psCorte.setString(9, c.getCodRec());
                    psCorte.addBatch();

                    psCasa.setInt(1, c.getCantidadCujes());
                    psCasa.setString(2, c.getCodCasa());
                    psCasa.addBatch();

                    actual = actual.getSiguiente();
                }

                psCorte.executeBatch();

                psCasa.executeBatch();

                Corte primero = lista.getCabeza().getDato();
                String[] recolectores = lista.recolectoresDistintos();
                for (String codRec : recolectores) {
                    psPago.setString(1, codRec);
                    psPago.setDate(2, Date.valueOf(primero.getFecha()));
                    psPago.setInt(3, primero.getAnio());
                    psPago.setInt(4, lista.cujesRecolector(codRec));
                    psPago.addBatch();
                }
                int[] filas = psPago.executeBatch();

                for (int i = 0; i < filas.length; i++) {
                    if (filas[i] == 0) {
                        throw new SQLException("el pago de " + recolectores[i] + " del día ya fue aprobado "
                                + "por el veguero y no se le pueden sumar más cujes");
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
