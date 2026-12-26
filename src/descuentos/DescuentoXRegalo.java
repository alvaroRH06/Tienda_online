package descuentos;

import java.util.Date;
import java.util.List;

import productos.ProductoTienda;

/**
 * Implementación de descuento que otorga un producto físico gratuito.
 */
public class DescuentoXRegalo extends Descuento {
	private static final long serialVersionUID = 1L;	
	private ProductoTienda productoRegalado;
	
	/**
     * Constructor para un descuento por regalo de producto.
     * * @param id Identificador único de la promoción
     * @param fechaInicio Fecha de activación del descuento
     * @param fechaFin Fecha de finalización de la oferta
     * @param descripcion Explicación comercial de la promoción
     * @param productos Lista de productos cuya compra activa el derecho al regalo.
     * @param productoRegalado El objeto Producto que se regala al cliente.
     */
    public DescuentoXRegalo(long id, Date fechaInicio, Date fechaFin,String descripcion,List<ProductoTienda> productos, ProductoTienda productoRegalado) {
        super(id, fechaInicio, fechaFin,descripcion,productos);
        this.productoRegalado = productoRegalado;
    }
    
    /** * @return El producto que el cliente recibirá gratuitamente.*/
    public ProductoTienda getProductoRegalado() {
    	return this.productoRegalado;
    }
    
    /**
     * Calcula el ahorro económico que supone el regalo para el pedido.
     * * @param precioOriginal Precio unitario del producto que dispara la oferta.
     * @param cantidad Unidades adquiridas del producto en promoción.
     * @return El valor monetario del producto regalado. Retorna 0.0 si no hay producto asignado.
     */
    @Override
    public double calcularRebaja(double precioOriginal, int cantidad) {
    	if(this.productoRegalado!= null) {
    		return (double) this.productoRegalado.getPrecio();
    	}else{
    		return 0.0;
    	}
        
    }
}
