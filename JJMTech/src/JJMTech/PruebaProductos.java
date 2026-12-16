
package JJMTech;

import java.sql.SQLException;
import java.util.List;

public class PruebaProductos {

    public static void main(String[] args) {

        ProductosDAO dao = new ProductosDAO();

        try {

            // Crear un producto nuevo
            Productos p = new Productos(
                "Camiseta",
                8.50,
                19.99,
                50,
                5,
                "Ropa deportiva"
            );

            // Insertar producto
            dao.insertar(p);

            System.out.println("Producto insertado correctamente.");

            // Consultar productos
            List<Productos> lista = dao.listar();

            System.out.println("\nLISTADO DE PRODUCTOS");
            System.out.println("---------------------------------------------");

            for (Productos producto : lista) {
                System.out.println(producto);
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
