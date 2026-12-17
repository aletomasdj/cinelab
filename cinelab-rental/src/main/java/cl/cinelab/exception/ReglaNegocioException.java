package cl.cinelab.exception;

/** Se intenta una operacion que viola una regla de negocio (limite por cliente, transicion de estado, etc.). */
public class ReglaNegocioException extends CineLabException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
