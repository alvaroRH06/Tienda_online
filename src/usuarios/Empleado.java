package usuarios;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import enums.TipoEmpleado;

/**
 * Representa un empleado de la tienda.
 * Los empleados son dados de alta por el gestor y pueden tener varios roles:
 * Ventas, Valoracion y/o Pedidos.
 * La contraseña no es editable por el propio empleado.
 */
public class Empleado extends Usuario {
	private static final long serialVersionUID = 1L;	
    private List<TipoEmpleado> roles;

    /**
     * Constructor de Empleado.
     * 
     * @param usuario nombre de usuario
     * @param contraseña contraseña asignada por el gestor
     * @param DNI documento de identidad
     * @param ID identificador asignado por el sistema
     * @param fechaCreacion fecha de alta
     * @param tipoEmpleado rol inicial del empleado
     */
    public Empleado(String usuario, String contraseña, String DNI, int ID, Date fechaCreacion, TipoEmpleado tipoEmpleado) {
        super(usuario, contraseña, DNI, ID, fechaCreacion);
        this.roles = new ArrayList<>();
        this.roles.add(tipoEmpleado);
    }

    /**
     * Modifica los permisos de un empleado asignandole nuevos roles.
     * 
     * @param e empleado al que modificar los permisos
     * @param roles nueva lista de roles
     */
    public void modificarPermisos(Empleado e, List<TipoEmpleado> roles) {
        if (e != null && roles != null) {
            e.setRoles(roles);
        }
    }

    /**
     * @return la lista de roles del empleado
     */
    public List<TipoEmpleado> getRoles() {
        return this.roles;
    }

    /**
     * @param roles nueva lista de roles
     */
    public void setRoles(List<TipoEmpleado> roles) {
        this.roles = roles;
    }
}