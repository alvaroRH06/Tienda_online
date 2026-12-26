package notificaciones;

import java.util.Date;
import pedidos.Pedido;
import enums.EstadoPedido;
import pedidos.ProductoCarrito;

/**
 * Representa una notificación encargada de informar sobre el estado de un pedido.
 * Utiliza un flag (booleano) para determinar a quién va dirigida, si bien es el empleado o el cliente:
 * 1. Al cliente: Informa de los cambios de estado (Pagado, En preparación, Listo).
 * 2. Al empleado: Actúa como orden de trabajo, mostrando el DNI del cliente, el código generado
 * y la lista de productos a preparar cuando entra una nueva compra.
 */
public class NotificacionPedido extends Notificacion {
	private static final long serialVersionUID = 1L;	

	private Pedido pedido;
	private boolean paraEmpleado;

	/**
     * Constructor que genera la notificación adaptando el título y mensaje inicial 
     * dependiendo de quién sea el destinatario.
     * * @param fecha La fecha y hora de la notificación.
     * @param pedido El pedido que ha sufrido la actualización.
     * @param paraEmpleado true si la notificación es para la sección de pedidos de los empleados, 
     * false si es una actualización para el cliente comprador.
     */
	public NotificacionPedido(Date fecha, Pedido pedido, boolean paraEmpleado) {
		super(paraEmpleado ? "NUEVO PEDIDO RECIBIDO" : "Actualización de tu pedido", 
	              paraEmpleado ? "Tienes un nuevo pedido pendiente de preparar" : "Novedades sobre tu compra", 
	              fecha);
	        this.pedido = pedido;
	        this.paraEmpleado = paraEmpleado;
	}

    // GETTERS Y SETTERS
	
	/**
     * Obtiene el pedido asociado a esta notificación.
     * * @return El objeto Pedido con sus datos.
     */
	public Pedido getPedido() {
		return pedido;
	}
	
	/**
     * Indica si esta notificación está configurada para ser vista por un empleado.
     * * @return true si es para un empleado, false si es para el cliente.
     */
	public boolean isParaEmpleado() {
		return paraEmpleado;
	}
	
	/**
     * Construye dinámicamente el texto de la notificación basándose en el destinatario.
     * Si es para el empleado, extrae y lista los productos, DNI y código. 
     * Si es para el cliente, adapta el mensaje dependiendo dele estado en el que sencuentre el pedido
     * en la que se encuentre su compra.
     * * @return Una cadena de texto adaptada a que notificacion sea la tratada.
     */
	@Override
    public String toString() {
        if (this.paraEmpleado) {
            String dniCliente = pedido.getComprador().getDNI();
            String codigo = pedido.getCodigoRecogida();
            String listaProductos = "";
            
            for (ProductoCarrito pc : pedido.getProductosComprados()) {
                listaProductos += "- " + pc.getCantidad() + "x " + pc.getProducto().getNombre() + "\n";
            }

            return "=== AVISO PARA EMPLEADO (SECCIÓN PEDIDOS) ===\n" +
                   "Título: " + super.getTitulo() + "\n" +
                   "---------------------------------------------\n" +
                   "DATOS DEL CLIENTE:\n" +
                   "DNI: " + dniCliente + "\n" +
                   "Código de Recogida: " + codigo + "\n\n" +
                   "CONTENIDO DEL PEDIDO:\n" +
                   listaProductos +
                   "---------------------------------------------\n" +
                   "Fecha: " + super.getFecha() + "\n" +
                   "=============================================";
        }

        EstadoPedido estado = pedido.getEstado();
        String mensajeDinamico = "";
        String tituloDinamico = "Tu pedido está " + estado;

        if (estado == EstadoPedido.pagado) {
            mensajeDinamico = "Tu pago se ha procesado correctamente. En breve comenzaremos a prepararlo.";
        }
        else if (estado == EstadoPedido.enPreparacion) {
            mensajeDinamico = "¡Buenas noticias! Tu pedido ya está en preparación. Te avisaremos cuando esté listo para recoger.";
        } 
        else if (estado == EstadoPedido.listo) {
            tituloDinamico = "¡Tu pedido está Listo para recoger!";
            mensajeDinamico = "Tu paquete ya te está esperando en la tienda. " +
                              "Por favor, acude con tu DNI e indica el siguiente código en la recogida: " + 
                              pedido.getCodigoRecogida();
        } else {
            mensajeDinamico = "El estado actual de tu pedido es: " + estado;
        }

        return "=== NOTIFICACIÓN DE PEDIDO ===\n" +
               "Título: " + tituloDinamico + "\n" +
               "Descripción: " + mensajeDinamico + "\n" +
               "Fecha: " + super.getFecha() + "\n" +
               "==============================";
    }
}
