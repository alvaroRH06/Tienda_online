package notificaciones;

import java.util.Date;
import intercambios.Intercambio;

public class NotificacionAvisoFinIntercambio extends Notificacion {
	private static final long serialVersionUID = 1L;
	private Intercambio intercambio;

	public NotificacionAvisoFinIntercambio(Date fecha, Intercambio intercambio, boolean cancelado) {
		super(cancelado ? "Intercambio Cancelado" : "Tu intercambio ha finalizado", 
			  cancelado ? "El intercambio de " + intercambio.getObjetoPrincipal().getNombre() + " ha sido cancelado por inactividad tras 7 días." 
					    : "La fecha límite para " + intercambio.getObjetoPrincipal().getNombre() + " ha llegado. Tienes 7 días para aceptar una oferta o prorrogarlo antes de que se cancele automáticamente.", 
			  fecha);
		this.intercambio = intercambio;
	}

	public Intercambio getIntercambio() {
		return intercambio;
	}
}