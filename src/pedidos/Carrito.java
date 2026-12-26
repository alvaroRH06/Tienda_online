package pedidos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import descuentos.Descuento;
import productos.ProductoTienda;
import usuarios.Cliente;
import es.uam.eps.padsof.telecard.OrderRejectedException;
import es.uam.eps.padsof.telecard.TeleChargeAndPaySystem;

/**
 * Representa el contenedor temporal de productos seleccionados por un cliente antes de su compra.
 * Esta clase gestiona la lista de ProductoCarrito, calcula los importes totales 
 * y aplica la lógica de descuentos del sistema. Según los requisitos, permite configurar 
 * el tiempo de reserva de stock (por defecto 48 horas).
 */
public class Carrito implements Serializable{
	private static final long serialVersionUID = 1L;
	private static int tiempoReserva = 48; //horas
    private List<ProductoCarrito> productos;

    /**
     * Constructor que inicializa un carrito vacío.
     */
    public Carrito() {
        this.productos = new ArrayList<>();
    }	
    
    /**
     * Añade una entrada de producto al carrito.
     * * @param producto La instancia de ProductoCarrito a añadir.
     * @return true si se añadió correctamente, false si el parámetro es nulo.
     */
    public boolean añadirProducto(ProductoCarrito producto){
    	if(producto==null) {
    		return false;
    	}
    	producto.reservarStock();
    	return this.productos.add(producto);
    }
    
    /**
     * Elimina un producto específico del carrito.
     * * @param p El producto a eliminar.
     * @return  true si el producto existía y fue eliminado.
     */
    public boolean eliminarProductoCarrito(ProductoCarrito p) {
    	p.liverarStock();
        return this.productos.remove(p);
    }
    
    /**
     * Elimina todos los productos del carrito actual.
     * * @return Siempre true tras limpiar la lista.
     */
    public boolean vaciarCarrito() {
        this.productos.clear();
        return true;
    }
    
    /**
     * Calcula la rebaja total aportada por un descuento específico sobre los productos del carrito.
     * * @param d El objeto Descuento a evaluar.
     * @return El importe total ahorrado con dicho descuento.
     */
    public double calcularDescuento(Descuento d) {
        double rebajaTotal = 0;
        for (ProductoCarrito pc : this.productos) {
            if (d.getProductos().contains(pc.getProducto())) {
                rebajaTotal += d.calcularRebaja(pc.getProducto().getPrecio(), pc.getCantidad());
            }
        }
        return rebajaTotal;
    }

    /**
     * Calcula el precio bruto total de los productos en el carrito sin aplicar descuentos.
     * * @return Suma de (precio unitario * cantidad) de todos los productos.
     */
    public double calcularPrecio() {
        double total = 0;
        for (ProductoCarrito pc : this.productos) {
            total += pc.getProducto().getPrecio() * pc.getCantidad();
        }
        return total;
    }

    /**
     * Formaliza la transacción convirtiendo el carrito en un  Pedido.
     * * @param descuentosActivos Lista de descuentos vigentes en el sistema proporcionada por el gestor.
     * @param descuentosActivos Lista de descuentos vigentes en el sistema proporcionada por el gestor.
     * @return Un nuevo objeto Pedido pagado, o null si el carrito estaba vacío.
     */
    public Pedido realizarCompra(Cliente cliente, List<Descuento> descuentosActivos) {
    	if (this.productos.isEmpty()) return null;
    	
    	String tarjeta = cliente.getNumeroTarjeta();

        if (tarjeta == null || !TeleChargeAndPaySystem.isValidCardNumber(tarjeta)) {
            System.err.println("Número de tarjeta no válido.");
            return null;
        }

        double precioBase = this.calcularPrecio();
        double ahorro = this.calcularTodosLosDescuentos(descuentosActivos);
        double precioFinal = precioBase - ahorro;
        
        String subject = "Pedido-" + cliente.getID();
        
        try {

            TeleChargeAndPaySystem.charge(tarjeta, subject, -precioFinal, false);
            
            
            for (ProductoCarrito pc : this.productos) {
                ProductoTienda p = pc.getProducto();
                int cant = pc.getCantidad();
                
                p.añadirVentas(cant);                  
                p.retirarStockReservado(cant);  
            }
            
            Pedido nuevoPedido = new Pedido(precioFinal, this.productos,cliente);
            this.vaciarCarrito();
            
            return nuevoPedido;

        } catch (OrderRejectedException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Permite modificar el periodo de reserva de stock del carrito a nivel global.
     * * @param horas Nuevo tiempo de reserva en horas (debe ser mayor a 0).
     * @return true si se actualizó el tiempo, false en caso contrario.
     */
    public static boolean cambiarTiempoReservaCarrito(int horas) {
        if (horas > 0) {
            tiempoReserva = horas;
            return true;
        }
        return false;
    }
    
    /**
     * Evalúa y suma el ahorro total aplicable mediante todos los descuentos vigentes en la fecha actual.
     * * @param descuentosSistema Lista completa de descuentos registrados.
     * @return Importe total a descontar del precio base del carrito.
     */
    public double calcularTodosLosDescuentos(List<Descuento> descuentosSistema) {
        double ahorroTotal = 0;
        for (Descuento d : descuentosSistema) {
            if (d.estaActivo(java.util.Date.from(java.time.Instant.now()))) {
                
                for (ProductoCarrito pc : this.productos) {
                    if (d.getProductos().contains(pc.getProducto())) {
                        ahorroTotal += d.calcularRebaja(pc.getProducto().getPrecio(), pc.getCantidad());
                    }
                }
            }
        }
        return ahorroTotal;
    }

    /** @return El tiempo de reserva de stock actual en horas. */
    public static int getTiempoReserva() {
        return tiempoReserva;
    }

    /** @return Una copia de la lista de productos del carrito para proteger el encapsulamiento. */
    public List<ProductoCarrito> getProductos() {
        return new ArrayList<>(this.productos);
    }
    
    /**
     * Revisa si los productos del carrito han caducado. Si es el caso, devuelve el stock
     * a la tienda y vacía el carrito.
     * @return true si el carrito caducó y se vació, false si sigue sin haber sobrepasado el límite de caducidad.
     */
    public boolean limpiarSiCaducado() {
        if (this.productos.isEmpty()) {
            return false;
        }

        boolean caducado = false;
        
        for (ProductoCarrito pc : this.productos) {
            if (pc.calcularTiempoRestante(tiempoReserva) <= 0) {
                pc.getProducto().retirarStockReservado(pc.getCantidad());
                pc.getProducto().añadirStock(pc.getCantidad());
                caducado = true;
            }
        }

        if (caducado) {
            this.vaciarCarrito();
            return true;
        }
        
        return false;
    }
}
