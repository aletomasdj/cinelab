package cl.cinelab.exception;

/** Error al acceder a la base de datos (conexion, SQL o filas afectadas inesperadas). */
public class PersistenciaException extends CineLabException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
