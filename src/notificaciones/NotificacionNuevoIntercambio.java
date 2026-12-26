package notificaciones;

import java.util.Date;
import intercambios.Intercambio;

/**
 * Notificación dirigida a los clientes interesados cuando se publica 
 * un nuevo objeto para intercambiar en el sistema.
 */
public class NotificacionNuevoIntercambio extends Notificacion {
	private static final long serialVersionUID = 1L;
	private Intercambio intercambio;

	public NotificacionNuevoIntercambio(Date fecha, Intercambio intercambio) {
		super("Nuevo Intercambio de tu interés", 
			  "El usuario " + intercambio.getDueño().getUsuario() + " ha publicado un " + intercambio.getObjetoPrincipal().getNombre(), 
			  fecha);
		this.intercambio = intercambio;
	}

	public Intercambio getIntercambio() {
		return intercambio;
	}

	@Override
	public String toString() {
		return "=== NUEVO INTERCAMBIO ===\n" +
			   "Título: " + super.getTitulo() + "\n" +
			   "Descripción: " + super.getMensaje() + ". ¡Ofertale antes del " + intercambio.getFechafin() + "!\n" +
			   "Fecha: " + super.getFecha() + "\n" +
			   "=========================";
	}
}