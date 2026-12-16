package jjmtech.orm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import jjmtech.orm.modelo.Categoria;
import jjmtech.orm.modelo.NuevoProducto;
import jjmtech.orm.modelo.Producto;
import jjmtech.orm.modelo.ProductosPorCategoria;
import jjmtech.orm.servicio.TiendaException;
import jjmtech.orm.servicio.TiendaService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Test de la capa ORM de JJMTech. NO necesitan MySQL: usan H2 en memoria
 * (unidad "jjmtech-test"). Antes de CADA test se crean las tablas a partir de
 * las entidades y se cargan los datos de datos-test.sql (los 17 productos y
 * 9 categorias de jjmtech + la categoria "Ciclismo" sin productos).
 * <p>
 * Ejecutar: clic derecho sobre la carpeta test &gt; Run As &gt; JUnit Test
 * <p>
 * Cubren casos correctos y casos de error (reglas de negocio y rollback).
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
class TiendaServiceTest {

    private static final int ROPA = 1;
    private static final int ACCESORIOS = 5;
    private static final int CICLISMO = 10;      // sin productos

    private EntityManagerFactory emf;
    private TiendaService servicio;

    @BeforeEach
    void preparar() {
        emf = Persistence.createEntityManagerFactory("jjmtech-test");
        servicio = new TiendaService(emf);
    }

    @AfterEach
    void cerrar() {
        if (emf != null) {
            emf.close();
        }
    }

    /** Lee una entidad con un EntityManager nuevo (lo que hay de verdad en la BD). */
    private <T> T leer(Class<T> clase, int id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(clase, id);
        } finally {
            em.close();
        }
    }

    private static BigDecimal euros(String valor) {
        return new BigDecimal(valor);
    }

    // ------------------------------------------------------------ TAREA 1 y 2: configuracion y mapeo

    @Test
    @DisplayName("t1_1 El ORM lee los datos existentes")
    void t1_1_leeDatos() {
        assertEquals(17, servicio.contarProductos());
        assertEquals(10, servicio.listarCategorias().size());
    }

    @Test
    @DisplayName("t2_1 Producto tiene su Categoria como objeto (relacion N:1)")
    void t2_1_relacionN1() {
        Producto p = servicio.buscarProducto(2);
        assertEquals("Camiseta de fútbol", p.getNombre());
        assertEquals("Futbol", p.getCategoria().getNombre());     // categoria cargada con JOIN FETCH
        assertEquals(0, euros("29.99").compareTo(p.getPrecioVenta()));
    }

    // ------------------------------------------------------------ TAREA 3: CRUD

    @Test
    @DisplayName("t3_1 CREATE: el id lo genera la BD")
    void t3_1_alta() {
        Producto p = servicio.altaProducto("Calcetines", euros("1.50"), euros("4.99"), 80, 10, ROPA);
        assertNotNull(p.getId());
        assertEquals(18, servicio.contarProductos());
        Producto enBd = servicio.buscarProducto(p.getId());
        assertEquals("Calcetines", enBd.getNombre());
        assertEquals("Ropa", enBd.getCategoriaTexto());          // columna de texto sincronizada
    }

    @Test
    @DisplayName("t3_2 CREATE: con categoria inexistente no se guarda")
    void t3_2_altaCategoriaInexistente() {
        assertThrows(TiendaException.class,
                () -> servicio.altaProducto("Raqueta", euros("10"), euros("20"), 5, 1, 999));
        assertEquals(17, servicio.contarProductos());
    }

    @Test
    @DisplayName("t3_3 CREATE: venta menor que compra no se permite")
    void t3_3_altaPrecioIncorrecto() {
        assertThrows(TiendaException.class,
                () -> servicio.altaProducto("Raqueta", euros("30"), euros("20"), 5, 1, ROPA));
        assertEquals(17, servicio.contarProductos());
    }

    @Test
    @DisplayName("t3_4 READ: todos los productos y busqueda por id")
    void t3_4_lectura() {
        List<Producto> todos = servicio.listarProductos();
        assertEquals(17, todos.size());
        assertEquals("Camiseta", todos.get(0).getNombre());
        assertEquals("Ropa", todos.get(0).getCategoria().getNombre());   // sin LazyInitializationException
    }

    @Test
    @DisplayName("t3_5 READ: id inexistente -> sin resultados")
    void t3_5_idInexistente() {
        assertThrows(TiendaException.class, () -> servicio.buscarProducto(999));
    }

    @Test
    @DisplayName("t3_6 UPDATE: dirty checking cambia los precios")
    void t3_6_modificarPrecios() {
        servicio.modificarPrecios(1, euros("9.00"), euros("21.50"));
        Producto enBd = leer(Producto.class, 1);
        assertEquals(0, euros("21.50").compareTo(enBd.getPrecioVenta()));
    }

    @Test
    @DisplayName("t3_7 DELETE: el producto desaparece")
    void t3_7_eliminar() {
        servicio.eliminarProducto(16);
        assertNull(leer(Producto.class, 16));
        assertEquals(16, servicio.contarProductos());
        assertThrows(TiendaException.class, () -> servicio.eliminarProducto(16));
    }

    // ------------------------------------------------------------ TAREA 4: consultas y relaciones

    @Test
    @DisplayName("t4_1 Productos asociados a una categoria")
    void t4_1_productosDeCategoria() {
        List<Producto> accesorios = servicio.productosDeCategoria(ACCESORIOS);
        assertEquals(5, accesorios.size());
        assertTrue(servicio.productosDeCategoria(CICLISMO).isEmpty());
    }

    @Test
    @DisplayName("t4_2 Busqueda por nombre (LIKE, sin mayusculas)")
    void t4_2_buscarPorNombre() {
        assertEquals(4, servicio.buscarPorNombre("CAMISETA").size());
        assertTrue(servicio.buscarPorNombre("zzz").isEmpty());          // sin resultados
    }

    @Test
    @DisplayName("t4_3 Cambiar la categoria de un producto")
    void t4_3_cambiarCategoria() {
        servicio.cambiarCategoria(12, ACCESORIOS);                      // Taza: Regalos -> Accesorios
        assertEquals(6, servicio.productosDeCategoria(ACCESORIOS).size());
        assertEquals("Accesorios", leer(Producto.class, 12).getCategoriaTexto());
        assertThrows(TiendaException.class, () -> servicio.cambiarCategoria(12, ACCESORIOS));
    }

    @Test
    @DisplayName("t4_4 Vender: no se puede vender mas que el stock")
    void t4_4_vender() {
        Producto p = servicio.venderUnidades(14, 7);                    // Cojin: 12 -> 5
        assertEquals(5, p.getStockDisponible());
        assertTrue(p.bajoMinimo());
        assertThrows(TiendaException.class, () -> servicio.venderUnidades(14, 6));
        assertEquals(5, leer(Producto.class, 14).getStockDisponible()); // no ha cambiado
    }

    @Test
    @DisplayName("t4_5 No se borra una categoria con productos")
    void t4_5_eliminarCategoria() {
        assertThrows(TiendaException.class, () -> servicio.eliminarCategoria(ROPA));
        servicio.eliminarCategoria(CICLISMO);
        assertNull(leer(Categoria.class, CICLISMO));
    }

    @Test
    @DisplayName("t4_6 Informe por categoria (LEFT JOIN incluye las de 0 productos)")
    void t4_6_informe() {
        List<ProductosPorCategoria> filas = servicio.informeProductosPorCategoria();
        assertEquals(10, filas.size());
        assertEquals("Accesorios", filas.get(0).categoria());
        assertEquals(5, filas.get(0).numProductos());
        assertEquals(0, filas.get(filas.size() - 1).numProductos());   // Ciclismo
    }

    // ------------------------------------------------------------ TAREA 5: transacciones

    @Test
    @DisplayName("t5_1 Transaccion correcta: categoria + productos")
    void t5_1_transaccionCorrecta() {
        Categoria c = servicio.altaCategoriaConProductos("Natacion", List.of(
                new NuevoProducto("Gafas de natacion", euros("4"), euros("11.99"), 20, 5),
                new NuevoProducto("Gorro de natacion", euros("2"), euros("6.99"), 30, 5)));
        assertNotNull(c.getId());
        assertEquals(19, servicio.contarProductos());
        assertEquals(2, servicio.productosDeCategoria(c.getId()).size());
    }

    @Test
    @DisplayName("t5_2 Transaccion fallida: ROLLBACK, sin cambios parciales")
    void t5_2_rollback() {
        assertThrows(TiendaException.class, () -> servicio.altaCategoriaConProductos("Natacion", List.of(
                new NuevoProducto("Gafas de natacion", euros("4"), euros("11.99"), 20, 5),
                new NuevoProducto("Gorro de natacion", euros("2"), euros("6.99"), 30, 5),
                new NuevoProducto("Banador", euros("9"), euros("5"), 15, 5))));   // venta < compra
        assertEquals(17, servicio.contarProductos());                  // ningun producto nuevo
        assertEquals(10, servicio.listarCategorias().size());          // ni la categoria
        assertTrue(servicio.buscarPorNombre("natacion").isEmpty());
    }

    @Test
    @DisplayName("t5_3 Transaccion: categoria repetida no guarda nada")
    void t5_3_categoriaRepetida() {
        assertThrows(TiendaException.class, () -> servicio.altaCategoriaConProductos("ropa", List.of(
                new NuevoProducto("Polo", euros("7"), euros("15"), 10, 2))));
        assertEquals(17, servicio.contarProductos());
        assertFalse(servicio.listarCategorias().size() > 10);
    }
}
