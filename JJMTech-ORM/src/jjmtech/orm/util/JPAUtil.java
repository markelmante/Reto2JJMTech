package jjmtech.orm.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Crea UNA sola EntityManagerFactory para toda la aplicacion JJMTech.
 * Crearla es costoso (lee persistence.xml, conecta, valida el mapeo):
 * se hace una vez al arrancar y se cierra al salir.
 * <p>
 * La URL, el usuario y la contrasena estan en META-INF/persistence.xml.
 */
public final class JPAUtil {

    /** Nombre de la unidad de persistencia en META-INF/persistence.xml */
    public static final String UNIDAD = "jjmtech";

    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(UNIDAD);
        }
        return emf;
    }

    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}