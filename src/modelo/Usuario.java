package modelo;

public class Usuario {
    private final int idUsuario;
    private final String nombreUsuario;
    private final String contrasenaHash;
    private final Rol rol;
    private final String nombre;

    public Usuario(int idUsuario, String nombreUsuario, String contrasenaHash, Rol rol, String nombre) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasenaHash = contrasenaHash;
        this.rol = rol;
        this.nombre = nombre;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public Rol getRol() {
        return rol;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esVeguero() {
        return rol == Rol.VEGUERO;
    }

    public boolean esCapataz() {
        return rol == Rol.CAPATAZ;
    }
}
