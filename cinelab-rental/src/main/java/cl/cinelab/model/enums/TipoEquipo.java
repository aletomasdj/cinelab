package cl.cinelab.model.enums;

import java.util.regex.Pattern;

/** Tipo de equipo. Define el prefijo del codigo (C5): EQ-CAM-, EQ-MIC-, EQ-ILU-. */
public enum TipoEquipo {
    CAMARA("Camara de cine", "CAM"),
    MICROFONO("Microfono profesional", "MIC"),
    PANEL("Panel de iluminacion", "ILU");

    private final String etiqueta;
    private final String sigla;

    TipoEquipo(String etiqueta, String sigla) {
        this.etiqueta = etiqueta;
        this.sigla = sigla;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPrefijoCodigo() {
        return "EQ-" + sigla + "-";
    }

    public Pattern getPatronCodigo() {
        return Pattern.compile("^EQ-" + sigla + "-\\d{3}$");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
