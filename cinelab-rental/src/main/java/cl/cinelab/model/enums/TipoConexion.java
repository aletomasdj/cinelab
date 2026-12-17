package cl.cinelab.model.enums;

public enum TipoConexion {
    XLR("XLR"),
    USB_C("USB-C"),
    INALAMBRICO("Inalambrico");

    private final String etiqueta;

    TipoConexion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoConexion desdeEtiqueta(String etiqueta) {
        for (TipoConexion t : values()) {
            if (t.etiqueta.equals(etiqueta)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de conexion desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
