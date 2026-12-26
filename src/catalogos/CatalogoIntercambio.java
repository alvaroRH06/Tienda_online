package catalogos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import enums.EstadoObjeto;
import productos.ObjetoIntercambio;

/**
 * Catalogo que gestiona los objetos de intercambio del sistema.
 * Implementado como singleton para que solo exista una instancia.
 * Hereda las funciones comunes de Catalogo y añade filtrado y ordenacion por estado.
 */
public class CatalogoIntercambio extends Catalogo<ObjetoIntercambio> {
	private static final long serialVersionUID = 1L;	
	private static CatalogoIntercambio instancia;
	
	private CatalogoIntercambio() {
        super();
    }
	
	/**
	 * Devuelve la unica instancia del catalogo de intercambio.
	 * Si no existe, la crea.
	 * 
	 * @return la instancia de CatalogoIntercambio
	 */
	public static CatalogoIntercambio getInstancia() {
        if (instancia == null) {
            instancia = new CatalogoIntercambio();
        }
        return instancia;
    }
	
	/**
	 * Filtra los objetos de intercambio que tengan un estado fisico concreto.
	 * 
	 * @param estado estado fisico por el que filtrar (Perfecto, MuyBueno, etc.)
	 * @return lista de objetos que tienen ese estado
	 */
	public List<ObjetoIntercambio> filtrarPorEstado(EstadoObjeto estado) {
        List<ObjetoIntercambio> resultado = new ArrayList<>();
        for (ObjetoIntercambio obj : this.getProductos()) {
            if (obj.getEstadoObjeto() == estado) {
                resultado.add(obj);
            }
        }
        return resultado;
    }

	/**
	 * Ordena los objetos de intercambio por su estado fisico.
	 * Ascendente va de mejor a peor (Perfecto primero), descendente de peor a mejor.
	 * No modifica la lista original del catalogo.
	 * 
	 * @param ascendente true para de mejor a peor, false para de peor a mejor
	 * @return nueva lista ordenada por estado
	 */
    public List<ObjetoIntercambio> ordenarPorEstado(boolean ascendente) {
        List<ObjetoIntercambio> resultado = new ArrayList<>(this.getProductos());
        if (ascendente) {
            // de mejor a peor: Perfecto, MuyBueno, UsoLigero...
            Collections.sort(resultado, (a, b) -> a.getEstadoObjeto().ordinal() - b.getEstadoObjeto().ordinal());
        } else {
            // de peor a mejor: Dañado, MuyUsado, UsoEvidente...
            Collections.sort(resultado, (a, b) -> b.getEstadoObjeto().ordinal() - a.getEstadoObjeto().ordinal());
        }
        return resultado;
    }
}
