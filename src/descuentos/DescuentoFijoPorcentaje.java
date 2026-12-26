package descuentos;

import java.util.Date;
import java.util.List;

import productos.ProductoTienda;

/**
 * Implementación de descuento que permite aplicar una rebaja con un valor fijo 
 * o un porcentaje sobre el precio original. 
 */
public class DescuentoFijoPorcentaje extends Descuento {
	private static final long serialVersionUID = 1L;	
	private int valorDescuento;
    private boolean esFijo; // true para descuento fijo, false = para descuento por porcentaje

    /**
     * Constructor completo para crear una promoción de rebaja fija o porcentual. 
     * * @param id Identificador único de la promoción.
     * @param fechaInicio Fecha de activación del descuento. 
     * @param fechaFin Fecha de expiración del descuento.
     * @param descripcion Texto comercial informativo.
     * @param productos Lista de productos a los que afecta inicialmente.
     * @param valor Valor del descuento. 
     * @param esFijo Boleano: true para fijo, false para porcentaje. 
     */
    public DescuentoFijoPorcentaje(long id, Date fechaInicio, Date fechaFin,String descripcion,List<ProductoTienda> productos , int valor, boolean esFijo) {
        super(id, fechaInicio, fechaFin,descripcion,productos);
        this.valorDescuento = valor;
        this.esFijo = esFijo;
    }
    
    /** @return El valor nominal del descuento asignado */
    public int getValorDescuento() {
    	return this.valorDescuento;
    }
    
    /** @return true si el descuento es fijo, false si es un porcentaje */
    public boolean getEsFijo() {
    	return this.esFijo;
    }
    
    /**
     * Calcula la cantidad total a rebajar basándose en el tipo de descuento configurado. 
     * * @param precioOriginal Precio unitario actual del producto. 
     * @param cantidad Número de unidades sobre las que aplicar la rebaja.
     * @return El importe total en euros que se descontará de la compra. 
     */
    @Override
    public double calcularRebaja(double precioOriginal, int cantidad) {
        double totalSinDescuento = precioOriginal * cantidad;
        if (this.esFijo) {
            return Math.min(this.valorDescuento * cantidad, totalSinDescuento);
        } else {
            return totalSinDescuento * (this.valorDescuento / 100.0);
        }
    }   
}
