package cl.cinelab.exception;

/** Excepcion base (verificada) de la aplicacion CineLab Rental. */
public class CineLabException extends Exception {

    public CineLabException(String mensaje) {
        super(mensaje);
    }

    public CineLabException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
