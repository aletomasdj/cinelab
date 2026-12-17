package cl.cinelab.repository;

import cl.cinelab.dao.IClienteDAO;
import cl.cinelab.dao.IEquipoDAO;
import cl.cinelab.exception.CineLabException;
import cl.cinelab.exception.CodigoDuplicadoException;
import cl.cinelab.exception.PersistenciaException;
import cl.cinelab.exception.ReglaNegocioException;
import cl.cinelab.model.ClienteProductora;
import cl.cinelab.model.EquipoAudiovisual;
import cl.cinelab.model.enums.EstadoEquipo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Locale;

/**
 * Centraliza las reglas de negocio y la coleccion en memoria del inventario.
 * Los controladores solo hablan con esta clase; ella delega la persistencia en los DAO.
 */
public class InventarioRepository {

    /** Regla de negocio R2 (asumida): maximo de equipos asociados a un mismo cliente. */
    public static final int MAX_EQUIPOS_POR_CLIENTE = 4;

    private final IEquipoDAO equipoDAO;
    private final IClienteDAO clienteDAO;
    private final ObservableList<EquipoAudiovisual> equipos = FXCollections.observableArrayList();

    public InventarioRepository(IEquipoDAO equipoDAO, IClienteDAO clienteDAO) {
        this.equipoDAO = equipoDAO;
        this.clienteDAO = clienteDAO;
    }

    // ------------------------------------------------------------------ lectura

    /** Recarga la coleccion en memoria desde la base de datos. */
    public void cargar() throws PersistenciaException {
        equipos.setAll(equipoDAO.listarTodos());
    }

    public ObservableList<EquipoAudiovisual> getEquipos() {
        return equipos;
    }

    public List<ClienteProductora> listarClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    /** Busqueda en tiempo real por codigo, RUT o nombre del cliente. */
    public List<EquipoAudiovisual> buscar(String texto) {
        return buscar(texto, null);
    }

    /** Sobrecarga (EA1): ademas del texto, filtra por estado (null = todos los estados). */
    public List<EquipoAudiovisual> buscar(String texto, EstadoEquipo estado) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return equipos.stream()
                .filter(e -> estado == null || e.getEstado() == estado)
                .filter(e -> criterio.isEmpty()
                        || e.getCodigoEquipo().toLowerCase(Locale.ROOT).contains(criterio)
                        || e.getCliente().getRutCliente().toLowerCase(Locale.ROOT).contains(criterio)
                        || e.getCliente().getNombreRazonSocial().toLowerCase(Locale.ROOT).contains(criterio))
                .toList();
    }

    public int calcularTotalArriendos(List<EquipoAudiovisual> lista) {
        return lista.stream().mapToInt(EquipoAudiovisual::calcularCostoArriendo).sum();
    }

    // ------------------------------------------------------------------ clientes

    public ClienteProductora registrarCliente(String rut, String nombre, String telefono) throws CineLabException {
        ClienteProductora cliente = new ClienteProductora(rut, nombre, telefono); // valida formato
        if (clienteDAO.existePorRut(cliente.getRutCliente())) {
            throw new ReglaNegocioException("Ya existe un cliente con el RUT " + cliente.getRutCliente()
                    + ". Seleccionelo de la lista en lugar de crearlo de nuevo.");
        }
        clienteDAO.insertar(cliente);
        return cliente;
    }

    // ------------------------------------------------------------------ equipos

    public void agregar(EquipoAudiovisual nuevo) throws CineLabException {
        if (nuevo.getEstado() != EstadoEquipo.DISPONIBLE) {
            throw new ReglaNegocioException("Todo equipo nuevo debe iniciar en estado 'Disponible'.");
        }
        if (equipoDAO.existePorCodigo(nuevo.getCodigoEquipo())) {
            throw new CodigoDuplicadoException(nuevo.getCodigoEquipo());
        }
        validarLimitePorCliente(nuevo.getCliente());
        equipoDAO.insertar(nuevo);
        equipos.add(nuevo);
    }

    /** Actualiza un equipo existente. El codigo no cambia; el estado solo puede avanzar un paso. */
    public void actualizar(EquipoAudiovisual modificado) throws CineLabException {
        EquipoAudiovisual actual = equipoDAO.buscarPorCodigo(modificado.getCodigoEquipo())
                .orElseThrow(() -> new ReglaNegocioException("El equipo " + modificado.getCodigoEquipo()
                        + " ya no existe en la base de datos. Actualice la lista."));
        validarTransicion(actual.getEstado(), modificado.getEstado());
        if (actual.getCliente().getIdCliente() != modificado.getCliente().getIdCliente()) {
            validarLimitePorCliente(modificado.getCliente());
        }
        equipoDAO.actualizar(modificado);
        reemplazarEnLista(modificado);
    }

    /** Avanza el equipo al siguiente estado del flujo (C6). */
    public void avanzarEstado(String codigoEquipo) throws CineLabException {
        EquipoAudiovisual equipo = equipoDAO.buscarPorCodigo(codigoEquipo)
                .orElseThrow(() -> new ReglaNegocioException("El equipo " + codigoEquipo
                        + " ya no existe en la base de datos. Actualice la lista."));
        EstadoEquipo siguiente = equipo.getEstado().siguiente();
        if (siguiente == null) {
            throw new ReglaNegocioException("El equipo " + codigoEquipo + " ya esta 'Devuelto' (estado final) "
                    + "y no puede avanzar mas.");
        }
        equipo.setEstado(siguiente);
        equipoDAO.actualizar(equipo);
        reemplazarEnLista(equipo);
    }

    public void eliminar(String codigoEquipo) throws CineLabException {
        equipoDAO.eliminar(codigoEquipo);
        equipos.removeIf(e -> e.getCodigoEquipo().equals(codigoEquipo));
    }

    // ------------------------------------------------------------------ reglas

    private void validarLimitePorCliente(ClienteProductora cliente) throws CineLabException {
        int actuales = equipoDAO.contarPorCliente(cliente.getIdCliente());
        if (actuales >= MAX_EQUIPOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente '" + cliente.getNombreRazonSocial() + "' ya tiene "
                    + actuales + " equipos asociados (maximo " + MAX_EQUIPOS_POR_CLIENTE
                    + "). Elija otro cliente o libere un equipo.");
        }
    }

    private void validarTransicion(EstadoEquipo actual, EstadoEquipo nuevo) throws ReglaNegocioException {
        if (actual == nuevo || actual.siguiente() == nuevo) {
            return;
        }
        String permitido = actual.esFinal()
                ? "ninguno (es el estado final)"
                : "'" + actual.siguiente() + "'";
        throw new ReglaNegocioException("Transicion de estado invalida: desde '" + actual
                + "' solo se puede pasar a " + permitido + ". Corrija el estado seleccionado.");
    }

    private void reemplazarEnLista(EquipoAudiovisual equipo) {
        for (int i = 0; i < equipos.size(); i++) {
            if (equipos.get(i).getCodigoEquipo().equals(equipo.getCodigoEquipo())) {
                equipos.set(i, equipo);
                return;
            }
        }
        equipos.add(equipo);
    }
}
