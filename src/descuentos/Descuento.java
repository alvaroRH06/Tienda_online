package descuentos;

import java.util.Date;
import java.util.List;

import productos.ProductoTienda;

import java.util.ArrayList;

/**
 * Clase abstracta que representa un sistema de descuentos genérico.
 * Define la estructura base para las promociones temporales aplicables a productos
 * de la tienda, permitiendo gestionar periodos de vigencia y descripciones
 * Es la base para implementar tipos como 3x2, rebajas o regalos por umbral
 * 
 */
public abstract class Descuento implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private long id;
    private Date fechaInicio;
    private Date fechaFin;
    private String descripcion ; 
    private List<ProductoTienda> productos;
    
    /**
     * Constructor para inicializar un descuento con sus parámetros básicos.
     * * @param id Identificador único.
     * @param fechaInicio Fecha en la que entra en vigor.
     * @param fechaFin Fecha en la que expira la promoción.
     * @param descripcion Texto informativo del descuento.
     * @param productos Lista inicial de productos a los que se aplica.
     */
    public Descuento(long id, Date fechaInicio, Date fechaFin,String descripcion, List<ProductoTienda> productos) {
        this.id = id;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.descripcion = descripcion;
        this.productos = new ArrayList<>(productos);
    }
    
    /** @return El ID único del descuento */
    public long getID() {
    	return this.id;
    }
    
    /** @return La fecha de inicio de la promoción */
    public Date getFechaInicio() {
    	return this.fechaInicio;
    }
    
    /** @return La fecha de finalización de la promoción */
    public Date getFechaFin() {
    	return this.fechaFin;
    }
    
    /** @return La descripción comercial del descuento */
    public String getDescripcion() {
    	return this.descripcion;
    }
    
    /** @return Lista de productos que disfrutan de la promoción actualmente */
    public List<ProductoTienda> getProductos() {
        return this.productos;
    }
    
    /**
     * Comprueba si el descuento es aplicable en una fecha determinada.
     * * @param fechaActual La fecha que se desea comprobar
     * @return true si la fecha está dentro del plazo, false en caso contrario.
     */
    public boolean estaActivo(Date fechaActual) {
    	return !fechaActual.before(fechaInicio) && !fechaActual.after(fechaFin); 	
    }
    
    /**
     * Añade un nuevo producto a esta promoción.
     * * @param p El producto de la tienda a añadir. No se permiten nulos ni duplicados.
     */
    public void agregarProducto(ProductoTienda p) {
        if (p != null && !this.productos.contains(p)) {
            this.productos.add(p);
        }
    }
    
    /**
     * Método abstracto para calcular el importe a descontar.
     * Cada tipo de descuento (X por Y, Porcentaje, etc.) debe implementar su propia 
     * lógica matemática aquí
     * * @param precioOriginal Precio unitario del producto sin aplicar rebajas.
     * @param cantidad Número de unidades del producto.
     * @return El importe total (en euros) que se debe restar al precio base.
     */
    public abstract double calcularRebaja(double precioOriginal, int cantidad);
    
}
