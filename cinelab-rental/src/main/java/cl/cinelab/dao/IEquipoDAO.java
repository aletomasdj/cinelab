package cl.cinelab.dao;

import cl.cinelab.exception.PersistenciaException;
import cl.cinelab.model.EquipoAudiovisual;

import java.util.List;
import java.util.Optional;

public interface IEquipoDAO {

    void insertar(EquipoAudiovisual equipo) throws PersistenciaException;

    void actualizar(EquipoAudiovisual equipo) throws PersistenciaException;

    void eliminar(String codigoEquipo) throws PersistenciaException;

    Optional<EquipoAudiovisual> buscarPorCodigo(String codigoEquipo) throws PersistenciaException;

    List<EquipoAudiovisual> listarTodos() throws PersistenciaException;

    boolean existePorCodigo(String codigoEquipo) throws PersistenciaException;

    int contarPorCliente(int idCliente) throws PersistenciaException;
}
