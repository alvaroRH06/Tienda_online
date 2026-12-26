package productos;

import java.time.LocalDateTime;
import java.util.UUID;

import enums.EstadoObjeto;
import enums.EstadoObjetoMiCartera;
import es.uam.eps.padsof.telecard.FailedInternetConnectionException;
import es.uam.eps.padsof.telecard.InvalidCardNumberException;
import es.uam.eps.padsof.telecard.OrderRejectedException;
import es.uam.eps.padsof.telecard.TeleChargeAndPaySystem;
import usuarios.Cliente;

/**
 * Representa un objeto de segunda mano que un cliente sube a su cartera para intercambiar.
 * Gestiona la tasacion, el estado del objeto y su disponibilidad para intercambios.
 */
public class ObjetoIntercambio extends Producto {
	private static final long serialVersionUID = 1L;	
    private float cuantiaTasacionPagada;
    private boolean enOferta;
    private LocalDateTime fechaTasacion;
    private EstadoObjeto estadoObj;
    private EstadoObjetoMiCartera estadoEnCartera;
    private Cliente usuario;
    private static float comisionActual = 7;

    /**
     * Constructor de ObjetoIntercambio.
     * Se crea sin valorar, sin estar en oferta y con precio 0.
     * 
     * @param ID identificador unico
     * @param nombre nombre del objeto
     * @param descripcion descripcion del objeto
     * @param foto ruta o URL de la foto
     * @param usuario cliente propietario del objeto
     */
    public ObjetoIntercambio(UUID ID, String nombre, String descripcion, String foto, Cliente usuario) {
        super(ID, nombre, descripcion, foto, 0);
        this.cuantiaTasacionPagada = -1;
        this.enOferta = false;
        this.fechaTasacion = null;
        this.estadoObj = EstadoObjeto.NoValorado;
        this.setUsuario(usuario);
        this.estadoEnCartera = EstadoObjetoMiCartera.SinPedirValoracion;
    }
    
    /** 
     * @return true si el objeto esta actualmente en oferta 
     */
    public boolean getEnOferta() {
    	return this.enOferta;
    }
    
    /** 
     * @return el estado fisico del objeto 
     */
    public EstadoObjeto getEstadoObjeto() {
    	return this.estadoObj;
    }
    
    /** 
     * @param estado nuevo estado fisico del objeto
     */
    public void setEstadoObjeto(EstadoObjeto estado) {
    	this.estadoObj = estado;
    	return;
    }

    /** 
     * @return el estado del objeto dentro de la cartera del cliente 
     */
	public EstadoObjetoMiCartera getEstadoEnCartera() {
		return this.estadoEnCartera;
	}

	/** 
	 * @param estadoEnCartera nuevo estado en la cartera 
	 */
	public void setEstadoEnCartera(EstadoObjetoMiCartera estadoEnCartera) {
		this.estadoEnCartera = estadoEnCartera;
	}

	/** 
	 * @return la cuantia pagada por la tasacion, -1 si no se ha solicitado 
	 */
	public float getCuantiaTasacionPagada() {
		return this.cuantiaTasacionPagada;
	}

	/** 
	 * @param cuantiaTasacionPagada nueva cuantia 
	 */
	public void setCuantiaTasacionPagada(float cuantiaTasacionPagada) {
		this.cuantiaTasacionPagada = cuantiaTasacionPagada;
	}

	/** 
	 * @return el cliente propietario del objeto 
	 */
	public Cliente getUsuario() {
		return this.usuario;
	}

	/** 
	 * @param usuario nuevo propietario 
	 */
	public void setUsuario(Cliente usuario) {
		this.usuario = usuario;
	}
	
	/**
     * Registra la solicitud de tasacion del objeto.
     * Cambia el estado en cartera a PendienteValorar.
     * Realiza el cobro de la tasacion y guarda su valor por si cambia en el futuro.
     */
	public void solicitarTasacion() {
		
		String tarjeta = this.usuario.getNumeroTarjeta();

        if (tarjeta == null || !TeleChargeAndPaySystem.isValidCardNumber(tarjeta)) {
            System.err.println("Número de tarjeta no válido.");
            return;
        }
        
        String subject = "Valoracion-" + this.usuario.getID();
		
		try {

            TeleChargeAndPaySystem.charge(tarjeta, subject, -comisionActual, false);
            
            this.cuantiaTasacionPagada = comisionActual;
    		this.estadoEnCartera = EstadoObjetoMiCartera.PendienteValorar;
    		
        } catch (InvalidCardNumberException e) {
            return;
        } catch (FailedInternetConnectionException e) {
            return;
        } catch (OrderRejectedException e) {
        	return;
        }
	}
	
	/**
     * Registra la tasacion realizada por un empleado de valoracion.
     * Asigna el valor tasado como precio, el estado fisico y la fecha de tasacion.
     * 
     * @param valorTasado valor monetario asignado al objeto
     * @param estadoObj estado fisico del objeto tras la valoracion
     */
	public void realizarTasacion(int valorTasado, EstadoObjeto estadoObj) {
		this.setPrecio(valorTasado);
		this.estadoObj = estadoObj;
		this.fechaTasacion = LocalDateTime.now();
		this.estadoEnCartera = EstadoObjetoMiCartera.ValoradoSinIntercambio;
	}
	
	/**
     * Marca el objeto como participante en un intercambio.
     */
	public boolean marcarEnIntercambio() {
	    if (this.estadoEnCartera != EstadoObjetoMiCartera.ValoradoSinIntercambio) {
	        return false;
	    }
	    this.enOferta = true;
	    this.estadoEnCartera = EstadoObjetoMiCartera.Intercambiandose;
	    return true;
	}

	/**
     * Retira el objeto de un intercambio, dejandolo disponible de nuevo.
     */
    public void retirarDeIntercambio() {
        this.enOferta = false;
        this.estadoEnCartera = EstadoObjetoMiCartera.ValoradoSinIntercambio;
    }

    /** 
     * @return la fecha en la que se realizo la tasacion, null si no ha sido tasado 
     */
	public LocalDateTime getFechaTasacion() {
		return fechaTasacion;
	}

	/** 
	 * @param fechaTasacion nueva fecha de tasacion 
	 */
	public void setFechaTasacion(LocalDateTime fechaTasacion) {
		this.fechaTasacion = fechaTasacion;
	}

	/** 
     * @return la comision actual para las tasaciones
     */
	public float getComisionActual() {
		return comisionActual;
	}

	/** 
	 * @param comision nueva comision sobre la tasacion 
	 */
	public void setComisionActual(float comision) {
		comisionActual = comision;
	}
}
