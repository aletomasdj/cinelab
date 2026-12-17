package cl.cinelab.db;

import cl.cinelab.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Punto unico de acceso a la conexion JDBC. Las credenciales viven en db.properties (no versionado). */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static Properties config;

    private ConexionBD() {
    }

    /** Cada llamada entrega una conexion nueva; quien la pide la cierra con try-with-resources. */
    public static Connection obtenerConexion() throws PersistenciaException {
        Properties p = cargarConfiguracion();
        try {
            return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"),
                    p.getProperty("db.password"));
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo conectar a MySQL. Verifique que el servidor este activo, "
                    + "que exista la base 'cinelab_rental' y que usuario/clave en db.properties sean correctos. "
                    + "Detalle: " + ex.getMessage(), ex);
        }
    }

    private static synchronized Properties cargarConfiguracion() throws PersistenciaException {
        if (config != null) {
            return config;
        }
        try (InputStream in = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (in == null) {
                throw new PersistenciaException("No se encontro src/main/resources/db.properties. Copie "
                        + "db.properties.example como db.properties y complete usuario y clave de MySQL.");
            }
            Properties p = new Properties();
            p.load(in);
            for (String clave : new String[]{"db.url", "db.user", "db.password"}) {
                if (p.getProperty(clave) == null) {
                    throw new PersistenciaException("Falta la propiedad '" + clave + "' en db.properties.");
                }
            }
            config = p;
            return config;
        } catch (IOException ex) {
            throw new PersistenciaException("No se pudo leer db.properties: " + ex.getMessage(), ex);
        }
    }
}
