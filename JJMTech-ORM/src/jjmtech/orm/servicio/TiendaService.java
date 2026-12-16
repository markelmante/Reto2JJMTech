package jjmtech.orm.servicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jjmtech.orm.modelo.Categoria;
import jjmtech.orm.modelo.NuevoProducto;
import jjmtech.orm.modelo.Producto;
import jjmtech.orm.modelo.ProductosPorCategoria;
import jjmtech.orm.repositorio.CategoriaRepository;
import jjmtech.orm.repositorio.ProductoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

/**
 * SERVICIO de la tienda JJMTech: logica y REGLAS DE NEGOCIO.
 * <pre>
 *  Main (consola)  -&gt;  TiendaService  -&gt;  ProductoRepository / CategoriaRepository  -&gt;  MySQL
 *  interaccion         reglas y          persistencia y consultas JPQL
 *  con el usuario      transacciones
 * </pre>
 * Cada metodo abre su EntityManager y lo cierra al terminar (finally).
 * Toda escritura sigue el mismo patron: begin / commit / rollback / close.
 * <p>
 * Si una regla no se cumple se lanza {@link TiendaException}; al ser una
 * RuntimeException, el catch hace rollback y no se guarda nada.
 * <p>
 * Reglas de negocio:
 * <ol>
 *   <li>El nombre del producto es obligatorio.</li>
 *   <li>Precios y stock no pueden ser negativos.</li>
 *   <li>El precio de venta no puede ser menor que el de compra.</li>
 *   <li>Todo producto nuevo pertenece a una categoria que existe.</li>
 *   <li>No se pueden vender mas unidades de las que hay en stock.</li>
 *   <li>El nombre de una categoria no se repite.</li>
 *   <li>No se puede borrar una categoria que tiene productos.</li>
 * </ol>
 */
public class TiendaService {

    private final EntityManagerFactory emf;

    /** Recibe la factoria: Main le pasa la de MySQL y los test la de H2. */
    public TiendaService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // =====================================================================
    //  TAREA 3 - CRUD DE PRODUCTO
    // =====================================================================

    /** CREATE. Devuelve el producto con el id generado por la BD. */
    public Producto altaProducto(String nombre, BigDecimal precioCompra, BigDecimal precioVenta,
                                 Integer stockDisponible, Integer stockMinimo, int idCategoria) {
        validarProducto(nombre, precioCompra, precioVenta, stockDisponible, stockMinimo);

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Categoria categoria = new CategoriaRepository(em).buscarPorId(idCategoria);
            if (categoria == null) {                                   // regla 4
                throw new TiendaException("No existe la categoria con id " + idCategoria);
            }
            Producto producto = new Producto(nombre.trim(), precioCompra, precioVenta,
                    stockDisponible, stockMinimo, categoria);
            new ProductoRepository(em).guardar(producto);              // INSERT
            tx.commit();
            return producto;                                           // ya tiene id
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();                  // si algo falla, no se guarda nada
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** READ: todos los productos con su categoria. */
    public List<Producto> listarProductos() {
        EntityManager em = emf.createEntityManager();
        try {
            return new ProductoRepository(em).listarTodos();
        } finally {
            em.close();
        }
    }

    /** READ por id. Si no existe: TiendaException (la consola lo muestra como "sin resultados"). */
    public Producto buscarProducto(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            return new ProductoRepository(em).buscarPorIdConCategoria(id)
                    .orElseThrow(() -> new TiendaException("No existe el producto con id " + id));
        } finally {
            em.close();
        }
    }

    /**
     * UPDATE: cambia los precios de un producto.
     * NO hay ninguna llamada a "update": el producto esta GESTIONADO y al hacer
     * commit Hibernate detecta el cambio y lanza el UPDATE (dirty checking).
     */
    public Producto modificarPrecios(int id, BigDecimal precioCompra, BigDecimal precioVenta) {
        validarPrecios(precioCompra, precioVenta);

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Producto producto = new ProductoRepository(em).buscarPorIdConCategoria(id)
                    .orElseThrow(() -> new TiendaException("No existe el producto con id " + id));
            producto.setPrecioCompra(precioCompra);       // solo cambio el objeto...
            producto.setPrecioVenta(precioVenta);
            tx.commit();                                  // ...y aqui se lanza el UPDATE
            return producto;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** DELETE. El producto se busca con find en el MISMO EntityManager (tiene que estar gestionado). */
    public void eliminarProducto(int id) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ProductoRepository repo = new ProductoRepository(em);
            Producto producto = repo.buscarPorId(id);
            if (producto == null) {
                throw new TiendaException("No existe el producto con id " + id);
            }
            repo.eliminar(producto);                      // DELETE al hacer commit
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** COUNT: numero de productos. */
    public long contarProductos() {
        EntityManager em = emf.createEntityManager();
        try {
            return new ProductoRepository(em).contar();
        } finally {
            em.close();
        }
    }

    // =====================================================================
    //  TAREA 4 - CONSULTAS Y RELACIONES (Producto N:1 Categoria)
    // =====================================================================

    public List<Categoria> listarCategorias() {
        EntityManager em = emf.createEntityManager();
        try {
            return new CategoriaRepository(em).listarTodas();
        } finally {
            em.close();
        }
    }

    /**
     * Objetos ASOCIADOS a otro objeto: los productos de una categoria.
     * Se recorre la relacion categoria.getProductos() (lado inverso, LAZY):
     * se carga en ese momento porque el EntityManager sigue abierto.
     * Se copia a una lista nueva antes de cerrar.
     */
    public List<Producto> productosDeCategoria(int idCategoria) {
        EntityManager em = emf.createEntityManager();
        try {
            Categoria categoria = new CategoriaRepository(em).buscarPorId(idCategoria);
            if (categoria == null) {
                throw new TiendaException("No existe la categoria con id " + idCategoria);
            }
            List<Producto> productos = new ArrayList<>(categoria.getProductos()); // SELECT aqui
            productos.sort(Comparator.comparing(Producto::getNombre));
            return productos;
        } finally {
            em.close();
        }
    }

    /** Busqueda por un atributo significativo: el nombre (LIKE, busqueda parcial). */
    public List<Producto> buscarPorNombre(String texto) {
        EntityManager em = emf.createEntityManager();
        try {
            return new ProductoRepository(em).buscarPorNombre(texto.trim());
        } finally {
            em.close();
        }
    }

    /** Productos con stock igual o por debajo del minimo (hay que reponer). */
    public List<Producto> productosBajoMinimo() {
        EntityManager em = emf.createEntityManager();
        try {
            return new ProductoRepository(em).listarBajoMinimo();
        } finally {
            em.close();
        }
    }

    /**
     * MODIFICAR informacion relacionada: pasa un producto a otra categoria.
     * Reglas: el producto y la categoria existen y la categoria es distinta.
     * Basta con cambiar el objeto (dirty checking): Hibernate actualiza
     * id_categoria y la columna de texto categoria.
     */
    public Producto cambiarCategoria(int idProducto, int idCategoria) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Producto producto = new ProductoRepository(em).buscarPorIdConCategoria(idProducto)
                    .orElseThrow(() -> new TiendaException("No existe el producto con id " + idProducto));
            Categoria nueva = new CategoriaRepository(em).buscarPorId(idCategoria);
            if (nueva == null) {
                throw new TiendaException("No existe la categoria con id " + idCategoria);
            }
            if (producto.getCategoria() != null && producto.getCategoria().getId().equals(nueva.getId())) {
                throw new TiendaException("El producto ya pertenece a la categoria " + nueva.getNombre());
            }
            producto.setCategoria(nueva);
            tx.commit();
            return producto;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Venta en tienda: resta unidades del stock.
     * Regla 5: no se puede vender mas de lo que hay.
     */
    public Producto venderUnidades(int idProducto, int unidades) {
        if (unidades <= 0) {
            throw new TiendaException("Las unidades a vender deben ser mayores que 0");
        }
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Producto producto = new ProductoRepository(em).buscarPorIdConCategoria(idProducto)
                    .orElseThrow(() -> new TiendaException("No existe el producto con id " + idProducto));
            int stock = producto.getStockDisponible() == null ? 0 : producto.getStockDisponible();
            if (unidades > stock) {
                throw new TiendaException("Stock insuficiente de \"" + producto.getNombre()
                        + "\": quedan " + stock + " y se piden " + unidades);
            }
            producto.setStockDisponible(stock - unidades);    // UPDATE por dirty checking
            tx.commit();
            return producto;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** Regla 7: solo se borra una categoria sin productos (si no, la FK lo impediria). */
    public void eliminarCategoria(int idCategoria) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            CategoriaRepository repo = new CategoriaRepository(em);
            Categoria categoria = repo.buscarPorId(idCategoria);
            if (categoria == null) {
                throw new TiendaException("No existe la categoria con id " + idCategoria);
            }
            if (!categoria.getProductos().isEmpty()) {    // usa la relacion (EM abierto)
                throw new TiendaException("La categoria " + categoria.getNombre() + " tiene "
                        + categoria.getProductos().size() + " productos: no se puede borrar");
            }
            repo.eliminar(categoria);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** INFORME: productos y unidades por categoria (incluye las que tienen 0). */
    public List<ProductosPorCategoria> informeProductosPorCategoria() {
        EntityManager em = emf.createEntityManager();
        try {
            return new CategoriaRepository(em).informeProductosPorCategoria();
        } finally {
            em.close();
        }
    }

    // =====================================================================
    //  TAREA 5 - OPERACION TRANSACCIONAL
    // =====================================================================

    /**
     * Abre una categoria NUEVA en la tienda junto con sus productos iniciales.
     * Son varias modificaciones relacionadas (1 INSERT en categorias y N
     * INSERT en productos): o se guardan TODAS o NINGUNA.
     * <ol>
     *   <li>begin: inicia la transaccion.</li>
     *   <li>Crea la categoria y despues cada producto.
     *       em.flush() envia los INSERT a MySQL en ese momento (se ven en la
     *       consola con show_sql), pero todavia NO estan confirmados.</li>
     *   <li>commit: si todo ha ido bien, los cambios se confirman.</li>
     *   <li>rollback: si un producto incumple una regla (o falla la BD),
     *       se deshacen TODOS los INSERT anteriores, tambien el de la categoria.</li>
     *   <li>finally: se cierra el EntityManager (libera la conexion).</li>
     * </ol>
     * Prueba del rollback: en la consola, opcion "Demostrar transaccion fallida",
     * y en el test t5_2.
     *
     * @return la categoria creada (con id)
     */
    public Categoria altaCategoriaConProductos(String nombreCategoria, List<NuevoProducto> productos) {
        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            throw new TiendaException("El nombre de la categoria es obligatorio");
        }
        if (productos == null || productos.isEmpty()) {
            throw new TiendaException("Una categoria nueva tiene que tener al menos un producto");
        }

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();                                                // 1. begin
            CategoriaRepository categorias = new CategoriaRepository(em);
            ProductoRepository repoProductos = new ProductoRepository(em);

            if (categorias.existeNombre(nombreCategoria.trim())) {     // regla 6
                throw new TiendaException("Ya existe la categoria " + nombreCategoria);
            }
            Categoria categoria = new Categoria(nombreCategoria.trim());
            categorias.guardar(categoria);                             // 2. INSERT categoria
            em.flush();

            for (NuevoProducto np : productos) {
                // La regla se comprueba DENTRO de la transaccion: si falla el
                // tercer producto, la categoria y los dos primeros ya estan en MySQL
                // (sin confirmar) y el rollback los tiene que deshacer.
                validarProducto(np.nombre(), np.precioCompra(), np.precioVenta(),
                        np.stockDisponible(), np.stockMinimo());
                Producto producto = new Producto(np.nombre().trim(), np.precioCompra(),
                        np.precioVenta(), np.stockDisponible(), np.stockMinimo(), categoria);
                repoProductos.guardar(producto);                       // 2. INSERT producto
                em.flush();
                categoria.getProductos().add(producto);   // mantener los dos lados en memoria
            }

            tx.commit();                                               // 3. commit
            return categoria;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();                                         // 4. rollback
            }
            throw e;
        } finally {
            em.close();                                                // 5. liberar recursos
        }
    }

    // =====================================================================
    //  REGLAS DE NEGOCIO (validaciones)
    // =====================================================================

    private static void validarProducto(String nombre, BigDecimal precioCompra, BigDecimal precioVenta,
                                        Integer stockDisponible, Integer stockMinimo) {
        if (nombre == null || nombre.isBlank()) {                      // regla 1
            throw new TiendaException("El nombre del producto es obligatorio");
        }
        validarPrecios(precioCompra, precioVenta);
        if (stockDisponible == null || stockDisponible < 0
                || stockMinimo == null || stockMinimo < 0) {           // regla 2
            throw new TiendaException("El stock de \"" + nombre + "\" no puede ser negativo");
        }
    }

    private static void validarPrecios(BigDecimal precioCompra, BigDecimal precioVenta) {
        if (precioCompra == null || precioVenta == null
                || precioCompra.signum() < 0 || precioVenta.signum() < 0) {   // regla 2
            throw new TiendaException("Los precios son obligatorios y no pueden ser negativos");
        }
        if (precioVenta.compareTo(precioCompra) < 0) {                 // regla 3
            throw new TiendaException("El precio de venta (" + precioVenta
                    + ") no puede ser menor que el de compra (" + precioCompra + ")");
        }
    }
}
