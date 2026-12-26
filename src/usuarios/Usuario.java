package usuarios;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import notificaciones.Notificacion;

/**
 * Clase abstracta que representa un usuario del sistema.
 * Sirve como clase base para Cliente, Empleado y Gestor.
 * Todos los usuarios tienen nombre de usuario, contraseña, DNI, ID y notificaciones.
 */
public abstract class Usuario implements java.io.Serializable{
	private static final long serialVersionUID = 1L;	
	private String usuario;
    private String contraseña;
    private String DNI;
    private int ID;
    private Date fechaCreacion;
	private List<Notificacion> notificaciones;
    private String foto;

	/**
     * Constructor de Usuario.
     * 
     * @param usuario nombre de usuario (unico en el sistema)
     * @param contraseña contraseña del usuario
     * @param DNI documento de identidad del usuario
     * @param ID identificador unico asignado por el sistema
     * @param fechaCreacion fecha en la que se registro el usuario
     */
    public Usuario(String usuario, String contraseña, String DNI, int ID, Date fechaCreacion) {
        this.usuario = usuario;
        this.contraseña = contraseña;
        this.DNI = DNI;
        this.ID = ID;
        this.fechaCreacion = fechaCreacion;
        this.notificaciones = new ArrayList<>();
    }    
    
    /**
     * Añade una notificacion al usuario.
     * 
     * @param n notificacion a añadir
     */
    public void crearNotificacion(Notificacion n) {
        if (n != null) {
            this.notificaciones.add(n);
        }
    }

    /**
     * Elimina una notificacion del usuario.
     * No hace nada si la notificacion no existe.
     * 
     * @param n notificacion a borrar
     */
    public void borrarNotificacion(Notificacion n) {
        if (n != null && this.notificaciones.contains(n)) {
            this.notificaciones.remove(n);
        }
    }
    
    
    /**
     * @return el nombre de usuario
     */
    public String getUsuario() {
    	return this.usuario;
    }
    
    /**
     * @return el DNI del usuario
     */
    public String getDNI() {
    	return this.DNI;
    }
    
    /**
     * @return el ID del usuario
     */
    public int getID() {
    	return this.ID;
    }
    
    /**
     * @return la fecha de creacion de la cuenta
     */
    public Date getFechaCreacion() {
    	return this.fechaCreacion;
    }

    /**
     * @return la contraseña del usuario
     */
	public String getContraseña() {
		return this.contraseña;
	}

	/**
     * @param contraseña nueva contraseña
     */
	public void setContraseña(String contraseña) {
		this.contraseña = contraseña;
	}

    /** @return la ruta de la foto del usuario, o null si no tiene */
    public String getFoto() { return foto; }

    /** @param foto ruta absoluta de la foto del usuario */
    public void setFoto(String foto) { this.foto = foto; }
	
	/**
     * @return la lista de notificaciones del usuario para poder leerlas en la interfaz
     */
    public List<Notificacion> getNotificaciones() {
        return this.notificaciones;
    }
    
}