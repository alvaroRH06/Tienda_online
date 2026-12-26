package descuentos;

import java.util.Date;
import java.util.List;

import productos.ProductoTienda;

/**
 * Implementación de descuento basada en un umbral de gasto mínimo.
 */
public class DescuentoUmbral extends Descuento {
	private static final long serialVersionUID = 1L;	
	private double dineroUmbral;
    private double valorDescuento;
    private boolean esPorcentaje;

    /**
     * Constructor para un descuento por umbral de gasto.
     * * @param id Identificador único de la promoción.
     * @param fechaInicio Fecha de activación.
     * @param fechaFin Fecha de expiración.
     * @param descripcion Texto comercial de la oferta.
     * @param productos Lista de productos que computan para el umbral.
     * @param dineroUmbral Cifra de dinero mínima para activar la rebaja.
     * @param valor Cuantía del descuento.
     * @param esPorcentaje true para porcentaje, false para importe fijo.
     */
    public DescuentoUmbral(long id, Date fechaInicio, Date fechaFin,String descripcion,List<ProductoTienda> productos, double dineroUmbral, double valor, boolean esPorcentaje) {
        super(id, fechaInicio, fechaFin,descripcion,productos);
        this.dineroUmbral = dineroUmbral;
        this.valorDescuento = valor;
        this.esPorcentaje = esPorcentaje;
    }
    
    /** @return El umbral de gasto configurado */
    public double getDineroUmbral() {
    	return this.dineroUmbral;
    }
    
    /** @return El valor nominal del descuento (fijo o tasa) */
    public double getValorDescuento() {
    	return this.valorDescuento;
    }
    
    /** @return true si el descuento se calcula como porcentaje, false si es fijo */
    public boolean getEsPorcentaje() {
    	return this.esPorcentaje;
    }
    
    /**
     * Calcula la rebaja aplicable si se supera el umbral de gasto.
     * * @param precioOriginal Precio unitario del producto.
     * @param cantidad Unidades del producto en el carrito.
     * @return El importe total a descontar. Retorna 0 si no se alcanza el umbral.
     */
    @Override
    public double calcularRebaja(double precioOriginal, int cantidad) {
    	double totalSinDescuento = precioOriginal * cantidad;
        if (totalSinDescuento >= this.dineroUmbral) {
            if (this.esPorcentaje) {
                return totalSinDescuento * (this.valorDescuento / 100.0);
            } else {
                return Math.min(this.valorDescuento, totalSinDescuento);
            }
        }
        return 0;
    }
}
