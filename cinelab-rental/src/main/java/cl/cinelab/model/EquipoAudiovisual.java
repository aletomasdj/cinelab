package cl.cinelab.model;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.TipoEquipo;
import cl.cinelab.util.Validador;

/** Clase abstracta base de todo equipo arrendable (C1). El codigo es unico y no editable (C5). */
public abstract class EquipoAudiovisual implements VerificableTecnico {

    public static final int DIAS_MIN = 1;
    public static final int DIAS_MAX = 30;
    public static final int VALOR_MIN = 5000;
    public static final int VALOR_MAX = 250000;

    private final String codigoEquipo;
    private final TipoEquipo tipo;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private int valorBaseDiario;
    private EstadoEquipo estado;
    private ClienteProductora cliente;

    protected EquipoAudiovisual(TipoEquipo tipo, String codigoEquipo, String marca, String modelo,
                                int diasArriendo, int valorBaseDiario, EstadoEquipo estado,
                                ClienteProductora cliente) throws ValidacionException {
        this.tipo = tipo;
        this.codigoEquipo = Validador.validarCodigo(codigoEquipo, tipo);
        setMarca(marca);
        setModelo(modelo);
        setDiasArriendo(diasArriendo);
        setValorBaseDiario(valorBaseDiario);
        setEstado(estado);
        setCliente(cliente);
    }

    /** Polimorfismo (C2): cada subclase calcula su costo total de arriendo. */
    public abstract int calcularCostoArriendo();

    /** Costo base comun: valor diario x dias de arriendo. */
    protected int calcularCostoBase() {
        return valorBaseDiario * diasArriendo;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public TipoEquipo getTipo() {
        return tipo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws ValidacionException {
        this.marca = Validador.validarTextoObligatorio(marca, "Marca", 50);
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws ValidacionException {
        this.modelo = Validador.validarTextoObligatorio(modelo, "Modelo", 50);
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) throws ValidacionException {
        this.diasArriendo = Validador.validarRango(diasArriendo, DIAS_MIN, DIAS_MAX, "Dias de arriendo");
    }

    public int getValorBaseDiario() {
        return valorBaseDiario;
    }

    public void setValorBaseDiario(int valorBaseDiario) throws ValidacionException {
        this.valorBaseDiario = Validador.validarRango(valorBaseDiario, VALOR_MIN, VALOR_MAX, "Valor base diario");
    }

    public EstadoEquipo getEstado() {
        return estado;
    }

    public void setEstado(EstadoEquipo estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado para el equipo.");
        }
        this.estado = estado;
    }

    public ClienteProductora getCliente() {
        return cliente;
    }

    public void setCliente(ClienteProductora cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe seleccionar el cliente asociado al equipo.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigoEquipo + " - " + marca + " " + modelo;
    }
}
