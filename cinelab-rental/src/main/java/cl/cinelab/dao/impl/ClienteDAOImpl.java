package cl.cinelab.dao.impl;

import cl.cinelab.dao.IClienteDAO;
import cl.cinelab.db.ConexionBD;
import cl.cinelab.exception.PersistenciaException;
import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.ClienteProductora;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements IClienteDAO {

    private static final String SQL_INSERT =
            "INSERT INTO cliente_productora (rut_cliente, nombre_razon_social, telefono_contacto) VALUES (?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT id_cliente, rut_cliente, nombre_razon_social, telefono_contacto "
                    + "FROM cliente_productora ORDER BY nombre_razon_social";
    private static final String SQL_EXISTE_RUT = "SELECT COUNT(*) FROM cliente_productora WHERE rut_cliente = ?";

    @Override
    public void insertar(ClienteProductora cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRutCliente());
            ps.setString(2, cliente.getNombreRazonSocial());
            ps.setString(3, cliente.getTelefonoContacto());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el cliente: se esperaba 1 fila afectada y fueron "
                        + filas + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setIdCliente(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un cliente con el RUT " + cliente.getRutCliente() + ".", ex);
            }
            throw new PersistenciaException("Error de base de datos al registrar el cliente: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<ClienteProductora> listarTodos() throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            List<ClienteProductora> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new ClienteProductora(rs.getInt("id_cliente"), rs.getString("rut_cliente"),
                        rs.getString("nombre_razon_social"), rs.getString("telefono_contacto")));
            }
            return lista;
        } catch (SQLException ex) {
            throw new PersistenciaException("Error de base de datos al listar clientes: " + ex.getMessage(), ex);
        } catch (ValidacionException ex) {
            throw new PersistenciaException("Hay un cliente con datos invalidos en la base de datos: "
                    + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean existePorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error de base de datos al buscar el RUT: " + ex.getMessage(), ex);
        }
    }
}
