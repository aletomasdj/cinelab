package cl.cinelab.dao;

import cl.cinelab.exception.PersistenciaException;
import cl.cinelab.model.ClienteProductora;

import java.util.List;

public interface IClienteDAO {

    /** Inserta el cliente y asigna al objeto el id generado por la BD. */
    void insertar(ClienteProductora cliente) throws PersistenciaException;

    List<ClienteProductora> listarTodos() throws PersistenciaException;

    boolean existePorRut(String rut) throws PersistenciaException;
}
