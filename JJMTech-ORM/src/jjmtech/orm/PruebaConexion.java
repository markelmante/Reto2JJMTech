package jjmtech.orm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import jjmtech.orm.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * Ejecuta esta clase para comprobar el entorno (Tarea 1), en dos pasos:
 * <ol>
 *   <li>Conexion JDBC directa con MySQL (como en el laboratorio de la UD3).</li>
 *   <li>Arranque de Hibernate: lee persistence.xml y VALIDA que las entidades
 *       Producto y Categoria coinciden con las tablas. Si una anotacion esta
 *       mal, aqui te dice que tabla o columna no encuentra.</li>
 * </ol>
 * Clic derecho &gt; Run As &gt; Java Application
 */
public class PruebaConexion {

    // Mismos datos que en META-INF/persistence.xml
    private static final String URL =
            "jdbc:mysql://localhost:3306/jjmtech?sslMode=DISABLED&allowPublicKeyRetrieval=true";

    public static void main(String[] args) {
        System.out.println("PASO 1 - Conexion JDBC con MySQL...");
        try (Connection con = DriverManager.getConnection(URL, "root", "2dam3")) {
            System.out.println("  OK: " + con.getMetaData().getDatabaseProductName()
                    + " " + con.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("  ERROR: " + e.getMessage());
            System.out.println("  Revisa que MySQL esta arrancado, que existe la BD jjmtech");
            System.out.println("  y el usuario y la contrasena.");
            return;
        }

        System.out.println("PASO 2 - Arranque de Hibernate y validacion del mapeo...");
        try {
            EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();
            EntityManager em = emf.createEntityManager();
            try {
                long categorias = em.createQuery("SELECT COUNT(c) FROM Categoria c", Long.class).getSingleResult();
                long productos = em.createQuery("SELECT COUNT(p) FROM Producto p", Long.class).getSingleResult();
                System.out.println("  OK: mapeo validado contra la base de datos");
                System.out.println("  Categorias: " + categorias + " | Productos: " + productos);
            } finally {
                em.close();
            }
        } catch (RuntimeException e) {   // PersistenceException y otras de Hibernate
            System.out.println("  ERROR: " + Main.causaRaiz(e));
            System.out.println("  Pista: revisa las anotaciones de Producto y Categoria.");
        } finally {
            JPAUtil.cerrar();
        }
    }
}