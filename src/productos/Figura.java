package productos;

import java.util.UUID;

/**
 * Representa una figura coleccionable disponible en la tienda.
 * Incluye atributos especificos como marca, material y dimensiones.
 */
public class Figura extends ProductoTienda {
	private static final long serialVersionUID = 1L;	
	private String marca;
    private String material;
    private String dimensiones;

    /**
     * Constructor de Figura.
     * 
     * @param ID identificador unico
     * @param nombre nombre de la figura
     * @param descripcion descripcion de la figura
     * @param foto ruta o URL de la foto
     * @param precio precio de venta
     * @param stock unidades disponibles
     * @param marca marca de la figura
     * @param material material de fabricacion
     * @param dimensiones dimensiones de la figura
     */
    public Figura(UUID ID, String nombre, String descripcion, String foto, float precio, int stock, String marca, String material, String dimensiones) {
        super(ID, nombre, descripcion, foto, precio, stock);
        this.setMarca(marca);
        this.setMaterial(material);
        this.setDimensiones(dimensiones);
    }

    /** 
     * @return la marca de la figura 
     */
	public String getMarca() {
		return this.marca;
	}

	/** 
	 * @param marca nueva marca 
	 */
	public void setMarca(String marca) {
		this.marca = marca;
	}

	/** 
	 * @return el material de la figura 
	 */
	public String getMaterial() {
		return this.material;
	}

	/** 
	 * @param material nuevo material 
	 */
	public void setMaterial(String material) {
		this.material = material;
	}

	/** 
	 * @return las dimensiones de la figura 
	 */
	public String getDimensiones() {
		return this.dimensiones;
	}

	/** 
	 * @param dimensiones nuevas dimensiones 
	 */
	public void setDimensiones(String dimensiones) {
		this.dimensiones = dimensiones;
	}
}
