package JJMTech;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {
        System.out.println("Probando conexion con MySQL...");

        try (Connection con = ConexionBD.getConexion()) {
            DatabaseMetaData meta = con.getMetaData();

            System.out.println("Conexion OK");
            System.out.println("  Servidor ....... " + meta.getDatabaseProductName()
                    + " " + meta.getDatabaseProductVersion());
            System.out.println("  Conector ....... " + meta.getDriverName()
                    + " " + meta.getDriverVersion());
            System.out.println("  Usuario ........ " + meta.getUserName());
            System.out.println("  Base de datos .. " + con.getCatalog());

            System.out.println("  Tablas:");
            try (ResultSet rs = meta.getTables(con.getCatalog(), null, "%",
                    new String[] {"TABLE"})) {
                while (rs.next()) {
                    System.out.println("    - " + rs.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            System.out.println("ERROR al conectar: " + e.getMessage());
            System.out.println("  SQLState: " + e.getSQLState()
                    + "   Codigo: " + e.getErrorCode());
            System.out.println("Consulta la tabla de errores frecuentes de la guia.");
        }
    }
}