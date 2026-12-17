package cl.cinelab.model.enums;

/** Estados ordenados del equipo (C6): Disponible -> Reservado -> En Arriendo -> En Revision -> Devuelto. */
public enum EstadoEquipo {
    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    EN_ARRIENDO("En Arriendo"),
    EN_REVISION("En Revision"),
    DEVUELTO("Devuelto");

    private final String etiqueta;

    EstadoEquipo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esFinal() {
        return this == DEVUELTO;
    }

    /** @return el siguiente estado del flujo, o null si ya es el estado final. */
    public EstadoEquipo siguiente() {
        return esFinal() ? null : values()[ordinal() + 1];
    }

    public static EstadoEquipo desdeEtiqueta(String etiqueta) {
        for (EstadoEquipo e : values()) {
            if (e.etiqueta.equals(etiqueta)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
