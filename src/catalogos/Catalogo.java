package catalogos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import productos.Categoria;
import productos.Producto;

/**
 * Clase abstracta que representa un catalogo generico de productos.
 * Usa genericos para que cada subclase trabaje con su tipo concreto de producto.
 * Contiene las funciones comunes de busqueda, filtrado y ordenacion.
 * 
 * @param <T> tipo de producto que gestiona el catalogo.
 */
public abstract class Catalogo<T extends Producto> implements java.io.Serializable{
	private static final long serialVersionUID = 1L;
	private List<T> productos;

	/**
	 * Constructor de Catalogo.
	 * Inicializa la lista de productos vacia.
	 */
    public Catalogo() {
    	
        this.productos = new ArrayList<>();
    }

    /** @return la lista de productos del catalogo */
    public List<T> getProductos() {
        return this.productos;
    }

    /**
     * Da de alta un producto en el catalogo.
     * No lo añade si ya existe.
     * 
     * @param producto producto a añadir
     */
    public void altaProducto(T producto) {
        if (this.productos.contains(producto)) {
            return;
        }
        this.productos.add(producto);
    }

    /**
     * Da de baja un producto del catalogo.
     * 
     * @param producto producto a eliminar
     */
    public void bajaProducto(T producto) {
        this.productos.remove(producto);
    }

    /**
     * Filtra los productos que pertenezcan a una categoria dada.
     * 
     * @param categoria categoria por la que filtrar
     * @return lista de productos que pertenecen a esa categoria
     */
    public List<T> filtrarPorCategoria(Categoria categoria) {
        List<T> nuevaLista = new ArrayList<>();
        for (T producto : this.productos) {
            if (producto.getCategorias().contains(categoria)) {
            	nuevaLista.add(producto);
            }
        }
        return nuevaLista;
    }
    
    /**
     * Filtra los productos cuyo nombre o descripcion contengan el texto dado.
     * La busqueda no distingue entre mayusculas y minusculas.
     * 
     * @param texto texto a buscar
     * @return lista de productos que coinciden con la busqueda
     */
    public List<T> filtrarPorTexto(String texto) {
        List<T> nuevaLista = new ArrayList<>();
        for (T prod : this.productos) {
            if (prod.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                prod.getDescripcion().toLowerCase().contains(texto.toLowerCase())) {
            	nuevaLista.add(prod);
            }
        }
        return nuevaLista;
    }
    
    /**
     * Filtra los productos cuyo precio este dentro del rango indicado (ambos incluidos).
     * 
     * @param min precio minimo
     * @param max precio maximo
     * @return lista de productos dentro del rango de precio
     */
    public List<T> filtrarPorPrecio(double min, double max) {
        List<T> resultado = new ArrayList<>();
        for (T prod : this.productos) {
            if (prod.getPrecio() >= min && prod.getPrecio() <= max) {
                resultado.add(prod);
            }
        }
        return resultado;
    }
    
    /**
     * Ordena los productos por precio.
     * No modifica la lista original del catalogo.
     * 
     * @param ascendente true para ordenar de menor a mayor, false de mayor a menor
     * @return nueva lista ordenada por precio
     */
    public List<T> ordenarPorPrecio(boolean ascendente) {
        List<T> resultado = new ArrayList<>(this.getProductos());
        if (ascendente) {
            Collections.sort(resultado, (a, b) -> Double.compare(a.getPrecio(), b.getPrecio()));
        } else {
            Collections.sort(resultado, (a, b) -> Double.compare(b.getPrecio(), a.getPrecio()));
        }
        return resultado;
    }
    
    /**
     * Vacia por completo la lista de productos del catalogo.
     */
    public void vaciarCatalogo() {
        this.productos.clear();
    }
    
}
