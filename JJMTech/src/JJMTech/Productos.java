
package JJMTech;

/**
 * Representa una fila de la tabla Productos.
 */
public class Productos {

    private int idProducto;           
    private String nombreProducto;
    private double precioCompra;
    private double precioVenta;
    private int stockDisponible;
    private int stockMinimo;
    private String categoria;

    
    public Productos(String nombreProducto,double precioCompra, double precioVenta,int stockDisponible,int stockMinimo,String categoria) {
        this(0, nombreProducto, precioCompra, precioVenta,
             stockDisponible, stockMinimo, categoria);
    }

    public Productos(int idProducto, String nombreProducto,
                     double precioCompra, double precioVenta,
                     int stockDisponible, int stockMinimo,
                     String categoria) {

        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stockDisponible = stockDisponible;
        this.stockMinimo = stockMinimo;
        this.categoria = categoria;
    }

    public int getIdProducto() {return idProducto; }

    public String getNombreProducto() { return nombreProducto; }


    public double getPrecioCompra() { return precioCompra; }

    public double getPrecioVenta() { return precioVenta; }

    public int getStockDisponible() { return stockDisponible; }

    public int getStockMinimo() { return stockMinimo; }

    public String getCategoria() { return categoria; }


@Override
public String toString() {
    return String.format(
        "%3d | %-26s | %8.2f | %8.2f | %4d | %4d | %-20s",
        idProducto,
        nombreProducto,
        precioCompra,
        precioVenta,
        stockDisponible,
        stockMinimo,
        categoria
    );
}
}

