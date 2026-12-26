package notificaciones;

import java.util.Date;
import usuarios.Usuario;
import java.util.UUID;

/**
 * Clase abstracta que define la estructura base y el comportamiento común 
 * de todas las notificaciones del sistema.
 * Gestiona el identificador único (UUID), el estado de lectura y la información básica 
 * del aviso, permitiendo a los usuarios leer, mantener o gestionar sus alertas.
 */
public abstract class Notificacion implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private UUID ID;
    private boolean lectura;
    private String mensaje;
    private String titulo;
    private Date fecha;

    /**
     * Constructor base para la creación de una nueva notificación.
     * Genera automáticamente un identificador único (UUID) y establece 
     * el estado inicial de lectura a "no leída" (false).
     * * @param titulo  El encabezado principal o asunto de la notificación.
     * @param mensaje El cuerpo de texto detallado con la información del aviso.
     * @param fecha   La fecha y hora en la que se registra la alerta.
     */
    public Notificacion(String titulo, String mensaje, Date fecha) {
        this.ID = UUID.randomUUID();
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.lectura = false;
    }
    
    /**
     * Actualiza el estado de la notificación para indicar que el usuario ya la ha revisado.
     */
    public void marcarComoLeida() {
		this.lectura = true;
	}
	
    /**
     * Restaura el estado de la notificación a "no leída" por si el usuario 
     * desea mantenerla destacada para revisarla más tarde.
     */
	public void marcarComoNoLeida() {
		this.lectura = false;
	}
	
	/**
     * Asigna y envía esta notificación a la bandeja de entrada de un usuario específico.
     * * @param u El usuario destinatario de la notificación.
     * @return La propia instancia de la notificación enviada, o null si el usuario no existe.
     */
	public Notificacion mandarNotificaciones(Usuario u) {
		if (u != null) {
			u.crearNotificacion(this);
			return this;
		}
		return null;
	}

    // GETTERS Y SETTERS

	/**
     * @return El identificador único universal (UUID) de la notificación.
     */
	public UUID getID() {
		return ID;
	}

	/**
     * @return true si la notificación ha sido leída, false en caso contrario.
     */
	public boolean getLectura() {
		return lectura;
	}

	/**
     * @return El cuerpo de texto principal de la notificación.
     */
	public String getMensaje() {
		return mensaje;
	}

	/**
     * @return El título o asunto de la notificación.
     */
	public String getTitulo() {
		return titulo;
	}

	/**
     * @return La fecha de creación o envío de la notificación.
     */
	public Date getFecha() {
		return fecha;
	}
}

