package cl.cinelab.model.enums;

public enum ResolucionGrabacion {
    R1080P("1080p"),
    R4K("4K"),
    R6K("6K"),
    R8K("8K");

    private final String etiqueta;

    ResolucionGrabacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** true para 6K y 8K (llevan recargo en el costo de arriendo). */
    public boolean esAltaResolucion() {
        return this == R6K || this == R8K;
    }

    public static ResolucionGrabacion desdeEtiqueta(String etiqueta) {
        for (ResolucionGrabacion r : values()) {
            if (r.etiqueta.equals(etiqueta)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Resolucion desconocida: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
