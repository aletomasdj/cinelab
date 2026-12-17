package cl.cinelab.exception;

/** Un dato ingresado no cumple formato, obligatoriedad o rango (C7). */
public class ValidacionException extends CineLabException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
