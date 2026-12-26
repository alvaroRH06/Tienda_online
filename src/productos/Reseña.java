package productos;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Representa una reseña que un cliente hace sobre un producto de la tienda.
 * Incluye una puntuacion (de 1 a 5) y un comentario.
 * La fecha se registra automaticamente al crear la reseña.
 */
public class Reseña implements Serializable{
	private static final long serialVersionUID = 1L;
	private int puntuacion;
    private String comentario;
    private LocalDateTime fechaComentario;

    /**
     * Constructor de Reseña.
     * La fecha se asigna automaticamente al momento de creacion.
     * 
     * @param puntuacion puntuacion del producto (de 1 a 5)
     * @param comentario texto del comentario
     */
    public Reseña(int puntuacion, String comentario) {
        if(puntuacion <= 5 && puntuacion >= 1) {
        	this.puntuacion = puntuacion; 
        }else {
        	this.puntuacion = 5; // si se pone mal la puntuacion se autorrellenara como 5 estrellas
        }
        this.comentario = comentario;
        this.fechaComentario = LocalDateTime.now();
    }

    /** 
     * @return la puntuacion de la reseña 
     */
	public int getPuntuacion() {
		return this.puntuacion;
	}
	
	/** 
	 * @return el texto del comentario 
	 */
	public String getComentario() {
		return this.comentario;
	}
	
	/** 
	 * @return la fecha y hora en la que se creo la reseña 
	 */
	public LocalDateTime getFechaComentario() {
		return this.fechaComentario;
	}
	
	/** 
	 * @param puntuacion nueva puntuacion 
	 */
	public void setPuntuacion(int puntuacion) {
		this.puntuacion = puntuacion;
	}
}
