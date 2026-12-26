package enums;

/**
 * Estado de un pedido a lo largo de su ciclo de vida.
 */
public enum EstadoPedido {
	/** El pedido ha sido pagado por el cliente */
	pagado,
	/** El empleado de pedidos esta preparando el pedido */
    enPreparacion,
	/** El pedido esta listo para ser recogido en tienda */
    listo,
	/** El cliente ha recogido el pedido en tienda */
    recogido
}
