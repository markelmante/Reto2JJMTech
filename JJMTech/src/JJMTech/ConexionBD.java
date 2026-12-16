package JJMTech;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los datos de conexion con MySQL.
 * <p>
 * Si cambias de usuario, contrasena, puerto o base de datos,
 * SOLO tienes que tocar esta clase: el resto del programa
 * pide la conexion con {@code ConexionBD.getConexion()}.
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/jjmtech"
            + "?sslMode=DISABLED"               
            + "&allowPublicKeyRetrieval=true";  

    private static final String USUARIO = "root";
    private static final String CONTRASENA = "2dam3";

    private ConexionBD() {
    }

    /**
     * Abre una conexion NUEVA con la base de datos.
     * Quien la pide es responsable de cerrarla (try-with-resources).
     *
     * @return conexion abierta
     * @throws SQLException si el servidor no responde o los datos no son correctos
     */
    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}

