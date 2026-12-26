package enums;

/**
 * Roles que puede tener un empleado.
 * Un empleado puede tener varios roles a la vez.
 */
public enum TipoEmpleado {
	/** Encargado de productos fisicos y actualizacion de stock */
	Ventas,
	/** Encargado de tasar objetos y supervisar intercambios en tienda */
    Valoracion,
    /** Encargado de gestionar el estado de los pedidos */
    Pedidos
}
