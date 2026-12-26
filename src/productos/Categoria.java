package productos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una categoria de productos del sistema.
 * Las categorias se usan tanto para productos de tienda como para objetos de intercambio.
 * Soporta jerarquias mediante subcategorias.
 */
public class Categoria implements Serializable{
	private static final long serialVersionUID = 1L;
	private String nombre;
	private String descripcion;
	private List<Producto> productos;
	private List<Categoria> subcategorias;

	/**
     * Constructor de Categoria.
     * 
     * @param nombre nombre de la categoria
     * @param descripcion descripcion de la categoria
     */
	public Categoria(String nombre, String descripcion) {
		this.setNombre(nombre);
	    this.setDescripcion(descripcion);
	    this.setProductos(new ArrayList<>());
	    this.subcategorias = new ArrayList<>();
	}

	/** 
	 * @return el nombre de la categoria 
	 */
	public String getNombre() {
		return this.nombre;
	}

	/** 
	 * @param nombre nuevo nombre 
	 */
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	/** 
	 * @return la descripcion de la categoria 
	 */
	public String getDescripcion() {
		return this.descripcion;
	}

	/** 
	 * @param descripcion nueva descripcion 
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	/** 
	 * @return la lista de productos de esta categoria 
	 */
	public List<Producto> getProductos() {
		return this.productos;
	}

	/** 
	 * @param productos nueva lista de productos 
	 */
	public void setProductos(List<Producto> productos) {
		this.productos = productos;
	} 
	
	/**
     * Añade una subcategoria a esta categoria.
     * No hace nada si ya esta añadida.
     * 
     * @param subcategoria subcategoria a añadir
     */
	public void añadeSubcategoria(Categoria subcategoria) {
		if(this.subcategorias.contains(subcategoria)) {
			return;
		}
		this.subcategorias.add(subcategoria);
	}
	
	/**
     * Elimina una subcategoria de esta categoria.
     * No hace nada si no esta presente.
     * 
     * @param subcategoria subcategoria a eliminar
     */
	public void eliminaSubcategoria(Categoria subcategoria) {
		if(!this.subcategorias.contains(subcategoria)) {
			return;
		}
		this.subcategorias.remove(subcategoria);
	}
	
	public List<Categoria> getSubcategorias(){
		return this.subcategorias;
	}
	
}
