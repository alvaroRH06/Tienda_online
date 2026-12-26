package enums;

/**
 * Estado de una oferta dentro de un intercambio.
 */
public enum EstadoOferta {
	/** La oferta esta pendiente de ser aceptada o rechazada */
	Pendiente,
	/** La oferta ha sido aceptada por el dueño del intercambio */
    Aceptada,
	/** La oferta ha sido rechazada */
    Rechazada
}
