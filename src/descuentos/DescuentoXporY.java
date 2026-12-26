package descuentos;

import java.util.Date;
import java.util.List;

import productos.ProductoTienda;

/**
 * Implementación de descuento de tipo promocional "X por Y" 
 */
public class DescuentoXporY extends Descuento {
	private static final long serialVersionUID = 1L;	
	private int x;
    private int y;

    /**
     * Constructor para un descuento de tipo X por Y.
     * * @param id Identificador único de la promoción
     * @param fechaInicio Fecha en la que comienza la vigencia del descuento
     * @param fechaFin Fecha en la que termina la vigencia del descuento
     * @param descripcion Texto informativo sobre la promoción
     * @param productos Lista de productos de la tienda afectados por esta oferta
     * @param x Cantidad de unidades necesarias para aplicar el descuento.
     * @param y Cantidad de unidades que se cobran al cliente.
     */
    public DescuentoXporY(long id, Date fechaInicio, Date fechaFin,String descripcion,List<ProductoTienda> productos, int x, int y) {
        super(id, fechaInicio, fechaFin,descripcion,productos);
        this.x = x;
        this.y = y;
    }
    
    /** @return La cantidad de unidades de la promoción (X) */
    public int getX() {
    	return this.x;
    }
    
    /** @return La cantidad de unidades que se pagan (Y) */
    public int getY() {
    	return this.y;
    }
    
    /**
     * Calcula el ahorro total basado en el número de unidades gratuitas obtenidas.
     * * @param precioOriginal Precio unitario del producto sin rebajas aplicadas.
     * @param cantidad Número total de unidades de este producto en el carrito.
     * @return El importe total en euros que se descuenta del precio base del pedido.
     */
    @Override
    public double calcularRebaja(double precioOriginal, int cantidad) {
        int gruposCompletos = cantidad / this.x;
        int unidadesGratis = gruposCompletos * (this.x - this.y);
        return unidadesGratis * precioOriginal;
    }
}
