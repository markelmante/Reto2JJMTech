package jjmtech.orm.repositorio;

import java.util.List;

import jjmtech.orm.modelo.Categoria;
import jjmtech.orm.modelo.ProductosPorCategoria;
import jakarta.persistence.EntityManager;

/**
 * REPOSITORIO ORM de Categoria. Igual que ProductoRepository: recibe el
 * EntityManager abierto y no gestiona transacciones ni reglas de negocio.
 */
public class CategoriaRepository {

    private final EntityManager em;

    public CategoriaRepository(EntityManager em) {
        this.em = em;
    }

    /** INSERT (el id lo genera MySQL). */
    public void guardar(Categoria categoria) {
        em.persist(categoria);
    }

    /** null si no existe. */
    public Categoria buscarPorId(int id) {
        return em.find(Categoria.class, id);
    }

    public List<Categoria> listarTodas() {
        return em.createQuery("SELECT c FROM Categoria c ORDER BY c.id", Categoria.class)
                 .getResultList();
    }

    /** Para la regla "el nombre de la categoria no se repite" (sin distinguir mayusculas). */
    public boolean existeNombre(String nombre) {
        Long n = em.createQuery(
                        "SELECT COUNT(c) FROM Categoria c WHERE LOWER(c.nombre) = :nombre",
                        Long.class)
                   .setParameter("nombre", nombre.toLowerCase())
                   .getSingleResult();
        return n > 0;
    }

    public void eliminar(Categoria categoria) {
        em.remove(categoria);
    }

    /**
     * INFORME: numero de productos y unidades en stock de cada categoria.
     * <ul>
     *   <li>SELECT new crea un objeto por fila (nombre COMPLETO de la clase).</li>
     *   <li>LEFT JOIN: tambien salen las categorias con 0 productos.
     *       Con JOIN no saldrian.</li>
     * </ul>
     */
    public List<ProductosPorCategoria> informeProductosPorCategoria() {
        return em.createQuery(
                        "SELECT new jjmtech.orm.modelo.ProductosPorCategoria("
                        + "c.nombre, COUNT(p), SUM(p.stockDisponible)) "
                        + "FROM Categoria c LEFT JOIN c.productos p "
                        + "GROUP BY c.id, c.nombre "
                        + "ORDER BY COUNT(p) DESC, c.nombre",
                        ProductosPorCategoria.class)
                 .getResultList();
    }
}
