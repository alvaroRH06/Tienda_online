package productos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Clase abstracta que representa un producto generico del sistema.
 * Sirve como clase base tanto para los productos de tienda como para los objetos de intercambio.
 */
public abstract class Producto implements java.io.Serializable{
	private static final long serialVersionUID = 1L;
	private UUID ID;
    private String nombre;
    private String descripcion;
    private String foto;
    private float precio;
    private List<Categoria> categorias;
    
    /**
     * Constructor de Producto.
     * 
     * @param ID identificador unico del producto
     * @param nombre nombre del producto
     * @param descripcion descripcion del producto
     * @param foto ruta o URL de la foto del producto
     * @param precio precio del producto (valor tasado en caso de objetos de intercambio)
     */
    public Producto(UUID ID, String nombre, String descripcion, String foto, float precio) {
        this.ID = ID;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.foto = foto;
        this.setPrecio(precio);
        this.categorias = new ArrayList<>();
    }
    
    /**
     * @return el identificador unico del producto
     */
    public UUID getID() {
    	return ID;
    }
    
    /**
     * @return el nombre del producto
     */
    public String getNombre() {
    	return nombre;
    }
    
    /**
     * @param nuevoNombre nuevo nombre para el producto
     */
    public void setNombre(String nuevoNombre) {
    	this.nombre = nuevoNombre;
    	return;
    }
    
    /**
     * @return la descripcion del producto
     */
    public String getDescripcion() {
    	return descripcion;
    }
    
    /**
     * @param nuevaDesc nueva descripcion para el producto
     */
    public void setDescription(String nuevaDesc) {
    	this.descripcion = nuevaDesc;
    	return;
    }
    
    /**
     * @return la ruta o URL de la foto
     */
    public String getFoto() {
    	return foto; 
    }
    
    /**
     * @param nuevaFoto nueva ruta o URL de la foto
     */
    public void setFoto(String nuevaFoto) {
    	this.foto = nuevaFoto;
    	return;
    }
    
    /**
     * @return la lista de categorias del producto
     */
    public List<Categoria> getCategorias() {
    	return this.categorias;    	
    }
    
    /**
     * Asigna una categoria al producto y registra el producto en dicha categoria.
     * No hace nada si el producto ya pertenece a esa categoria.
     * 
     * @param categoria categoria a asignar
     */
    public void añadeCategoria(Categoria categoria) {
    	if(this.categorias.contains(categoria)) {
    		return;
    	}
    	this.categorias.add(categoria);
    	categoria.getProductos().add(this);
    }
    
    /**
     * Elimina una categoria del producto y lo retira de la lista de productos de esa categoria.
     * 
     * @param categoria categoria a eliminar
     */
    public void eliminaCategoria(Categoria categoria) {
    	if(this.categorias.contains(categoria)) {
    		this.categorias.remove(categoria);
    		categoria.getProductos().remove(this);
    	}
    	return;
    }
    
    /**
     * @return el precio del producto
     */
	public float getPrecio() {
		return precio;
	}

	/**
     * @param precio nuevo precio del producto
     */
	public void setPrecio(float precio) {
		this.precio = precio;
	}
	
	@Override
	public String toString() {
	    return this.nombre; 
	}
}
