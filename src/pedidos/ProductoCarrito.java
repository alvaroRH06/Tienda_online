package pedidos;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import productos.ProductoTienda;
/**
 * Representa la vinculación de un producto específico y su cantidad dentro de un carrito de compra.
 */
public class ProductoCarrito implements Serializable{
	private static final long serialVersionUID = 1L;
	private LocalDateTime fechaProductoAñadido;
    private int cantidad;
    private ProductoTienda producto;

    /**
     * Constructor para crear una nueva entrada en el carrito.
     * * @param producto El objeto {@link ProductoTienda} seleccionado.
     * @param cantidad Cantidad de unidades a añadir.
     */
    public ProductoCarrito(ProductoTienda producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.fechaProductoAñadido = LocalDateTime.now();
        
    }
    
    /** @return La fecha en la que se añadió el producto al carrito */
    public LocalDateTime getFechaProductoAñadido() {
    	return this.fechaProductoAñadido;
    }
    
    /** @return La cantidad de unidades solicitadas */
    public int getCantidad() {
    	return this.cantidad;
    }
    
    /** @return El producto asociado a esta entrada */
    public ProductoTienda getProducto() {
    	return this.producto;
    }
    
    /**
     * Gestiona el traspaso de stock disponible a stock reservado en el inventario.
     * * @return  true si hay stock suficiente y se pudo realizar la reserva,false en caso contrario.
     */
    public boolean reservarStock() {
    	if(this.producto.getStock()>=this.cantidad) {
    		this.producto.añadirStockReservado(this.cantidad);
    		this.producto.retirarStock(this.cantidad);
    		return true;
    	}else {
    		return false;
    	}
    }
    /**
     * livera el stock previamente reservado
     */
    public void liverarStock() {
    	this.producto.retirarStockReservado(this.cantidad);
    	this.producto.añadirStock(this.cantidad);
    }
    
    /**
     * Calcula cuántas horas restan antes de que la reserva de stock expire.
     * * @param tiempoLimite El plazo máximo de reserva permitido por la configuración del sistema.
     * @return El número de horas enteras que quedan de reserva. Devuelve 0 si el tiempo ha expirado.
     */
    public int calcularTiempoRestante(int tiempoLimite) {
        LocalDateTime fechaExpiracion = this.fechaProductoAñadido.plusHours(tiempoLimite);
        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), fechaExpiracion);
        
        if (horasRestantes < 0) {
            return 0;
        }
        
        return (int) horasRestantes;
    }
}
