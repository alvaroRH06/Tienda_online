package notificaciones;

import java.util.Date;
import descuentos.Descuento;
import productos.ProductoTienda;
import java.util.List;

/**
 * Representa una notificación dirigida a los clientes registrados para informarles 
 * sobre la disponibilidad de un nuevo descuento en el sistema.
 * Personaliza dinámicamente el mensaje detallando los productos concretos que han sido rebajados.
 */
public class NotificacionDescuento extends Notificacion {
	private static final long serialVersionUID = 1L;	
	
	private Descuento descuento;

	/**
     * Constructor para generar un aviso de nuevo descuento.
     * Asigna valores por defecto al título y mensaje base, los cuales se ampliarán 
     * de forma dinámica al imprimir la notificación.
     * * @param fecha La fecha y hora en las que se activa y envía el aviso.
     * @param descuento El objeto Descuento que contiene las reglas y los productos afectados.
     */
	public NotificacionDescuento(Date fecha, Descuento descuento) {
		super("Descuento", "Nuevo descuento aplicado", fecha);
		this.descuento = descuento;
	}

// GETTERS Y SETTERS
    
    /**
     * Obtiene el descuento asociado a esta notificación.
     * * @return El objeto Descuento vinculado.
     */
	public Descuento getDescuento() {
		return descuento;
	}
	
	/**
     * Construye y devuelve el texto final de la notificación teniendo en cuenta la cantidad de productos en oferta.
     * Genera una lista separada por comas con todos los nombres de los productos afectados.
     * * @return Una cadena de texto formateada y lista para ser mostrada en la interfaz gráfica o terminal.
     */
	@Override
    public String toString() {
        List<ProductoTienda> productos = descuento.getProductos();
        String prefijoTitulo;
        String prefijoMensaje;
        int cantidadProductos = 0;
        if (productos == null) {
        	cantidadProductos = 0;
        } else {
        	cantidadProductos = productos.size();
        }
        
        String nombresProductos = "";

        if (productos != null && !productos.isEmpty()) {
            for (int i = 0; i < productos.size(); i++) {
            
                nombresProductos += productos.get(i).toString(); 
                
                if (i < productos.size() - 1) {
                    nombresProductos += ", ";
                }
            }
        } else {
            nombresProductos = "ningún producto";
        }
        
        if (cantidadProductos == 1) {
        	prefijoTitulo = "este producto";
        	prefijoMensaje = "al producto";
        }
        else {
        	prefijoTitulo = "estos productos";
        	prefijoMensaje = "a los productos";
        }

        return "=== NOTIFICACIÓN ===\n" +
               "Título: Nuevo Descuento de " + prefijoTitulo + ": " + nombresProductos + "\n" +
               "Descripción: " + super.getMensaje() + " " + prefijoMensaje + " " + nombresProductos + ".\n" +
               "Fecha: " + super.getFecha() + "\n" +
               "====================";
    }
}
