package recomendaciones;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.Producto;
import usuarios.Cliente;

/**
 * Clase encargada de coordinar y filtrar las sugerencias personalizadas para los clientes.
 */
public class GestorRecomendaciones implements Serializable{
	private static final long serialVersionUID = 1L;
	private static int maxRecomendaciones;
    private List<Recomendacion> estrategias;
    
    private static GestorRecomendaciones instancia;
	
    /**
     * Constructor privado para evitar instanciación externa.
     * Inicializa el sistema con un límite por defecto de 7 recomendaciones.
     */
	private GestorRecomendaciones() {
		maxRecomendaciones = 7;
        this.estrategias = new ArrayList<>();
    }
	
	/**
     * Proporciona acceso a la instancia única del gestor.
     * @return La instancia de GestorRecomendaciones.
     */
	public static GestorRecomendaciones getInstancia() {
        if (instancia == null) {
            instancia = new GestorRecomendaciones();
        }
        return instancia;
    }
	
	/**
     * Permite al perfil de Gestor modificar el número de recomendaciones visibles
     * @param nuevo El nuevo límite de productos a mostrar.
     * @return true tras realizar la actualización.
     */
	public boolean cambiarNumRecomendaciones(int nuevo) {
		maxRecomendaciones=nuevo;
		return true;
	}
	
	/**
     * Genera la lista final de productos recomendados para un cliente específico.
     * @param c El cliente para el que se calculan las sugerencias.
     * @return Lista de productos filtrada y limitada por {@code maxRecomendaciones}.
     */
	public List<Producto> generarRecomendaciones(Cliente c) {
        List<Producto> todasRecomendaciones = new ArrayList<>();

        for (Recomendacion r : estrategias) {
            todasRecomendaciones.addAll(r.recomendar(c));
        }

        List<Producto> filtradas = aplicarFiltros(todasRecomendaciones, c);

        if (filtradas.size() > maxRecomendaciones) {
            return filtradas.subList(0, maxRecomendaciones);
        }

        return filtradas;
    }
	
	/**
     * Aplica restricciones sobre la lista bruta de recomendaciones.
     * @param lista Conjunto de productos sugeridos por las estrategias.
     * @param c El cliente destinatario para validar su historial y carrito.
     * @return Lista de productos listos para ser mostrados tras el filtrado.
     */
	private List<Producto> aplicarFiltros(List<Producto> lista, Cliente c) {
	    Set<Producto> sinDuplicados = new LinkedHashSet<>(lista);
	    
	   List<Producto> filtrada = new ArrayList<>();

	    for (Producto p : sinDuplicados) {
	       boolean enCarrito = false;
	        for (ProductoCarrito pc : c.getCarritoCliente().getProductos()) {
	            if (pc.getProducto().equals(p)) {
	                enCarrito = true;
	                break;
	            }
	        }
	      
	        boolean yaComprado = false;
	        for (Pedido ped : c.getPedidosCliente()) {
	            for (ProductoCarrito pc : ped.getProductosComprados()) {
	                if (pc.getProducto().equals(p)) {
	                    yaComprado = true;
	                    break;
	                }
	            }
	        }

	        if (!enCarrito && !yaComprado) {
	            filtrada.add(p);
	        }
	    }
	    
	    return filtrada;
	}
	
	/**
     * Registra una nueva estrategia de recomendación en el motor.
     * @param r La instancia de la estrategia a incorporar.
     */
	public void añadirEstrategia(Recomendacion r) {
        this.estrategias.add(r);
    }
	
	public static int getMaxRecomendaciones() {
		return maxRecomendaciones;
	}
}
