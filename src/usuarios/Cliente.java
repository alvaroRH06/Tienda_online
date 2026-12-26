package usuarios;

import java.util.List;

import productos.Categoria;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import intercambios.Intercambio;
import intercambios.Oferta;
import pedidos.Pedido;
import enums.ENotificaciones;
import enums.EstadoObjetoMiCartera;
import pedidos.Carrito;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;

/**
 * Representa un cliente registrado en el sistema.
 * El cliente puede comprar productos, intercambiar objetos, gestionar su cartera,
 * recibir notificaciones y valorar productos comprados.
 */
public class Cliente extends Usuario {
	private static final long serialVersionUID = 1L;	
	private List<ObjetoIntercambio> cartera;
	private List<Oferta> ofertasRealizadas;
	private List<Oferta> ofertasRecibidas;
	private List<Pedido> pedidosCliente;
	private Carrito carritoCliente;
    private List<Categoria> categoriasDeInteres;
    private List<ENotificaciones> preferenciasNotificaciones;
    private String numeroTarjeta;
    
    /**
     * Constructor de Cliente.
     * Se inicializa con cartera vacia, sin ofertas, sin pedidos y con un carrito nuevo.
     * 
     * @param usuario nombre de usuario
     * @param contraseña contraseña del cliente
     * @param DNI documento de identidad
     * @param ID identificador asignado por el sistema
     * @param fechaCreacion fecha de registro
     */
    public Cliente(String usuario, String contraseña, String DNI, int ID, Date fechaCreacion) {
        super(usuario, contraseña, DNI, ID, fechaCreacion);
        this.cartera = new ArrayList<>(); 
        this.setOfertasRealizadas(new ArrayList<>()); 
        this.setOfertasRecibidas(new ArrayList<>()); 
        this.setPedidosCliente(new ArrayList<>()); 
        this.setCarritoCliente(new Carrito()); 
        this.categoriasDeInteres = new ArrayList<>(); 
        this.setPreferenciasNotificaciones(new ArrayList<>());
    }

    /**
     * Cambia la contraseña del cliente si la antigua es correcta.
     * 
     * @param antigua contraseña actual del cliente
     * @param nueva nueva contraseña
     * @return true si se cambio correctamente, false si la antigua no coincide
     */
    public boolean cambiarContraseña(String antigua, String nueva) {
        String antiguaCifrada = Sistema.cifrarContraseña(antigua);
        if (this.getContraseña() != null && this.getContraseña().equals(antiguaCifrada)) {
            this.setContraseña(Sistema.cifrarContraseña(nueva));
            return true;
        }
        return false;
    }

    /**
     * Retira un objeto de intercambio de la cartera del cliente.
     * 
     * @param o objeto a retirar
     * @return true si se retiro correctamente, false si no existe en la cartera
     */
	public boolean retirarIntercambioDeCartera(ObjetoIntercambio o) {
	    // Busca el objeto y lo retira de la circulación/cartera
	    if (o != null && this.cartera.contains(o)) {
	        return this.cartera.remove(o);
	    }
	    return false;
	}
    
	/**
     * Añade una categoria a las categorias de interes del cliente.
     * No la añade si ya esta o si es null.
     * 
     * @param c categoria a añadir
     * @return true si se añadio, false en caso contrario
     */
	public boolean añadirCategoriaInteres(Categoria c) {
		if (c != null && !this.categoriasDeInteres.contains(c)) {
			return this.categoriasDeInteres.add(c);
	    }
	    return false;
	}
	 
	 /**
	  * Elimina una categoria de las categorias de interes del cliente.
	  * 
	  * @param c categoria a eliminar
	  * @return true si se elimino, false si no existia
	  */
	public boolean eliminarCategoriaInteres(Categoria c) {
	    return this.categoriasDeInteres.remove(c);
	}
	 
	 /**
	  * Añade un objeto de intercambio a la cartera del cliente.
	  * 
	  * @param o objeto a añadir
	  * @param valorar true si se quiere solicitar valoracion al subirlo
	  * @return true si se añadio, false si el objeto es null
	  */
	public boolean añadirProductoCartera(ObjetoIntercambio o, boolean valorar) {
	    if (o == null) {
	        return false;
	    }
	    // Si 'valorar' es true, aqui cambiamos el estado del objeto a "Pendiente de Tasación"
	    // o avisamos supongo al Sistema. De momento, lo añadimos a la lista .
	    return this.cartera.add(o);
	}
	 
	/**
	 * Retira un producto de la cartera del cliente.
	 * 
	 * @param o objeto a retirar
	 * @return true si se retiro, false si no existia
	 */
	public boolean retirarProductoCartera(ObjetoIntercambio o) {
		return this.cartera.remove(o);
	}
	
	/**
	 * Publica un intercambio con un objeto de la cartera del cliente.
	 * El objeto debe estar tasado y no estar en otro intercambio.
	 * 
	 * @param objeto objeto que se quiere intercambiar
	 * @param descripcion descripcion de lo que se quiere a cambio
	 * @param fechaFin fecha limite para recibir ofertas
	 * @return el intercambio creado, null si no se pudo publicar
	 */
	public Intercambio publicarIntercambio(ObjetoIntercambio objeto, String descripcion, LocalDate fechaFin) {
	    if (objeto == null || !this.cartera.contains(objeto)) {
	        return null;
	    }
	    if (objeto.getEstadoEnCartera() != EstadoObjetoMiCartera.ValoradoSinIntercambio) {
	        return null;
	    }
	    
	    objeto.marcarEnIntercambio();
	    Intercambio nuevo = new Intercambio(objeto, descripcion, fechaFin, this);
	    
	    Sistema.getInstancia().notificarNuevoIntercambio(nuevo);
	    Sistema.getInstancia().registrarIntercambio(nuevo); // <--- LÍNEA NUEVA
	    
	    return nuevo;
	}
	
	/**
	 * Realiza una oferta sobre un intercambio de otro cliente.
	 * No permite ofertarse a uno mismo ni usar objetos que no esten en la cartera.
	 * Los objetos deben estar tasados y disponibles.
	 * 
	 * @param intercambio intercambio sobre el que se hace la oferta
	 * @param objetos lista de objetos que se ofrecen a cambio
	 * @return la oferta creada, null si no se pudo realizar
	 */
	public Oferta hacerOferta(Intercambio intercambio, List<ObjetoIntercambio> objetos) {
	    if (intercambio == null || objetos == null || objetos.isEmpty()) {
	        return null;
	    }
	    if (intercambio.getDueño() == this) {
	        return null; // no puedes ofertarte a ti mismo
	    }
	    
	    Oferta oferta = new Oferta(this, intercambio);
	    for (ObjetoIntercambio obj : objetos) {
	        if (this.cartera.contains(obj)) {
	            oferta.añadeObjeto(obj);
	        }
	    }
	    
	    if (oferta.getObjetosOfertados().isEmpty()) {
	        return null;
	    }
	    
	    intercambio.añadeOferta(oferta);
	    this.ofertasRealizadas.add(oferta);
	    return oferta;
	}

	/**
	 * Comprueba si el cliente tiene preferencias de notificaciones configuradas.
	 * 
	 * @return true si tiene alguna preferencia, false en caso contrario
	 */
	public boolean recibirNotificaciones() {
		return this.preferenciasNotificaciones != null && !this.preferenciasNotificaciones.isEmpty();
	}
	 
	/**
	 * Añade un pedido al historial del cliente.
	 * No lo añade si ya existe o si es null.
	 * 
	 * @param p pedido a añadir
	 * @return true si se añadio, false en caso contrario
	 */
	public boolean añadirPedido(Pedido p) {
		if (p != null && !this.pedidosCliente.contains(p)) {
			return this.pedidosCliente.add(p);
		}
		return false;
	}
	
    public boolean revisarYLimpiarCarrito() {
        if (this.carritoCliente != null) {
            return this.carritoCliente.limpiarSiCaducado();
        }
        return false;
    }

    // GETTERS
	
	/**
     * @return la cartera de objetos de intercambio del cliente
     */
    public List<ObjetoIntercambio> getCartera() {
    	return this.cartera;
    }
    
    /**
     * @return las categorias de interes del cliente
     */
    public List<Categoria> getCategoriasDeInteres() {
    	return this.categoriasDeInteres;
    }

    /**
     * @return las preferencias de notificaciones del cliente
     */
	public List<ENotificaciones> getPreferenciasNotificaciones() {
		return this.preferenciasNotificaciones;
	}

	/**
     * @param preferenciasNotificaciones nueva lista de preferencias
     */
	public void setPreferenciasNotificaciones(List<ENotificaciones> preferenciasNotificaciones) {
		this.preferenciasNotificaciones = preferenciasNotificaciones;
	}
	
	/**
     * @param numeroTarjeta el numero de la tarjeta bancaria
     */
	public void setNumeroTarjeta(String numeroTarjeta) {
	    this.numeroTarjeta = numeroTarjeta;
	}

	/**
     * @return el carrito del cliente
     */
	public Carrito getCarritoCliente() {
		return this.carritoCliente;
	}

	/**
     * @param carritoCliente nuevo carrito
     */
	public void setCarritoCliente(Carrito carritoCliente) {
		this.carritoCliente = carritoCliente;
	}

	/**
     * @return la lista de pedidos del cliente
     */
	public List<Pedido> getPedidosCliente() {
		return this.pedidosCliente;
	}

	/**
     * @param pedidosCliente nueva lista de pedidos
     */
	public void setPedidosCliente(List<Pedido> pedidosCliente) {
		this.pedidosCliente = pedidosCliente;
	}

	/**
     * @return las ofertas recibidas en los intercambios del cliente
     */
	public List<Oferta> getOfertasRecibidas() {
		return this.ofertasRecibidas;
	}

	/**
     * @param ofertasRecibidas nueva lista de ofertas recibidas
     */
	public void setOfertasRecibidas(List<Oferta> ofertasRecibidas) {
		this.ofertasRecibidas = ofertasRecibidas;
	}

	/**
     * @return las ofertas realizadas por el cliente
     */
	public List<Oferta> getOfertasRealizadas() {
		return this.ofertasRealizadas;
	}

	/**
     * @param ofertasRealizadas nueva lista de ofertas realizadas
     */
	public void setOfertasRealizadas(List<Oferta> ofertasRealizadas) {
		this.ofertasRealizadas = ofertasRealizadas;
	}

	/**
     * @return el numero de tarjeta del cliente
     */
	public String getNumeroTarjeta() {
		return numeroTarjeta;
	}
}
