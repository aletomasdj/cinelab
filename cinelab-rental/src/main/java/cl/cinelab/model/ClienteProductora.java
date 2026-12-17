package cl.cinelab.model;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.util.Validador;

/** Cliente/productora que arrienda equipos (C4). Un cliente tiene N equipos. */
public class ClienteProductora {

    private int idCliente;
    private String rutCliente;
    private String nombreRazonSocial;
    private String telefonoContacto;

    /** Cliente nuevo (aun sin id asignado por la BD). */
    public ClienteProductora(String rutCliente, String nombreRazonSocial, String telefonoContacto)
            throws ValidacionException {
        this(0, rutCliente, nombreRazonSocial, telefonoContacto);
    }

    /** Cliente existente en la BD. */
    public ClienteProductora(int idCliente, String rutCliente, String nombreRazonSocial, String telefonoContacto)
            throws ValidacionException {
        this.idCliente = idCliente;
        setRutCliente(rutCliente);
        setNombreRazonSocial(nombreRazonSocial);
        setTelefonoContacto(telefonoContacto);
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) throws ValidacionException {
        this.rutCliente = Validador.validarRut(rutCliente);
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public void setNombreRazonSocial(String nombreRazonSocial) throws ValidacionException {
        this.nombreRazonSocial = Validador.validarTextoObligatorio(nombreRazonSocial, "Nombre / razon social", 100);
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) throws ValidacionException {
        this.telefonoContacto = Validador.validarTelefono(telefonoContacto);
    }

    @Override
    public String toString() {
        return nombreRazonSocial + " (" + rutCliente + ")";
    }
}
