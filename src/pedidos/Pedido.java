package pedidos;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import enums.EstadoPedido;
import usuarios.Cliente;

/**
 * Representa un pedido finalizado y pagado dentro del sistema.
 * Esta clase almacena la información histórica de una compra, gestiona su estado 
 * de preparación y genera el código único necesario para la recogida física en tienda, 
 * cumpliendo con los requisitos de seguridad y trazabilidad del proyecto.
 */
public class Pedido implements Serializable{
	private static final long serialVersionUID = 1L;
	private UUID id;
    private LocalDateTime fechaPedido;
    private double precioPagado;
    private String codigoRecogida;
    private Cliente comprador;
    private EstadoPedido estado;
    private List<ProductoCarrito> productosComprados;

    /**
     * Constructor para formalizar un nuevo pedido tras un pago exitoso.
     * * @param precioPagado Importe total final de la transacción.
     * @param productosActuales Lista de productos que se encontraban en el carrito al pagar.
     * @param comprador Cliente propietario del pedido, necesario para saber a quien mandar las notificaciones.
     */
    public Pedido(double precioPagado,List<ProductoCarrito> productosActuales, Cliente comprador) {
        this.id = UUID.randomUUID();
        this.fechaPedido = LocalDateTime.now();
        this.precioPagado = precioPagado;
        this.estado = EstadoPedido.pagado;
        this.productosComprados = new ArrayList<>(productosActuales);
        this.comprador = comprador;
        this.generarCodigoRecogida();
        
    }
    
    /** @return El identificador único del pedido */
    public UUID getId() {
    	return this.id;
    }
    
    /** @return La fecha en la que se realizó la compra */
    public LocalDateTime getFechaPedido() {
    	return this.fechaPedido;
    }
    
    /** @return El total de dinero pagado */
    public double getPrecioPagado() {
    	return this.precioPagado;
    }
    
    /** @return El código necesario para recoger el pedido en la tienda física*/
    public String getCodigoRecogida() {
    	return this.codigoRecogida;
    }
    
    /** @return El cliente propietario de dicho pedido*/
    public Cliente getComprador() {
        return this.comprador;
    }
    
    /** @return El estado actual de la gestión del pedido*/
    public EstadoPedido getEstado() {
    	return this.estado;
    }
    
    /** @return La lista de productos incluidos en el pedido comprado */
    public List<ProductoCarrito> getProductosComprados() {
    	return this.productosComprados;
    }
    
    /**
     * Genera un código de recogida estructurado basado en el ID y la fecha.
     */
    public void generarCodigoRecogida() {
    	int year=this.fechaPedido.getYear();
    	int mes=this.fechaPedido.getMonthValue();
    	
    	this.codigoRecogida= "REC-"+this.id.toString().substring(0, 8).toUpperCase()+"-"+mes+year;
    }
    
    /**
     * Actualiza el estado logístico del pedido.
     * * @param nuevo El nuevo EstadoPedido a asignar.
     */
    public boolean actualizarEstadoPedido(EstadoPedido nuevo) {
        if (nuevo == null) {return false;}
        switch (this.estado) {
            case pagado:
                if (nuevo == EstadoPedido.enPreparacion) {
                    this.estado = nuevo;
                    return true;
                }
                break;
            case enPreparacion:
                if (nuevo == EstadoPedido.listo) {
                    this.estado = nuevo;
                    return true;
                }
                break;
            case listo:
                if (nuevo == EstadoPedido.recogido) {
                    this.estado = nuevo;
                    return true;
                }
                break;
            case recogido:
                return false;
            default:
                return false;
        }        
        return false; 
    }
    
}
