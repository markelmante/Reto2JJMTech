package jjmtech.orm.servicio;

/**
 * Error de NEGOCIO: la operacion no se puede hacer porque incumple una regla
 * de la tienda (el producto no existe, no hay stock suficiente, el precio de
 * venta es menor que el de compra...).
 * <p>
 * Es una RuntimeException: si se lanza dentro de una transaccion, el
 * catch (RuntimeException e) del servicio hace rollback.
 */
public class TiendaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TiendaException(String mensaje) {
        super(mensaje);
    }
}
