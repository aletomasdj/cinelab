package cl.cinelab.model;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.PatronPolar;
import cl.cinelab.model.enums.TipoConexion;
import cl.cinelab.model.enums.TipoEquipo;

public class MicrofonoProfesional extends EquipoAudiovisual {

    private static final int RECARGO_INALAMBRICO = 6000;
    private static final int RECARGO_XLR = 2500;

    private PatronPolar patronPolar;
    private TipoConexion tipoConexion;

    public MicrofonoProfesional(String codigoEquipo, String marca, String modelo, int diasArriendo,
                                int valorBaseDiario, EstadoEquipo estado, ClienteProductora cliente,
                                PatronPolar patronPolar, TipoConexion tipoConexion) throws ValidacionException {
        super(TipoEquipo.MICROFONO, codigoEquipo, marca, modelo, diasArriendo, valorBaseDiario, estado, cliente);
        setPatronPolar(patronPolar);
        setTipoConexion(tipoConexion);
    }

    @Override
    public int calcularCostoArriendo() {
        int costo = calcularCostoBase();
        switch (tipoConexion) {
            case INALAMBRICO -> costo += RECARGO_INALAMBRICO;
            case XLR -> costo += RECARGO_XLR;
            case USB_C -> { /* sin recargo */ }
        }
        return costo;
    }

    @Override
    public String generarFichaVerificacion() {
        return "FICHA TECNICA - MICROFONO PROFESIONAL\n"
                + "Codigo: " + getCodigoEquipo() + "\n"
                + "Equipo: " + getMarca() + " " + getModelo() + "\n"
                + "Patron polar: " + patronPolar + "\n"
                + "Conexion: " + tipoConexion + "\n"
                + "Verificar: capsula, cable/receptor, bateria y espuma antiviento.\n"
                + "Requiere revision tecnica: " + (requiereRevisionTecnica() ? "SI" : "No");
    }

    @Override
    public boolean requiereRevisionTecnica() {
        return tipoConexion == TipoConexion.INALAMBRICO;
    }

    public PatronPolar getPatronPolar() {
        return patronPolar;
    }

    public void setPatronPolar(PatronPolar patronPolar) throws ValidacionException {
        if (patronPolar == null) {
            throw new ValidacionException("Debe seleccionar el patron polar del microfono.");
        }
        this.patronPolar = patronPolar;
    }

    public TipoConexion getTipoConexion() {
        return tipoConexion;
    }

    public void setTipoConexion(TipoConexion tipoConexion) throws ValidacionException {
        if (tipoConexion == null) {
            throw new ValidacionException("Debe seleccionar el tipo de conexion del microfono.");
        }
        this.tipoConexion = tipoConexion;
    }
}
