package jjmtech.orm.modelo;

import java.math.BigDecimal;

/**
 * Datos de un producto que todavia no existe (sin id ni categoria).
 * Se usa en la operacion transaccional
 * {@code TiendaService.altaCategoriaConProductos(...)}: la categoria se crea
 * en la misma transaccion y se asigna despues.
 */
public record NuevoProducto(String nombre, BigDecimal precioCompra, BigDecimal precioVenta,
                            Integer stockDisponible, Integer stockMinimo) {
}
