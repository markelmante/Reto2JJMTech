
package JJMTech;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public final class GeneradorJSON {

    private GeneradorJSON() { }

    public static void generar(ProductosDAO dao, Path destino)
            throws SQLException, IOException {

        JsonObject doc = construirDocumento(dao);
        guardar(doc, destino);
    }

    private static void guardar(JsonObject doc, Path destino)
            throws IOException {

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        Files.writeString(
                destino,
                gson.toJson(doc),
                StandardCharsets.UTF_8
        );
    }

    static JsonObject construirDocumento(ProductosDAO dao)
            throws SQLException {

        JsonObject raiz = new JsonObject();

        // Crear el elemento raíz
        JsonArray productos = new JsonArray();
        raiz.add("Productos", productos);

        // Recorrer todos los productos
        for (Productos producto : dao.listar()) {

            // Crear el elemento Producto
            JsonObject eProducto = new JsonObject();
            productos.add(eProducto);

            // Añadir los datos del producto
            eProducto.addProperty("IdProducto",
                    producto.getIdProducto());

            eProducto.addProperty("NombreProducto",
                    producto.getNombreProducto());

            eProducto.addProperty("PrecioCompra",
                    producto.getPrecioCompra());

            eProducto.addProperty("PrecioVenta",
                    producto.getPrecioVenta());

            eProducto.addProperty("StockDisponible",
                    producto.getStockDisponible());

            eProducto.addProperty("StockMinimo",
                    producto.getStockMinimo());

            eProducto.addProperty("Categoria",
                    producto.getCategoria());
        }

        return raiz;
    }
}
