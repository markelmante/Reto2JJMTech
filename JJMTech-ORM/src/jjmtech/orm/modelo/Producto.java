package jjmtech.orm.modelo;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Entidad Producto -&gt; tabla productos (entidad PRINCIPAL del RETO).
 * <pre>
 *  productos
 *  ------------------------------------------------
 *  id_producto       INT           PK  AUTO_INCREMENT
 *  nombre_producto   VARCHAR(100)  NOT NULL
 *  precio_compra     DECIMAL(10,2)
 *  precio_venta      DECIMAL(10,2)
 *  stock_disponible  INT
 *  stock_minimo      INT
 *  categoria         VARCHAR(100)  (texto antiguo, se conserva)
 *  id_categoria      INT           FK -&gt; categorias(id_categoria)
 * </pre>
 * Producto es el lado PROPIETARIO de la relacion N:1 con Categoria:
 * su tabla es la que tiene la clave ajena id_categoria.
 * <p>
 * Tipos: los DECIMAL se mapean con BigDecimal (no double) para no perder
 * centimos y para que hbm2ddl=validate acepte el tipo de la columna.
 * Usamos Integer en vez de int porque admite null.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // el id lo genera MySQL
    @Column(name = "id_producto")
    private Integer id;

    @Column(name = "nombre_producto", nullable = false, length = 100)
    private String nombre;

    @Column(name = "precio_compra", precision = 10, scale = 2)
    private BigDecimal precioCompra;

    @Column(name = "precio_venta", precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "stock_disponible")
    private Integer stockDisponible;

    @Column(name = "stock_minimo")
    private Integer stockMinimo;

    /**
     * Columna de texto de la estructura inicial (UD3). Se conserva en la BD,
     * pero la relacion de verdad es {@link #categoria}. Se rellena sola en
     * {@link #setCategoria(Categoria)} para que las dos no se contradigan.
     */
    @Column(name = "categoria", length = 100)
    private String categoriaTexto;

    /**
     * En el objeto NO guardamos el numero id_categoria, sino el OBJETO Categoria.
     * LAZY: la categoria solo se carga cuando se usa (o con JOIN FETCH).
     * @JoinColumn indica el nombre de la columna FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    /** JPA necesita un constructor sin parametros (puede ser protected). */
    protected Producto() {
    }

    public Producto(String nombre, BigDecimal precioCompra, BigDecimal precioVenta,
                    Integer stockDisponible, Integer stockMinimo, Categoria categoria) {
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stockDisponible = stockDisponible;
        this.stockMinimo = stockMinimo;
        setCategoria(categoria);
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
    public Integer getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(Integer stockDisponible) { this.stockDisponible = stockDisponible; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }
    public String getCategoriaTexto() { return categoriaTexto; }
    public Categoria getCategoria() { return categoria; }

    /** Cambia la categoria y mantiene sincronizada la columna de texto antigua. */
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
        this.categoriaTexto = (categoria == null) ? null : categoria.getNombre();
    }

    /** true si quedan pocas unidades (stock igual o por debajo del minimo). */
    public boolean bajoMinimo() {
        return stockDisponible != null && stockMinimo != null && stockDisponible <= stockMinimo;
    }

    /**
     * Usa la categoria: la consulta que cargo el producto debe traerla
     * (JOIN FETCH) o el EntityManager tiene que seguir abierto.
     */
    @Override
    public String toString() {
        return String.format("%3d | %-26s | %8s | %8s | %4d | %4d | %s",
                id, nombre, precioCompra, precioVenta, stockDisponible, stockMinimo,
                categoria == null ? "(sin categoria)" : categoria.getNombre());
    }
}
