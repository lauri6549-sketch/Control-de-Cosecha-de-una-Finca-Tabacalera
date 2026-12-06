package servicio;

public class SinCambiosException extends ServicioException {
    private static final long serialVersionUID = 1L;

    public SinCambiosException() {
        super("No se ha modificado ningún dato.");
    }
}
