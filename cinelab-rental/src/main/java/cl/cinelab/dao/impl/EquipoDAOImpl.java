package cl.cinelab.dao.impl;

import cl.cinelab.dao.IEquipoDAO;
import cl.cinelab.db.ConexionBD;
import cl.cinelab.exception.PersistenciaException;
import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.CamaraCine;
import cl.cinelab.model.ClienteProductora;
import cl.cinelab.model.EquipoAudiovisual;
import cl.cinelab.model.MicrofonoProfesional;
import cl.cinelab.model.PanelIluminacion;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.PatronPolar;
import cl.cinelab.model.enums.ResolucionGrabacion;
import cl.cinelab.model.enums.TemperaturaColor;
import cl.cinelab.model.enums.TipoConexion;
import cl.cinelab.model.enums.TipoEquipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementacion JDBC. Solo PreparedStatement, executeUpdate verificado y try-with-resources. */
public class EquipoDAOImpl implements IEquipoDAO {

    private static final String SELECT_BASE = """
            SELECT e.codigo_equipo, e.tipo_equipo, e.marca, e.modelo, e.dias_arriendo, e.valor_base_diario, e.estado,
                   c.id_cliente, c.rut_cliente, c.nombre_razon_social, c.telefono_contacto,
                   cc.resolucion_grabacion, cc.incluye_lente_kit,
                   mp.patron_polar, mp.tipo_conexion,
                   pn.potencia_watts, pn.temperatura_color
            FROM equipo_audiovisual e
            JOIN cliente_productora c ON c.id_cliente = e.id_cliente
            LEFT JOIN camara_cine cc ON cc.codigo_equipo = e.codigo_equipo
            LEFT JOIN microfono_profesional mp ON mp.codigo_equipo = e.codigo_equipo
            LEFT JOIN panel_iluminacion pn ON pn.codigo_equipo = e.codigo_equipo
            """;

    private static final String SQL_INSERT_EQUIPO =
            "INSERT INTO equipo_audiovisual (codigo_equipo, tipo_equipo, marca, modelo, dias_arriendo, "
                    + "valor_base_diario, estado, id_cliente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_EQUIPO =
            "UPDATE equipo_audiovisual SET marca = ?, modelo = ?, dias_arriendo = ?, valor_base_diario = ?, "
                    + "estado = ?, id_cliente = ? WHERE codigo_equipo = ?";
    private static final String SQL_DELETE = "DELETE FROM equipo_audiovisual WHERE codigo_equipo = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM equipo_audiovisual WHERE codigo_equipo = ?";
    private static final String SQL_CONTAR_CLIENTE = "SELECT COUNT(*) FROM equipo_audiovisual WHERE id_cliente = ?";

    private static final String SQL_INSERT_CAMARA =
            "INSERT INTO camara_cine (codigo_equipo, resolucion_grabacion, incluye_lente_kit) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_MIC =
            "INSERT INTO microfono_profesional (codigo_equipo, patron_polar, tipo_conexion) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_PANEL =
            "INSERT INTO panel_iluminacion (codigo_equipo, potencia_watts, temperatura_color) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_CAMARA =
            "UPDATE camara_cine SET resolucion_grabacion = ?, incluye_lente_kit = ? WHERE codigo_equipo = ?";
    private static final String SQL_UPDATE_MIC =
            "UPDATE microfono_profesional SET patron_polar = ?, tipo_conexion = ? WHERE codigo_equipo = ?";
    private static final String SQL_UPDATE_PANEL =
            "UPDATE panel_iluminacion SET potencia_watts = ?, temperatura_color = ? WHERE codigo_equipo = ?";

    /** Bloque de trabajo SQL ejecutado dentro de una transaccion. */
    @FunctionalInterface
    private interface TrabajoSQL {
        void ejecutar(Connection con) throws SQLException, PersistenciaException;
    }

    @Override
    public void insertar(EquipoAudiovisual e) throws PersistenciaException {
        ejecutarTransaccion("registrar el equipo", con -> {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_EQUIPO)) {
                ps.setString(1, e.getCodigoEquipo());
                ps.setString(2, e.getTipo().name());
                ps.setString(3, e.getMarca());
                ps.setString(4, e.getModelo());
                ps.setInt(5, e.getDiasArriendo());
                ps.setInt(6, e.getValorBaseDiario());
                ps.setString(7, e.getEstado().getEtiqueta());
                ps.setInt(8, e.getCliente().getIdCliente());
                exigirUnaFila(ps.executeUpdate(), "registrar el equipo " + e.getCodigoEquipo());
            }
            if (e instanceof CamaraCine c) {
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_CAMARA)) {
                    ps.setString(1, c.getCodigoEquipo());
                    ps.setString(2, c.getResolucionGrabacion().getEtiqueta());
                    ps.setBoolean(3, c.isIncluyeLenteKit());
                    exigirUnaFila(ps.executeUpdate(), "registrar el detalle de la camara");
                }
            } else if (e instanceof MicrofonoProfesional m) {
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_MIC)) {
                    ps.setString(1, m.getCodigoEquipo());
                    ps.setString(2, m.getPatronPolar().getEtiqueta());
                    ps.setString(3, m.getTipoConexion().getEtiqueta());
                    exigirUnaFila(ps.executeUpdate(), "registrar el detalle del microfono");
                }
            } else if (e instanceof PanelIluminacion p) {
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_PANEL)) {
                    ps.setString(1, p.getCodigoEquipo());
                    ps.setInt(2, p.getPotenciaWatts());
                    ps.setString(3, p.getTemperaturaColor().getEtiqueta());
                    exigirUnaFila(ps.executeUpdate(), "registrar el detalle del panel");
                }
            }
        });
    }

    @Override
    public void actualizar(EquipoAudiovisual e) throws PersistenciaException {
        ejecutarTransaccion("actualizar el equipo", con -> {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_EQUIPO)) {
                ps.setString(1, e.getMarca());
                ps.setString(2, e.getModelo());
                ps.setInt(3, e.getDiasArriendo());
                ps.setInt(4, e.getValorBaseDiario());
                ps.setString(5, e.getEstado().getEtiqueta());
                ps.setInt(6, e.getCliente().getIdCliente());
                ps.setString(7, e.getCodigoEquipo());
                exigirUnaFila(ps.executeUpdate(), "actualizar el equipo " + e.getCodigoEquipo());
            }
            if (e instanceof CamaraCine c) {
                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_CAMARA)) {
                    ps.setString(1, c.getResolucionGrabacion().getEtiqueta());
                    ps.setBoolean(2, c.isIncluyeLenteKit());
                    ps.setString(3, c.getCodigoEquipo());
                    exigirUnaFila(ps.executeUpdate(), "actualizar el detalle de la camara");
                }
            } else if (e instanceof MicrofonoProfesional m) {
                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_MIC)) {
                    ps.setString(1, m.getPatronPolar().getEtiqueta());
                    ps.setString(2, m.getTipoConexion().getEtiqueta());
                    ps.setString(3, m.getCodigoEquipo());
                    exigirUnaFila(ps.executeUpdate(), "actualizar el detalle del microfono");
                }
            } else if (e instanceof PanelIluminacion p) {
                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PANEL)) {
                    ps.setInt(1, p.getPotenciaWatts());
                    ps.setString(2, p.getTemperaturaColor().getEtiqueta());
                    ps.setString(3, p.getCodigoEquipo());
                    exigirUnaFila(ps.executeUpdate(), "actualizar el detalle del panel");
                }
            }
        });
    }

    @Override
    public void eliminar(String codigoEquipo) throws PersistenciaException {
        // Las tablas de detalle se borran solas por ON DELETE CASCADE.
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigoEquipo);
            exigirUnaFila(ps.executeUpdate(), "eliminar el equipo " + codigoEquipo);
        } catch (SQLException ex) {
            throw traducir("eliminar el equipo", ex);
        }
    }

    @Override
    public Optional<EquipoAudiovisual> buscarPorCodigo(String codigoEquipo) throws PersistenciaException {
        String sql = SELECT_BASE + " WHERE e.codigo_equipo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw traducir("buscar el equipo", ex);
        }
    }

    @Override
    public List<EquipoAudiovisual> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + " ORDER BY e.codigo_equipo";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<EquipoAudiovisual> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw traducir("listar los equipos", ex);
        }
    }

    @Override
    public boolean existePorCodigo(String codigoEquipo) throws PersistenciaException {
        return contar(SQL_EXISTE, codigoEquipo) > 0;
    }

    @Override
    public int contarPorCliente(int idCliente) throws PersistenciaException {
        return contar(SQL_CONTAR_CLIENTE, idCliente);
    }

    // ------------------------------------------------------------------ auxiliares

    private int contar(String sql, Object parametro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw traducir("consultar el inventario", ex);
        }
    }

    private void ejecutarTransaccion(String operacion, TrabajoSQL trabajo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                trabajo.ejecutar(con);
                con.commit();
            } catch (SQLException | PersistenciaException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw traducir(operacion, ex);
        }
    }

    private void exigirUnaFila(int filas, String operacion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + operacion + ": se esperaba 1 fila afectada y fueron "
                    + filas + ". Actualice la lista e intente nuevamente.");
        }
    }

    private PersistenciaException traducir(String operacion, SQLException ex) {
        return switch (ex.getErrorCode()) {
            case 1062 -> new PersistenciaException("No se pudo " + operacion + ": ya existe un registro con ese codigo.", ex);
            case 3819 -> new PersistenciaException("No se pudo " + operacion
                    + ": los datos no cumplen las restricciones de la base de datos (rangos o formato de codigo).", ex);
            case 1451 -> new PersistenciaException("No se pudo " + operacion + ": existen registros relacionados.", ex);
            default -> new PersistenciaException("Error de base de datos al " + operacion + ": " + ex.getMessage(), ex);
        };
    }

    private EquipoAudiovisual mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            ClienteProductora cliente = new ClienteProductora(rs.getInt("id_cliente"), rs.getString("rut_cliente"),
                    rs.getString("nombre_razon_social"), rs.getString("telefono_contacto"));
            TipoEquipo tipo = TipoEquipo.valueOf(rs.getString("tipo_equipo"));
            String codigo = rs.getString("codigo_equipo");
            String marca = rs.getString("marca");
            String modelo = rs.getString("modelo");
            int dias = rs.getInt("dias_arriendo");
            int valor = rs.getInt("valor_base_diario");
            EstadoEquipo estado = EstadoEquipo.desdeEtiqueta(rs.getString("estado"));

            return switch (tipo) {
                case CAMARA -> new CamaraCine(codigo, marca, modelo, dias, valor, estado, cliente,
                        ResolucionGrabacion.desdeEtiqueta(rs.getString("resolucion_grabacion")),
                        rs.getBoolean("incluye_lente_kit"));
                case MICROFONO -> new MicrofonoProfesional(codigo, marca, modelo, dias, valor, estado, cliente,
                        PatronPolar.desdeEtiqueta(rs.getString("patron_polar")),
                        TipoConexion.desdeEtiqueta(rs.getString("tipo_conexion")));
                case PANEL -> new PanelIluminacion(codigo, marca, modelo, dias, valor, estado, cliente,
                        rs.getInt("potencia_watts"),
                        TemperaturaColor.desdeEtiqueta(rs.getString("temperatura_color")));
            };
        } catch (ValidacionException | IllegalArgumentException ex) {
            throw new PersistenciaException("Hay un equipo con datos inconsistentes en la base de datos: "
                    + ex.getMessage(), ex);
        }
    }
}
