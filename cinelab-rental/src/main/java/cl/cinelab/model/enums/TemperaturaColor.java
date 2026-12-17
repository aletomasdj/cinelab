package cl.cinelab.model.enums;

public enum TemperaturaColor {
    BICOLOR("Bicolor"),
    LUZ_DIA("Luz Dia"),
    RGB("RGB");

    private final String etiqueta;

    TemperaturaColor(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TemperaturaColor desdeEtiqueta(String etiqueta) {
        for (TemperaturaColor t : values()) {
            if (t.etiqueta.equals(etiqueta)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Temperatura de color desconocida: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
