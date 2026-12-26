package enums;

/**
 * Estado de un objeto de intercambio dentro de la cartera del cliente.
 * Refleja en que fase del proceso de intercambio se encuentra.
 */
public enum EstadoObjetoMiCartera {
	/** El cliente no ha solicitado valoracion todavia */
	SinPedirValoracion,
	/** Se ha solicitado valoracion, pendiente de que el empleado la realice */
	PendienteValorar,
	/** El objeto ha sido valorado pero no esta en ningun intercambio */
    ValoradoSinIntercambio,
	/** El objeto esta participando en un intercambio activo */
    Intercambiandose,
	/** El intercambio se ha completado */
    Intercambiado
}
