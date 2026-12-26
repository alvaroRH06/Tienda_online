package recomendaciones;

import java.io.Serializable;
import java.util.List;
import usuarios.Cliente;
import productos.Producto;

/**
 * Clase abstracta que define el contrato para las estrategias de recomendación.
 */
public abstract class Recomendacion implements Serializable{
	private static final long serialVersionUID = 1L;

	/**
     * Genera una lista de productos sugeridos para un cliente basándose en un 
     * algoritmo específico.
     * * @param c El cliente destinatario de la recomendación, del cual se extraerá 
     * el historial de compras, ofertas o categorías de interés
     * @return Una lista de objetos {@link Producto} que cumplen con los criterios 
     * del algoritmo y las restricciones de calidad del proyecto
     */
    public abstract List<Producto> recomendar(Cliente c);
}