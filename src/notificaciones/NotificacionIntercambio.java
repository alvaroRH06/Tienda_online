package notificaciones;

import java.util.Date;
import java.util.List;
import intercambios.Oferta;
import productos.ObjetoIntercambio;

/**
 * Representa una notificación específica enviada a los usuarios involucrados
 * en cualquier tipo de intercambio.
 * Informa de forma dinámica sobre nuevas ofertas recibidas o sobre cambios de estado 
 * (aceptación/rechazo) en ofertas enviadas previamente.
 */
public class NotificacionIntercambio extends Notificacion {
	private static final long serialVersionUID = 1L;	
	private Oferta oferta;

	/**
     * Constructor para generar un aviso relacionado con un intercambio u oferta.
     * Inicializa el aviso con un título y mensaje genéricos que serán sustituidos 
     * por información detallada en el momento de mostrar la notificación.
     * * @param fecha  La fecha y hora de emisión del aviso.
     * @param oferta El objeto Oferta que ha sufrido una modificación o ha sido creado.
     */
	public NotificacionIntercambio(Date fecha, Oferta oferta) {
		super("Actualización de Intercambio", "Hay novedades en tu oferta", fecha);
		
		this.oferta = oferta;
	}

    // GETTERS Y SETTERS
	
	/**
     * Obtiene la oferta asociada a esta notificación.
     * * @return El objeto Oferta vinculado.
     */
	public Oferta getOferta() {
		return oferta;
	}
	
	/**
     * Construye dinámicamente el texto de la notificación analizando el estado de la oferta.
     * Si el estado es "Pendiente", asume que el usuario es el receptor y le informa de los 
     * objetos que le ofrecen. Si el estado es distinto (Aceptado/Rechazado), asume que el 
     * usuario es el ofertor y le informa del resultado de su propuesta.
     * * @return La cadena de texto adaptada para poder mostrarse adecuadamente.
     */
	@Override
	public String toString() {
	    List<ObjetoIntercambio> objetos = oferta.getObjetosOfertados();
	    int cantidadObjetos;
	    
	    if (objetos == null) {
	        cantidadObjetos = 0;
	    } else {
	        cantidadObjetos = objetos.size();
	    }
	    
	    String nombresObjetos = "";

	    if (cantidadObjetos > 0) {
	        for (int i = 0; i < objetos.size(); i++) {
	            nombresObjetos += objetos.get(i).toString(); 
	            
	            if (i < objetos.size() - 1) {
	                nombresObjetos += ", ";
	            }
	        }
	    } else {
	        nombresObjetos = "ningún objeto"; //No debería pasar porque no tiene sentido que no te ofrezcan ningun objeto a cambio.
	    }

	    String estadoActual = oferta.getEstado().toString(); 
	    String nombreObjetoDeseado = oferta.getIntercambio().getObjetoPrincipal().toString();
	    
	    String tituloDinamico = "Oferta " + estadoActual + " por: " + nombreObjetoDeseado;
	    String mensajeDinamico;

	    if (estadoActual.equals("Pendiente")) {
	    	mensajeDinamico = "Has recibido una nueva oferta. Te ofrecen: " + nombresObjetos + ".";
	    } else {
	    	mensajeDinamico = "Tu oferta ofreciendo (" + nombresObjetos + ") ha sido " + estadoActual + ".";
	    }

	    return "=== NOTIFICACIÓN DE INTERCAMBIO ===\n" +
	           "Título: " + tituloDinamico + "\n" +
	           "Descripción: " + mensajeDinamico + "\n" +
	           "Fecha: " + super.getFecha() + "\n" +
	           "===================================";
	}
}
