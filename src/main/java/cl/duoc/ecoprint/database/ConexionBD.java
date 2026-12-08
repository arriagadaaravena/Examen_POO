package cl.duoc.ecoprint.database;

import java.sql.*;

import cl.duoc.ecoprint.dao.PersistenciaException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/ecoprint";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "TU_CONTRASEÑA";

    private ConexionBD() {
    }

    public static Connection getConnection() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos", e);
        }
    }

    public static void cerrar(Connection conexion) throws PersistenciaException {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                throw new PersistenciaException("No fue posible cerrar la conexion", e);
            }
        }
    }
}


