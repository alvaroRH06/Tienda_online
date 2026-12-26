package notificaciones;

import java.util.Date;

/**He tenido que crear esta clase porque como no consideramos el pedido como un objeto pedido hasta que este lo pagamos, a la hora
 * de mandar una notificacion no puedo utilizar la informacion del objeto pedido como tal porque este no esta pagado aun, asi que en caso de 
 * llamar a notificacionPedido le tendría que pasar un null porque aun no tengo un pedido como tal
 */

public class NotificacionCancelacionCarrito extends Notificacion {
	private static final long serialVersionUID = 1L;	

	/**
     * Constructor de la notificación de cancelación de carrito.
     * Genera automáticamente el título y el mensaje dinámico extrayendo el tiempo 
     * máximo de reserva configurado en el sistema para informar al cliente.
     * * @param fecha La fecha y hora en las que se genera y envía la notificación.
     */
    public NotificacionCancelacionCarrito(Date fecha) {
        super("Aviso: Carrito Cancelado", 
              "Tu carrito ha sido cancelado automáticamente porque han pasado más de " + 
              pedidos.Carrito.getTiempoReserva() + " horas sin completarse el pago. " +
              "El stock de los productos ha sido devuelto a la tienda.", 
              fecha);
    }
}