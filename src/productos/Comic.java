package productos;

import java.util.UUID;

/**
 * Representa un comic disponible en la tienda.
 * Incluye atributos especificos como numero de paginas, autor, editorial y año.
 */
public class Comic extends ProductoTienda {
	private static final long serialVersionUID = 1L;	
	private int numeroPaginas;
    private String autor;
    private String editorial;
    private int año;

    /**
     * Constructor de Comic.
     * 
     * @param ID identificador unico
     * @param nombre nombre del comic
     * @param descripcion descripcion del comic
     * @param foto ruta o URL de la foto
     * @param precio precio de venta
     * @param stock unidades disponibles
     * @param numeroPaginas numero de paginas del comic
     * @param autor autor del comic
     * @param editorial editorial que lo publica
     * @param año año de publicacion
     */
    public Comic(UUID ID, String nombre, String descripcion, String foto, float precio, int stock, int numeroPaginas, String autor, String editorial, int año) {
        super(ID, nombre, descripcion, foto, precio, stock);
        this.setNumeroPaginas(numeroPaginas);
        this.setAutor(autor);
        this.setEditorial(editorial);
        this.setAño(año);
    }

    /** 
     * @return el numero de paginas 
     */
	public int getNumeroPaginas() {
		return this.numeroPaginas;
	}

	/** 
	 * @param numeroPaginas nuevo numero de paginas 
	 */
	public void setNumeroPaginas(int numeroPaginas) {
		this.numeroPaginas = numeroPaginas;
	}

	/** 
	 * @return el autor del comic 
	 */
	public String getAutor() {
		return this.autor;
	}

	/** 
	 * @param autor nuevo autor 
	 */
	public void setAutor(String autor) {
		this.autor = autor;
	}

	/** 
	 * @return la editorial 
	 */
	public String getEditorial() {
		return this.editorial;
	}

	/** 
	 * @param editorial nueva editorial 
	 */
	public void setEditorial(String editorial) {
		this.editorial = editorial;
	}

	/** 
	 * @return el año de publicacion 
	 */
	public int getAño() {
		return this.año;
	}

	/** 
	 * @param año nuevo año de publicacion 
	 */
	public void setAño(int año) {
		this.año = año;
	}
}
