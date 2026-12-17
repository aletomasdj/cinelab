package cl.cinelab.exception;

/** El codigo de equipo ya existe en el inventario (C5: irrepetible). */
public class CodigoDuplicadoException extends ReglaNegocioException {

    public CodigoDuplicadoException(String codigo) {
        super("El codigo '" + codigo + "' ya esta registrado. Ingrese un codigo distinto (por ejemplo, cambie el correlativo).");
    }
}
