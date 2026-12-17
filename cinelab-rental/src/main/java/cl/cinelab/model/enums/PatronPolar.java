package cl.cinelab.model.enums;

public enum PatronPolar {
    CARDIOIDE("Cardioide"),
    OMNIDIRECCIONAL("Omnidireccional"),
    SHOTGUN("Shotgun");

    private final String etiqueta;

    PatronPolar(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static PatronPolar desdeEtiqueta(String etiqueta) {
        for (PatronPolar p : values()) {
            if (p.etiqueta.equals(etiqueta)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Patron polar desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
