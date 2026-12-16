package jjmtech.orm.modelo;

/**
 * Fila del informe "productos por categoria". NO es una entidad: lo crea
 * JPQL con SELECT new y el nombre completo de la clase.
 *
 * @param categoria     nombre de la categoria
 * @param numProductos  numero de productos (COUNT devuelve Long)
 * @param unidades      suma del stock disponible (SUM de Integer devuelve Long)
 */
public record ProductosPorCategoria(String categoria, Long numProductos, Long unidades) {

    @Override
    public String toString() {
        return String.format("%-20s | %3d productos | %5d unidades",
                categoria, numProductos, unidades == null ? 0 : unidades);
    }
}
