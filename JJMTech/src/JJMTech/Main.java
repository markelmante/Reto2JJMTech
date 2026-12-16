
package JJMTech;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal de la aplicación JJMTech.
 */
public class Main {

    private static final Path FICHERO_XML =Path.of("src", "JJMTech", "productos.xml");

    private static final Path FICHERO_JSON =Path.of("src", "JJMTech", "productos.json");

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);
        ProductosDAO dao = new ProductosDAO();

        int opcion = -1;

        do {

            System.out.println("===TIENDA JJMTECH===");
            System.out.println("1. Insertar producto");
            System.out.println("2. Listar productos");
            System.out.println("3. Buscar producto por ID");
            System.out.println("4. Buscar producto por nombre");
            System.out.println("5. Listar productos con categoria (JOIN)");
            System.out.println("6. Comprobar conexion JDBC");
            System.out.println("0. Salir");
            System.out.print("Elige una opcion: ");

            try {

                opcion = teclado.nextInt();
                teclado.nextLine();

                switch (opcion) {

                    case 1:

                        System.out.println("\n--- NUEVO PRODUCTO ---");

                        System.out.print("Nombre: ");
                        String nombre = teclado.nextLine();

                        System.out.print("Precio de compra: ");
                        double compra = teclado.nextDouble();

                        System.out.print("Precio de venta: ");
                        double venta = teclado.nextDouble();

                        System.out.print("Stock disponible: ");
                        int stock = teclado.nextInt();

                        System.out.print("Stock minimo: ");
                        int minimo = teclado.nextInt();

                        teclado.nextLine();

                        System.out.print("Categoria: ");
                        String categoria = teclado.nextLine();

                        Productos p = new Productos(
                                nombre,
                                compra,
                                venta,
                                stock,
                                minimo,
                                categoria
                        );

                        dao.insertar(p);

                        break;

                    case 2:

                        System.out.println("\n--- LISTADO DE PRODUCTOS ---");

                        List<Productos> lista = dao.listar();

                        if (lista.isEmpty()) {
                            System.out.println("No hay productos registrados.");
                        } else {
                            for (Productos producto : lista) {
                                System.out.println(producto);
                            }
                        }

                        break;

                    case 3:

                        System.out.println("\n--- BUSCAR PRODUCTO POR ID ---");

                        System.out.print("Introduce el ID: ");
                        int id = teclado.nextInt();

                        Productos encontrado = dao.buscarPorId(id);

                        if (encontrado != null) {
                            System.out.println(encontrado);
                        } else {
                            System.out.println("No se ha encontrado el producto.");
                        }

                        break;

                    case 4:

                        System.out.println("\n--- BUSCAR PRODUCTO POR NOMBRE ---");

                        System.out.print("Introduce el nombre: ");
                        String nombreBuscar = teclado.nextLine();

                        List<Productos> resultados =
                                dao.buscarPorNombre(nombreBuscar);

                        if (resultados.isEmpty()) {
                            System.out.println("No se han encontrado productos.");
                        } else {
                            for (Productos producto : resultados) {
                                System.out.println(producto);
                            }
                        }

                        break;

                    case 5:

                        System.out.println("\n--- PRODUCTOS Y CATEGORIAS (JOIN) ---");

                        List<String> productosCategorias =
                                dao.listarProductosConCategoria();

                        if (productosCategorias.isEmpty()) {
                            System.out.println("No hay productos relacionados con categorias.");
                        } else {
                            for (String producto : productosCategorias) {
                                System.out.println(producto);
                            }
                        }

                        break;

                    case 6:

                        System.out.println("\n--- COMPROBACION JDBC ---");

                        try (Connection con = ConexionBD.getConexion()) {

                            if (con != null && !con.isClosed()) {
                                System.out.println(
                                        "Conexion con MySQL realizada correctamente."
                                );
                            }

                        }

                        break;

                    case 0:

                        System.out.println("\n--- GENERANDO ARCHIVOS ---");

                        try {

                            GeneradorXML.generar(dao, FICHERO_XML);

                            System.out.println(
                                    "XML generado en: "
                                    + FICHERO_XML.toAbsolutePath()
                            );

                            GeneradorJSON.generar(dao, FICHERO_JSON);

                            System.out.println(
                                    "JSON generado en: "
                                    + FICHERO_JSON.toAbsolutePath()
                            );

                        } catch (Exception e) {

                            System.out.println(
                                    "Error al generar los archivos: "
                                    + e.getMessage()
                            );
                        }

                        System.out.println("Hasta pronto!");

                        break;

                    default:

                        System.out.println("Opcion no valida.");

                        break;
                }

            } catch (SQLException e) {

                System.out.println(
                        "Error en la base de datos: " + e.getMessage()
                );

            } catch (java.util.InputMismatchException e) {

                System.out.println(
                        "Error: introduce un valor correcto."
                );

                teclado.nextLine();
                opcion = -1;

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);

        teclado.close();
    }
}
