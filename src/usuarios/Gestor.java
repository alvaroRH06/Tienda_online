package usuarios;

import java.util.Date;
import notificaciones.Notificacion;
import sistema.Sistema;
/**
 * Representa al gestor del sistema.
 * Es un usuario predefinido con acceso total a estadisticas, configuracion
 * de comisiones, gestion de empleados y precios de valoracion.
 * El gestor no recibe notificaciones.
 */
public class Gestor extends Usuario {
	private static final long serialVersionUID = 1L;	

	/**
     * Constructor de Gestor.
     * 
     * @param usuario nombre de usuario
     * @param contraseña contraseña del gestor
     * @param DNI documento de identidad
     * @param ID identificador asignado por el sistema
     * @param fechaCreacion fecha de creacion
     */
	public Gestor(String usuario, String contraseña, String DNI, int ID, Date fechaCreacion) {
		super(usuario, contraseña, DNI, ID, fechaCreacion);
	}
	
	/*Aclaro aqui una cosa, como esther nos dijo tal cual que el gestor no recibía ningun tipo de notificaciones pero gestor hereda de ususario
	 * creo que lo mejor es sobreescribir el metodo para que el gestor sea como "inmune" a la cracion de las notificaciones y cumplamos lo que nos pidio*/
	@Override
    public void crearNotificacion(Notificacion n) {
        return; 
    }
	
	/**
     * Cambia la contraseña del propio gestor.
     * No la cambia si la nueva es null o esta vacia.
     * 
     * @param antigua contraseña
     * @param nueva contraseña
     */
	public boolean cambiarMiContraseña(String antigua, String nueva) {
		String antiguaCifrada = Sistema.cifrarContraseña(antigua);
        
		if (this.getContraseña().equals(antiguaCifrada) && nueva != null && !nueva.isEmpty()) {
			this.setContraseña(Sistema.cifrarContraseña(nueva));
            return true;
		}
        return false;
	}
	
	/**
     * Cambia la contraseña de un empleado.
     * 
     * @param e empleado al que cambiar la contraseña
     * @param nueva nueva contraseña para el empleado
     * @return true si se cambio correctamente, false si los parametros son invalidos
     */
	public boolean cambiarContraseñaEmpl(Empleado e, String nueva) {
		if (e != null && nueva != null && !nueva.isEmpty()) {
			e.setContraseña(Sistema.cifrarContraseña(nueva));
			return true;
		}
		return false;
	}
}
