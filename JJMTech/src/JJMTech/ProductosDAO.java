
package JJMTech;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona las operaciones de acceso a la base de datos.
 */
public class ProductosDAO {


    public void insertar(Productos p) throws SQLException {

        String sql = "INSERT INTO productos "
                + "(nombre_producto, precio_compra, precio_venta, "
                + "stock_disponible, stock_minimo, categoria, id_categoria) "
                + "VALUES (?, ?, ?, ?, ?, ?, "
                + "(SELECT id_categoria FROM categorias "
                + "WHERE nombre_categoria = ?))";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombreProducto());
            ps.setDouble(2, p.getPrecioCompra());
            ps.setDouble(3, p.getPrecioVenta());
            ps.setInt(4, p.getStockDisponible());
            ps.setInt(5, p.getStockMinimo());
            ps.setString(6, p.getCategoria());
            ps.setString(7, p.getCategoria());

            ps.executeUpdate();

            System.out.println("Producto insertado correctamente.");
        }
    }

    public List<Productos> listar() throws SQLException {

        List<Productos> lista = new ArrayList<>();

        String sql = "SELECT * FROM productos";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Productos p = new Productos(
                        rs.getInt("id_producto"),
                        rs.getString("nombre_producto"),
                        rs.getDouble("precio_compra"),
                        rs.getDouble("precio_venta"),
                        rs.getInt("stock_disponible"),
                        rs.getInt("stock_minimo"),
                        rs.getString("categoria")
                );

                lista.add(p);
            }
        }

        return lista;
    }

    public Productos buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM productos WHERE id_producto = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Productos(
                            rs.getInt("id_producto"),
                            rs.getString("nombre_producto"),
                            rs.getDouble("precio_compra"),
                            rs.getDouble("precio_venta"),
                            rs.getInt("stock_disponible"),
                            rs.getInt("stock_minimo"),
                            rs.getString("categoria")
                    );
                }
            }
        }

        return null;
    }


    public List<Productos> buscarPorNombre(String nombre)
            throws SQLException {

        List<Productos> lista = new ArrayList<>();

        String sql = "SELECT * FROM productos "
                + "WHERE nombre_producto LIKE ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Productos p = new Productos(
                            rs.getInt("id_producto"),
                            rs.getString("nombre_producto"),
                            rs.getDouble("precio_compra"),
                            rs.getDouble("precio_venta"),
                            rs.getInt("stock_disponible"),
                            rs.getInt("stock_minimo"),
                            rs.getString("categoria")
                    );

                    lista.add(p);
                }
            }
        }

        return lista;
    }


    public List<String> listarProductosConCategoria()
            throws SQLException {

        List<String> lista = new ArrayList<>();

        String sql = "SELECT p.id_producto, p.nombre_producto, "
                + "p.precio_venta, p.stock_disponible, "
                + "c.nombre_categoria "
                + "FROM productos p "
                + "INNER JOIN categorias c "
                + "ON p.id_categoria = c.id_categoria";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String producto = String.format(
                        "ID: %d | Producto: %s | Precio: %.2f | "
                        + "Stock: %d | Categoría: %s",
                        rs.getInt("id_producto"),
                        rs.getString("nombre_producto"),
                        rs.getDouble("precio_venta"),
                        rs.getInt("stock_disponible"),
                        rs.getString("nombre_categoria")
                );

                lista.add(producto);
            }
        }

        return lista;
    }
}
