package intercambios;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Representa un intercambio que ha sido aceptado por ambas partes.
 * Gestiona la cita fisica en la tienda, las observaciones del empleado
 * y la confirmacion de que el intercambio se ha completado.
 */
public class IntercambioAceptado implements Serializable{
	private static final long serialVersionUID = 1L;
	private LocalDateTime fechaHoraCitacion;
    private boolean completado;
    private String observaciones;
    private Oferta ofertaAceptada;
    private Intercambio intercambio;

    /**
     * Constructor de IntercambioAceptado.
     * Se crea como no completado y sin observaciones.
     * 
     * @param oferta la oferta que fue aceptada
     * @param intercambio el intercambio al que pertenece
     */
    public IntercambioAceptado(Oferta oferta, Intercambio intercambio) {
        this.completado = false;
        this.observaciones = "";
        this.ofertaAceptada = oferta;
        this.intercambio = intercambio;
    }

    /** 
     * @return la fecha y hora de la cita para realizar el intercambio 
     */
	public LocalDateTime getFechaHoraCitacion() {
		return fechaHoraCitacion;
	}

	/**
	 * Fija la fecha y hora de la cita en la tienda.
	 * No permite fechas anteriores al momento actual.
	 * 
	 * @param fechaHoraCitacion fecha y hora de la cita
	 */
	public void concretarFechaIntercambio(LocalDateTime fechaHoraCitacion) {
		if(fechaHoraCitacion.isBefore(LocalDateTime.now())) {
			return;
		}
		this.fechaHoraCitacion = fechaHoraCitacion;
	}

	/** 
	 * @return true si el intercambio se ha completado en tienda 
	 */
	public boolean getCompletado() {
		return completado;
	}

	/**
	 * Marca el intercambio como completado.
	 * Lo confirma el empleado de valoracion tras supervisar el intercambio en tienda.
	 */
	public void intercambioCompletado() {
		this.completado = true;
	}

	/** 
	 * @return las observaciones del empleado sobre el intercambio 
	 */
	public String getObservaciones() {
		return observaciones;
	}

	/**
	 * Añade las observaciones del empleado que supervisa el intercambio.
	 * 
	 * @param observaciones texto con las observaciones
	 */
	public void añadirObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}
	
	/** 
	 * @return la oferta que fue aceptada 
	 */
	public Oferta getOfertaAceptada() {
		return ofertaAceptada;
	}

	/** 
	 * @param ofertaAceptada nueva oferta aceptada 
	 */
	public void setOfertaAceptada(Oferta ofertaAceptada) {
		this.ofertaAceptada = ofertaAceptada;
	}

	/** 
	 * @return el intercambio al que pertenece 
	 */
	public Intercambio getIntercambio() {
		return intercambio;
	}

	/** 
	 * @param intercambio nuevo intercambio asociado 
	 */
	public void setIntercambio(Intercambio intercambio) {
		this.intercambio = intercambio;
	}
}
