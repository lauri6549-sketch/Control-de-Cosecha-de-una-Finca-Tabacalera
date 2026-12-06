package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Rol;
import modelo.Usuario;

public class UsuarioDAO {
    public Usuario buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT id_usuario, nombre_usuario, contrasena_hash, rol, nombre "
                   + "FROM usuario WHERE nombre_usuario = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_usuario"),
                        rs.getString("contrasena_hash"),
                        Rol.desdeTexto(rs.getString("rol")),
                        rs.getString("nombre"));
            }
        }
    }
}
