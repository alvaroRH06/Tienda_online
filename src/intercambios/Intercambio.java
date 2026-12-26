package intercambios;

import java.util.ArrayList;
import java.util.Date;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import enums.EstadoOferta;
import notificaciones.NotificacionIntercambio;
import productos.ObjetoIntercambio;
import usuarios.Cliente;

/**
 * Representa un intercambio publicado por un cliente.
 * El cliente pone un objeto tasado, describe lo que quiere a cambio y fija una fecha de fin.
 * Otros clientes pueden hacer ofertas sobre este intercambio.
 * Los dias de prorroga son configurables por el gestor.
 */
public class Intercambio implements Serializable{
	private static final long serialVersionUID = 1L;
	private ObjetoIntercambio objetoPrincipal;
	private String descripcion;
	private LocalDate fechafin;
	private Cliente dueño;
	private List<Oferta> ofertas;
	private static int diasProrroga = 7;
	private IntercambioAceptado intercambioAceptado;
	private boolean avisoCaducidadEnviado = false;
	
	/**
	 * Constructor de Intercambio.
	 * 
	 * @param objeto objeto que el cliente quiere intercambiar
	 * @param descripcion descripcion de lo que el cliente quiere a cambio
	 * @param fecha fecha limite para recibir ofertas
	 * @param dueño cliente que publica el intercambio
	 */
	public Intercambio(ObjetoIntercambio objeto, String descripcion, LocalDate fecha, Cliente dueño) {
		this.objetoPrincipal = objeto;
		this.descripcion = descripcion;
		this.fechafin = fecha;
		this.dueño = dueño;
		this.ofertas = new ArrayList<>();
		this.intercambioAceptado = null;
	}
	
	/** 
	 * @return el objeto que se quiere intercambiar 
	 */
	public ObjetoIntercambio getObjetoPrincipal() {
		return objetoPrincipal;
	}

	/** 
	 * @param objetoPrincipal nuevo objeto principal 
	 */
	public void setObjetoPrincipal(ObjetoIntercambio objetoPrincipal) {
		this.objetoPrincipal = objetoPrincipal;
	}

	/** 
	 * @return la descripcion de lo que se quiere a cambio 
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/** 
	 * @param descripcion nueva descripcion 
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	/** 
	 * @return la fecha limite del intercambio 
	 */
	public LocalDate getFechafin() {
		return fechafin;
	}

	/** 
	 * @param fechafin nueva fecha limite 
	 */
	public void setFechafin(LocalDate fechafin) {
		this.fechafin = fechafin;
	}

	/** 
	 * @return el cliente que publico el intercambio 
	 */
	public Cliente getDueño() {
		return this.dueño;
	}
	
	/** * @return true si ya se ha enviado el aviso de caducidad, false en caso contrario
	 */
	public boolean isAvisoCaducidadEnviado() {
		return this.avisoCaducidadEnviado;
	}

	/** * @param avisoCaducidadEnviado true para marcar el aviso como enviado, false en caso contrario
	 */
	public void setAvisoCaducidadEnviado(boolean avisoCaducidadEnviado) {
		this.avisoCaducidadEnviado = avisoCaducidadEnviado;
	}
	/** 
	 * @param dueño nuevo dueño del intercambio 
	 */
	public void setDueño(Cliente dueño) {
		this.dueño = dueño;
	}

	/** 
	 * @return la lista de ofertas recibidas 
	 */
	public List<Oferta> getOfertas() {
		return ofertas;
	}
	
	/** 
	 * @return el intercambio aceptado, null si no se ha aceptado ninguna oferta 
	 */
	public IntercambioAceptado getIntercambioAceptado() {
	    return this.intercambioAceptado;
	}
	
	/**
	 * Añade una oferta al intercambio.
	 * No la añade si ya existe o si el valor de la oferta es demasiado bajo
	 * respecto al objeto principal (diferencia mayor a 5).
	 * 
	 * @param oferta oferta a añadir
	 */
	public void añadeOferta(Oferta oferta) {
		if(this.ofertas.contains(oferta) || oferta.calcularPrecioOferta() < this.objetoPrincipal.getPrecio() - 5) {
			return;
		}
		this.ofertas.add(oferta);
		oferta.setIntercambio(this);
		
		NotificacionIntercambio nuevaNoti = new NotificacionIntercambio(new Date(), oferta);
		this.dueño.crearNotificacion(nuevaNoti);
	}
	
	/**
	 * Elimina una oferta del intercambio y desvincula la oferta.
	 * 
	 * @param oferta oferta a eliminar
	 */
	public void eliminaOferta(Oferta oferta) {
		this.ofertas.remove(oferta);
		oferta.setIntercambio(null);
	}
	
	/** @return los dias de prorroga configurados */
	public static int getDiasProrroga() {
		return diasProrroga;
	}

	/**
	 * Cambia los dias de prorroga para todos los intercambios.
	 * Configurable por el gestor.
	 * 
	 * @param dias nuevo numero de dias de prorroga
	 */
	public static void cambiarDiasProrroga(int dias) {
		diasProrroga = dias;
	}
	
	/**
	 * Prorroga el intercambio sumando los dias de prorroga a la fecha actual.
	 * Solo se puede prorrogar si la fecha de fin ya ha pasado.
	 * 
	 * @return true si se prorrogó correctamente, false si aun no ha expirado
	 */
	public boolean prorrogarIntercambio() {
	    if (LocalDate.now().isBefore(this.fechafin)) {
	        return false;
	    }
	    
	    this.fechafin = LocalDate.now().plusDays(diasProrroga);
	    return true;
	}
	
	/**
	 * Acepta una oferta del intercambio.
	 * Al aceptar, se rechazan automaticamente todas las demas ofertas pendientes,
	 * se marcan los objetos como intercambiados y se crea un IntercambioAceptado.
	 * No hace nada si la oferta no pertenece a este intercambio, si ya hay una
	 * oferta aceptada o si la oferta esta rechazada.
	 * 
	 * @param oferta oferta a aceptar
	 */
	public void aceptarOferta(Oferta oferta) {
	    if (!this.ofertas.contains(oferta) || this.intercambioAceptado != null || oferta.getEstado() == EstadoOferta.Rechazada) {
	        return;
	    }
	    
	    oferta.setEstado(EstadoOferta.Aceptada);
	    
	    this.objetoPrincipal.marcarEnIntercambio();
	    
	    NotificacionIntercambio nuevaNoti = new NotificacionIntercambio(new Date(), oferta);
	    oferta.getOfertor().crearNotificacion(nuevaNoti);
	    
	    for (Oferta ofertaesima : this.ofertas) {
	        if (ofertaesima != oferta && ofertaesima.getEstado() == EstadoOferta.Pendiente) {
	            this.rechazarOferta(ofertaesima);
	        }
	    }
	    this.intercambioAceptado = new IntercambioAceptado(oferta, this);
	}
	
	/**
	 * Rechaza una oferta y libera los objetos que estaban ofertados.
	 * No hace nada si la oferta no pertenece a este intercambio.
	 * 
	 * @param oferta oferta a rechazar
	 */
	public void rechazarOferta(Oferta oferta) {
		if(!this.ofertas.contains(oferta)) {
			return;
		}
		oferta.setEstado(EstadoOferta.Rechazada);
		for (ObjetoIntercambio obj : oferta.getObjetosOfertados()) {
	        obj.retirarDeIntercambio();
	    }
		NotificacionIntercambio nuevaNoti = new NotificacionIntercambio(new Date(), oferta);
	    oferta.getOfertor().crearNotificacion(nuevaNoti);
	}
	
	/**
	 * Cancela el intercambio por inactividad.
	 * Rechaza todas las ofertas y libera el objeto principal.
	 */
	public void cancelarIntercambioAutomaticamente() {
		// Hacemos una copia de la lista para evitar errores al ir borrando
		List<Oferta> pendientes = new ArrayList<>(this.ofertas);
		for (Oferta o : pendientes) {
			this.rechazarOferta(o);
		}
		this.objetoPrincipal.retirarDeIntercambio();
	}
}