package cl.cinelab.model;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.TemperaturaColor;
import cl.cinelab.model.enums.TipoEquipo;
import cl.cinelab.util.Validador;

public class PanelIluminacion extends EquipoAudiovisual {

    public static final int WATTS_MIN = 20;
    public static final int WATTS_MAX = 600;
    private static final int UMBRAL_ALTA_POTENCIA = 200;
    private static final int RECARGO_ALTA_POTENCIA = 5000;
    private static final int RECARGO_RGB = 4000;

    private int potenciaWatts;
    private TemperaturaColor temperaturaColor;

    public PanelIluminacion(String codigoEquipo, String marca, String modelo, int diasArriendo,
                            int valorBaseDiario, EstadoEquipo estado, ClienteProductora cliente,
                            int potenciaWatts, TemperaturaColor temperaturaColor) throws ValidacionException {
        super(TipoEquipo.PANEL, codigoEquipo, marca, modelo, diasArriendo, valorBaseDiario, estado, cliente);
        setPotenciaWatts(potenciaWatts);
        setTemperaturaColor(temperaturaColor);
    }

    @Override
    public int calcularCostoArriendo() {
        int costo = calcularCostoBase();
        if (potenciaWatts > UMBRAL_ALTA_POTENCIA) {
            costo += RECARGO_ALTA_POTENCIA;
        }
        if (temperaturaColor == TemperaturaColor.RGB) {
            costo += RECARGO_RGB;
        }
        return costo;
    }

    @Override
    public String generarFichaVerificacion() {
        return "FICHA TECNICA - PANEL DE ILUMINACION\n"
                + "Codigo: " + getCodigoEquipo() + "\n"
                + "Equipo: " + getMarca() + " " + getModelo() + "\n"
                + "Potencia: " + potenciaWatts + " W\n"
                + "Temperatura de color: " + temperaturaColor + "\n"
                + "Verificar: LEDs, ventilacion, fuente de poder y soporte.\n"
                + "Requiere revision tecnica: " + (requiereRevisionTecnica() ? "SI" : "No");
    }

    @Override
    public boolean requiereRevisionTecnica() {
        return potenciaWatts > UMBRAL_ALTA_POTENCIA;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) throws ValidacionException {
        this.potenciaWatts = Validador.validarRango(potenciaWatts, WATTS_MIN, WATTS_MAX, "Potencia (watts)");
    }

    public TemperaturaColor getTemperaturaColor() {
        return temperaturaColor;
    }

    public void setTemperaturaColor(TemperaturaColor temperaturaColor) throws ValidacionException {
        if (temperaturaColor == null) {
            throw new ValidacionException("Debe seleccionar la temperatura de color del panel.");
        }
        this.temperaturaColor = temperaturaColor;
    }
}
