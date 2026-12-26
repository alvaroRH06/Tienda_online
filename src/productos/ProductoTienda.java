package productos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Clase abstracta que representa un producto disponible para la venta en la tienda.
 * Extiende Producto añadiendo stock, valoraciones, reseñas y ventas.
 * Las subclases concretas son Comic, Figura, JuegoDeMesa y Pack.
 */
public abstract class ProductoTienda extends Producto {
	private static final long serialVersionUID = 1L;	
    private int stock;
    private int stockReservado;
    private float valoracionMedia;
    private List<Reseña> reseñas;
    private int ventas;

    /**
     * Constructor de ProductoTienda.
     * 
     * @param ID identificador unico del producto
     * @param nombre nombre del producto
     * @param descripcion descripcion del producto
     * @param foto ruta o URL de la foto
     * @param precio precio de venta
     * @param stock unidades disponibles inicialmente
     */
    public ProductoTienda(UUID ID, String nombre, String descripcion, String foto, float precio, int stock) {
        super(ID, nombre, descripcion, foto, precio);
        this.stock = stock;
        this.stockReservado = 0;
        this.valoracionMedia = 0; //limitar a que sea entre 0 y 5 la valoracion
        this.reseñas = new ArrayList<>();
        this.ventas = 0;
    }
    
    /**
     * @return las unidades disponibles en stock
     */
    public int getStock() {
    	return stock;
    }
    
    /**
     * @return las unidades reservadas en carritos de clientes
     */
    public int getStockReservado() {
    	return stockReservado;
    }
    
    /**
     * @return la valoracion media del producto (entre 0 y 5)
     */
    public float getValoracionMedia() {
    	return valoracionMedia;
    }
    
    /**
     * @return la lista de reseñas del producto
     */
    public List<Reseña> getReseñas() {
    	return reseñas;
    }
    
    /**
     * Incrementa el stock del producto.
     * No hace nada si la cantidad es menor o igual a 0.
     * 
     * @param nuevoStock unidades a añadir
     */
    public void añadirStock(int nuevoStock) {
    	if(nuevoStock <= 0){
    		return;
    	}
    	this.stock += nuevoStock;
    }
    
    /**
     * Reduce el stock del producto.
     * No hace nada si la cantidad es menor o igual a 0.
     * 
     * @param stockRetirado unidades a retirar
     */
    public void retirarStock(int stockRetirado) {
    	if(stockRetirado <= 0){
    		return;
    	}
    	this.stock -= stockRetirado;
    }
    
    /**
     * Incrementa el stock reservado (productos en carritos pendientes de pago).
     * No hace nada si la cantidad es menor o igual a 0.
     * 
     * @param nuevoStock unidades reservadas a añadir
     */
    public void añadirStockReservado(int nuevoStock) {
    	if(nuevoStock <= 0){
    		return;
    	}
    	this.stockReservado += nuevoStock;
    }
    
    /**
     * Reduce el stock reservado.
     * No hace nada si la cantidad es menor o igual a 0.
     * 
     * @param stockRetirado unidades reservadas a retirar
     */
    public void retirarStockReservado(int stockRetirado) {
    	if(stockRetirado <= 0){
    		return;
    	}
    	this.stockReservado -= stockRetirado;
    }
    
    /**
     * Registra ventas del producto.
     * No hace nada si la cantidad es menor o igual a 0.
     * 
     * @param cantidad numero de unidades vendidas
     */
    public void añadirVentas(int cantidad) {
    	if(cantidad <= 0){
    		return;
    	}
    	this.ventas += cantidad;
    }
    
    /**
     * @return el numero total de ventas del producto
     */
    public int getVentas() {
    	return this.ventas;
    }
    
    /**
     * Recalcula la valoracion media a partir de todas las reseñas.
     */
    private void calcularValoracion() {
    	float valoracion = 0;
    	
    	for(Reseña res : this.reseñas) {
    		valoracion += res.getPuntuacion();
    	}
    	valoracion /= this.reseñas.size();
    	this.valoracionMedia = valoracion;
    	return;
    }
    
    /**
     * Añade una reseña al producto y recalcula la valoracion media.
     * 
     * @param reseña reseña a añadir
     */
    public void añadirReseña(Reseña reseña) {
    	this.reseñas.add(reseña);
    	this.calcularValoracion();
    }
    
    /**
     * Elimina una reseña del producto y recalcula la valoracion media.
     * 
     * @param reseña reseña a eliminar
     */
    public void eliminarReseña(Reseña reseña) {
    	this.reseñas.remove(reseña);
    	this.calcularValoracion();
    }

}
