package intercambios;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import enums.EstadoOferta;
import productos.ObjetoIntercambio;
import usuarios.Cliente;

/**
 * Representa una oferta que un cliente hace sobre un intercambio publicado.
 * La oferta contiene uno o mas objetos tasados que el ofertor propone a cambio
 * del objeto principal del intercambio.
 * Se puede aceptar, rechazar o cancelar.
 */
public class Oferta implements Serializable{
	private static final long serialVersionUID = 1L;
    private EstadoOferta estado;
    private Cliente ofertor;
    private List<ObjetoIntercambio> objetosOfertados;
    private Intercambio intercambio;

    /**
     * Constructor de Oferta.
     * Se crea con estado Pendiente y sin objetos ofertados.
     * 
     * @param ofertor cliente que realiza la oferta
     * @param intercambio intercambio sobre el que se hace la oferta
     */
    public Oferta(Cliente ofertor, Intercambio intercambio) {
        this.estado = EstadoOferta.Pendiente;
        this.ofertor = ofertor;
        this.objetosOfertados = new ArrayList<>();
        this.intercambio = intercambio;
    }

    /** 
     * @return el estado actual de la oferta 
     */
	public EstadoOferta getEstado() {
		return this.estado;
	}

	/** 
	 * @param estado nuevo estado de la oferta 
	 */
	public void setEstado(EstadoOferta estado) {
		this.estado = estado;
	}

	/** 
	 * @return el cliente que hizo la oferta 
	 */
	public Cliente getOfertor() {
		return this.ofertor;
	}

	/** 
	 * @param ofertor nuevo ofertor 
	 */
	public void setOfertor(Cliente ofertor) {
		this.ofertor = ofertor;
	}

	/** 
	 * @return la lista de objetos que se ofrecen a cambio 
	 */
	public List<ObjetoIntercambio> getObjetosOfertados() {
		return this.objetosOfertados;
	}

	/** 
	 * @return el intercambio al que pertenece la oferta 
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
	
	/**
	 * Añade un objeto a la oferta y lo marca como en intercambio.
	 * No lo añade si ya esta en la oferta o si el objeto ya esta en otro intercambio.
	 * 
	 * @param objeto objeto a añadir a la oferta
	 */
	public void añadeObjeto(ObjetoIntercambio objeto) {
		if(this.objetosOfertados.contains(objeto) || objeto.getEnOferta()) {
			return;
		}
		this.objetosOfertados.add(objeto);
		objeto.marcarEnIntercambio();
	}
	
	/**
	 * Elimina un objeto de la oferta y lo libera para otros intercambios.
	 * No hace nada si el objeto no esta en la oferta.
	 * 
	 * @param objeto objeto a eliminar de la oferta
	 */
	public void eliminaObjeto(ObjetoIntercambio objeto) {
		if(!this.objetosOfertados.contains(objeto)) {
			return;
		}
		this.objetosOfertados.remove(objeto);
		objeto.retirarDeIntercambio();
	}
	
	/**
	 * Calcula el valor total de la oferta sumando los precios (valores tasados)
	 * de todos los objetos ofertados.
	 * 
	 * @return el valor total de la oferta
	 */
	public double calcularPrecioOferta() {
		double precio = 0;
		for(ObjetoIntercambio obj : this.objetosOfertados) {
			precio += obj.getPrecio();
		}
		return precio;
	}
}