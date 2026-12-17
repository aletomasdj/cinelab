package cl.cinelab.model;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.ResolucionGrabacion;
import cl.cinelab.model.enums.TipoEquipo;

public class CamaraCine extends EquipoAudiovisual {

    private static final int RECARGO_ALTA_RESOLUCION = 15000;
    private static final int RECARGO_LENTE_KIT = 8000;

    private ResolucionGrabacion resolucionGrabacion;
    private boolean incluyeLenteKit;

    public CamaraCine(String codigoEquipo, String marca, String modelo, int diasArriendo, int valorBaseDiario,
                      EstadoEquipo estado, ClienteProductora cliente,
                      ResolucionGrabacion resolucionGrabacion, boolean incluyeLenteKit) throws ValidacionException {
        super(TipoEquipo.CAMARA, codigoEquipo, marca, modelo, diasArriendo, valorBaseDiario, estado, cliente);
        setResolucionGrabacion(resolucionGrabacion);
        this.incluyeLenteKit = incluyeLenteKit;
    }

    @Override
    public int calcularCostoArriendo() {
        int costo = calcularCostoBase();
        if (resolucionGrabacion.esAltaResolucion()) {
            costo += RECARGO_ALTA_RESOLUCION;
        }
        if (incluyeLenteKit) {
            costo += RECARGO_LENTE_KIT;
        }
        return costo;
    }

    @Override
    public String generarFichaVerificacion() {
        return "FICHA TECNICA - CAMARA DE CINE\n"
                + "Codigo: " + getCodigoEquipo() + "\n"
                + "Equipo: " + getMarca() + " " + getModelo() + "\n"
                + "Resolucion: " + resolucionGrabacion + "\n"
                + "Kit de lentes: " + (incluyeLenteKit ? "Si (verificar enfoque y limpieza)" : "No") + "\n"
                + "Verificar: sensor, bateria, tarjetas de memoria y monturas.\n"
                + "Requiere revision tecnica: " + (requiereRevisionTecnica() ? "SI" : "No");
    }

    @Override
    public boolean requiereRevisionTecnica() {
        return resolucionGrabacion.esAltaResolucion() || incluyeLenteKit;
    }

    public ResolucionGrabacion getResolucionGrabacion() {
        return resolucionGrabacion;
    }

    public void setResolucionGrabacion(ResolucionGrabacion resolucionGrabacion) throws ValidacionException {
        if (resolucionGrabacion == null) {
            throw new ValidacionException("Debe seleccionar la resolucion de grabacion de la camara.");
        }
        this.resolucionGrabacion = resolucionGrabacion;
    }

    public boolean isIncluyeLenteKit() {
        return incluyeLenteKit;
    }

    public void setIncluyeLenteKit(boolean incluyeLenteKit) {
        this.incluyeLenteKit = incluyeLenteKit;
    }
}
