package enums;

/**
 * Estado fisico de un objeto de intercambio, asignado por un empleado de valoracion.
 * El orden va de mejor a peor estado.
 */
public enum EstadoObjeto {
	/** El objeto aun no ha sido valorado */
	NoValorado,
	/** Estado perfecto, sin ningun defecto */
	Perfecto,
	/** Muy buen estado con minimos signos de uso */
    MuyBueno,
	/** Signos ligeros de uso */
    UsoLigero,
	/** Signos evidentes de uso */
    UsoEvidente,
	/** Muy usado, con desgaste notable */
    MuyUsado,
	/** El objeto presenta daños */
    Dañado
}
