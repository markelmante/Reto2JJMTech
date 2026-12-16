package jjmtech.orm.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Entidad Categoria -&gt; tabla categorias.
 * <pre>
 *  categorias
 *  ------------------------------------------------
 *  id_categoria      INT          PK  AUTO_INCREMENT
 *  nombre_categoria  VARCHAR(100) NOT NULL  UNIQUE
 * </pre>
 * Es el lado INVERSO (1) de la relacion 1:N con Producto:
 * la clave ajena id_categoria esta en la tabla productos.
 */
@Entity                                   // esta clase se guarda en la BD
@Table(name = "categorias")               // ...en la tabla categorias
public class Categoria {

    @Id                                   // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT de MySQL
    @Column(name = "id_categoria")        // el atributo y la columna se llaman distinto
    private Integer id;

    @Column(name = "nombre_categoria", nullable = false, length = 100, unique = true)
    private String nombre;

    /**
     * Lado INVERSO de la relacion: los productos de esta categoria.
     * mappedBy = "categoria" -&gt; el ATRIBUTO de Producto que tiene la clave ajena
     * (no la columna id_categoria).
     * Es LAZY por defecto: solo se carga si se recorre con el EntityManager abierto.
     */
    @OneToMany(mappedBy = "categoria")
    private List<Producto> productos = new ArrayList<>();

    /** JPA necesita un constructor sin parametros (puede ser protected). */
    protected Categoria() {
    }

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<Producto> getProductos() { return productos; }

    /** OJO: no incluye 'productos' (es LAZY y podria no estar cargado). */
    @Override
    public String toString() {
        return String.format("%3d | %s", id, nombre);
    }
}
