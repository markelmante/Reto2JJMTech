package jjmtech.orm;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import jjmtech.orm.modelo.Categoria;
import jjmtech.orm.modelo.NuevoProducto;
import jjmtech.orm.modelo.Producto;
import jjmtech.orm.servicio.TiendaException;
import jjmtech.orm.servicio.TiendaService;
import jjmtech.orm.util.JPAUtil;
import jakarta.persistence.PersistenceException;

/**
 * Consola de la tienda JJMTech con JPA + Hibernate (UD4).
 * <p>
 * Esta clase SOLO interactua con el usuario: lee datos, llama al servicio y
 * muestra resultados o errores. Las reglas de negocio estan en TiendaService
 * y la persistencia en los repositorios.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static TiendaService servicio;

    public static void main(String[] args) {
        System.out.println("Arrancando Hibernate (comprueba el mapeo con la BD)...");
        try {
            servicio = new TiendaService(JPAUtil.getEntityManagerFactory());
            // Primera consulta: si MySQL no responde, falla aqui y no en mitad del menu
            System.out.println("Conectado. Productos en la tienda: " + servicio.contarProductos());
        } catch (RuntimeException e) {
            // Error de conexion: MySQL parado, contrasena mal, BD inexistente...
            System.out.println("Hibernate no ha podido arrancar: " + causaRaiz(e));
            System.out.println("Ejecuta PruebaConexion para ver el detalle.");
            return;
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opcion: ");
            try {
                ejecutar(opcion);
            } catch (TiendaException e) {
                System.out.println("NO PERMITIDO: " + e.getMessage());
            } catch (PersistenceException e) {
                System.out.println("Error de JPA: " + causaRaiz(e));
            }
        } while (opcion != 0);

        JPAUtil.cerrar();
        System.out.println("Hasta pronto!");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("============== TIENDA JJMTECH (JPA + Hibernate) ==============");
        System.out.println(" PRODUCTOS (CRUD)             CATEGORIAS Y RELACIONES");
        System.out.println("  1. Listar productos           7. Listar categorias");
        System.out.println("  2. Buscar producto por id     8. Productos de una categoria");
        System.out.println("  3. Alta de producto           9. Buscar productos por nombre");
        System.out.println("  4. Modificar precios         10. Cambiar categoria de producto");
        System.out.println("  5. Eliminar producto         11. Vender unidades");
        System.out.println("  6. Contar productos          12. Productos bajo stock minimo");
        System.out.println(" TRANSACCIONES                 13. Informe por categoria");
        System.out.println(" 14. Alta de categoria con sus productos");
        System.out.println(" 15. Demostrar transaccion fallida (rollback)");
        System.out.println(" 16. Eliminar categoria");
        System.out.println("  0. Salir");
    }

    private static void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> mostrar("PRODUCTOS", servicio.listarProductos());
            case 2 -> {
                int id = leerEntero("Id del producto: ");
                System.out.println(servicio.buscarProducto(id));
            }
            case 3 -> {
                mostrar("CATEGORIAS", servicio.listarCategorias());
                String nombre = leerTexto("Nombre: ");
                BigDecimal compra = leerDecimal("Precio de compra: ");
                BigDecimal venta = leerDecimal("Precio de venta: ");
                int stock = leerEntero("Stock disponible: ");
                int minimo = leerEntero("Stock minimo: ");
                int idCategoria = leerEntero("Id de la categoria: ");
                Producto p = servicio.altaProducto(nombre, compra, venta, stock, minimo, idCategoria);
                System.out.println("Producto guardado con id " + p.getId());   // id generado por MySQL
            }
            case 4 -> {
                int id = leerEntero("Id del producto: ");
                BigDecimal compra = leerDecimal("Nuevo precio de compra: ");
                BigDecimal venta = leerDecimal("Nuevo precio de venta: ");
                System.out.println("Actualizado: " + servicio.modificarPrecios(id, compra, venta));
            }
            case 5 -> {
                int id = leerEntero("Id del producto a borrar: ");
                servicio.eliminarProducto(id);
                System.out.println("Producto " + id + " eliminado.");
            }
            case 6 -> System.out.println("Numero de productos: " + servicio.contarProductos());
            case 7 -> mostrar("CATEGORIAS", servicio.listarCategorias());
            case 8 -> {
                int id = leerEntero("Id de la categoria: ");
                mostrar("PRODUCTOS DE LA CATEGORIA " + id, servicio.productosDeCategoria(id));
            }
            case 9 -> {
                String texto = leerTexto("Texto del nombre: ");
                mostrar("PRODUCTOS CON \"" + texto + "\"", servicio.buscarPorNombre(texto));
            }
            case 10 -> {
                int idProducto = leerEntero("Id del producto: ");
                int idCategoria = leerEntero("Id de la nueva categoria: ");
                System.out.println("Actualizado: " + servicio.cambiarCategoria(idProducto, idCategoria));
            }
            case 11 -> {
                int id = leerEntero("Id del producto: ");
                int unidades = leerEntero("Unidades vendidas: ");
                Producto p = servicio.venderUnidades(id, unidades);
                System.out.println("Venta registrada. Stock de " + p.getNombre() + ": " + p.getStockDisponible());
                if (p.bajoMinimo()) {
                    System.out.println("AVISO: el producto esta en el stock minimo o por debajo: hay que reponer.");
                }
            }
            case 12 -> mostrar("PRODUCTOS BAJO STOCK MINIMO", servicio.productosBajoMinimo());
            case 13 -> mostrar("PRODUCTOS POR CATEGORIA", servicio.informeProductosPorCategoria());
            case 14 -> altaCategoriaConProductos();
            case 15 -> demostrarRollback();
            case 16 -> {
                int id = leerEntero("Id de la categoria a borrar: ");
                servicio.eliminarCategoria(id);
                System.out.println("Categoria " + id + " eliminada.");
            }
            case 0 -> { }
            default -> System.out.println("Opcion no valida.");
        }
    }

    /** Opcion 14: pide la categoria y sus productos y los guarda en UNA transaccion. */
    private static void altaCategoriaConProductos() {
        String nombreCategoria = leerTexto("Nombre de la nueva categoria: ");
        int n = leerEntero("Cuantos productos vas a dar de alta? ");
        List<NuevoProducto> productos = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.println("-- Producto " + i + " --");
            productos.add(new NuevoProducto(
                    leerTexto("Nombre: "),
                    leerDecimal("Precio de compra: "),
                    leerDecimal("Precio de venta: "),
                    leerEntero("Stock disponible: "),
                    leerEntero("Stock minimo: ")));
        }
        Categoria c = servicio.altaCategoriaConProductos(nombreCategoria, productos);
        System.out.println("Categoria " + c.getNombre() + " creada con id " + c.getId()
                + " y " + c.getProductos().size() + " productos.");
    }

    /**
     * Opcion 15: EVIDENCIA de rollback. Intenta crear una categoria con tres
     * productos; el tercero tiene precio de venta menor que el de compra.
     * Se cuentan productos y categorias antes y despues: deben coincidir.
     */
    private static void demostrarRollback() {
        long productosAntes = servicio.contarProductos();
        int categoriasAntes = servicio.listarCategorias().size();
        System.out.println("ANTES  -> productos: " + productosAntes + " | categorias: " + categoriasAntes);

        List<NuevoProducto> productos = List.of(
                new NuevoProducto("Gafas de natacion", new BigDecimal("4.00"), new BigDecimal("11.99"), 20, 5),
                new NuevoProducto("Gorro de natacion", new BigDecimal("2.00"), new BigDecimal("6.99"), 30, 5),
                // ERROR provocado: venta (5.00) menor que compra (9.00) -> regla 3
                new NuevoProducto("Banador", new BigDecimal("9.00"), new BigDecimal("5.00"), 15, 5));
        try {
            servicio.altaCategoriaConProductos("Natacion", productos);
            System.out.println("La transaccion se ha confirmado (no deberia pasar en esta prueba).");
        } catch (TiendaException e) {
            System.out.println("ERROR en la transaccion: " + e.getMessage());
            System.out.println("Se ha hecho ROLLBACK.");
        }

        long productosDespues = servicio.contarProductos();
        int categoriasDespues = servicio.listarCategorias().size();
        System.out.println("DESPUES -> productos: " + productosDespues + " | categorias: " + categoriasDespues);
        if (productosAntes == productosDespues && categoriasAntes == categoriasDespues) {
            System.out.println("OK: la base de datos no conserva modificaciones parciales.");
        } else {
            System.out.println("FALLO: han quedado cambios parciales en la base de datos.");
        }
    }

    private static void mostrar(String titulo, List<?> filas) {
        System.out.println("== " + titulo + " ==");
        if (filas.isEmpty()) {
            System.out.println("(sin resultados)");
            return;
        }
        filas.forEach(System.out::println);
        System.out.println("(" + filas.size() + " filas)");
    }

    /** El mensaje util suele estar en la causa mas profunda. */
    static String causaRaiz(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    private static String leerTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
        } while (texto.isEmpty());
        return texto;
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero entero.");
            }
        }
    }

    /** Acepta 12.50 y 12,50. */
    private static BigDecimal leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim().replace(',', '.');
            try {
                return new BigDecimal(linea);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero (por ejemplo 12.50).");
            }
        }
    }
}
