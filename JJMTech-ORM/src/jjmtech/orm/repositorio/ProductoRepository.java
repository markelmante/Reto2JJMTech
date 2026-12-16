package jjmtech.orm.repositorio;

import java.util.List;
import java.util.Optional;

import jjmtech.orm.modelo.Categoria;
import jjmtech.orm.modelo.Producto;
import jakarta.persistence.EntityManager;

/**
 * REPOSITORIO ORM de Producto: solo operaciones de persistencia y consultas.
 * <p>
 * Aqui NO hay reglas de negocio ni transacciones: el repositorio recibe un
 * EntityManager ya abierto. Quien lo crea (TiendaService) abre la transaccion,
 * decide si hace commit o rollback y cierra el EntityManager. Asi una misma
 * transaccion puede usar varios repositorios (lo necesita la Tarea 5).
 * <p>
 * Ningun SQL: el CRUD basico usa los metodos del EntityManager
 * (persist, find, remove) y las consultas son JPQL (clases y atributos,
 * no tablas ni columnas).
 */
public class ProductoRepository {

    private final EntityManager em;

    public ProductoRepository(EntityManager em) {
        this.em = em;
    }

    // ------------------------------------------------------------- CRUD

    /** CREATE: INSERT. Despues del persist (o del commit) el objeto ya tiene el id que genero MySQL. */
    public void guardar(Producto producto) {
        em.persist(producto);
    }

    /** READ por clave: find devuelve null si no existe. El objeto queda GESTIONADO. */
    public Producto buscarPorId(int id) {
        return em.find(Producto.class, id);
    }

    /**
     * READ por clave trayendo tambien la categoria (JOIN FETCH), para poder
     * mostrarla despues de cerrar el EntityManager sin LazyInitializationException.
     */
    public Optional<Producto> buscarPorIdConCategoria(int id) {
        return em.createQuery(
                        "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria WHERE p.id = :id",
                        Producto.class)
                 .setParameter("id", id)
                 .getResultList()          // 0 o 1 elemento
                 .stream()
                 .findFirst();
    }

    /** READ de todos, con su categoria (LEFT: por si alguno no tiene categoria). */
    public List<Producto> listarTodos() {
        return em.createQuery(
                        "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria ORDER BY p.id",
                        Producto.class)
                 .getResultList();
    }

    /** DELETE: el objeto debe estar gestionado (cargado con find en este mismo EntityManager). */
    public void eliminar(Producto producto) {
        em.remove(producto);
    }

    /** COUNT: un solo valor; en JPQL COUNT devuelve Long. */
    public long contar() {
        return em.createQuery("SELECT COUNT(p) FROM Producto p", Long.class)
                 .getSingleResult();
    }

    // ------------------------------------------------------------- CONSULTAS

    /**
     * Busqueda por un atributo significativo: el nombre CONTIENE el texto,
     * sin distinguir mayusculas. Parametro con nombre (nunca concatenar).
     */
    public List<Producto> buscarPorNombre(String texto) {
        return em.createQuery(
                        "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria "
                        + "WHERE LOWER(p.nombre) LIKE :patron ORDER BY p.nombre",
                        Producto.class)
                 .setParameter("patron", "%" + texto.toLowerCase() + "%")
                 .getResultList();
    }

    /**
     * Productos de una categoria. Navegamos por la relacion (p.categoria)
     * en vez de escribir JOIN ... ON. El parametro es el OBJETO categoria.
     */
    public List<Producto> listarPorCategoria(Categoria categoria) {
        return em.createQuery(
                        "SELECT p FROM Producto p JOIN FETCH p.categoria "
                        + "WHERE p.categoria = :categoria ORDER BY p.nombre",
                        Producto.class)
                 .setParameter("categoria", categoria)
                 .getResultList();
    }

    /** Productos que hay que reponer: stock disponible igual o por debajo del minimo. */
    public List<Producto> listarBajoMinimo() {
        return em.createQuery(
                        "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria "
                        + "WHERE p.stockDisponible <= p.stockMinimo ORDER BY p.stockDisponible",
                        Producto.class)
                 .getResultList();
    }
}
