package productos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Representa un pack de productos.
 * El precio debe ser menor que la suma de sus componentes.
 */
public class Pack extends ProductoTienda {
	private static final long serialVersionUID = 1L;	
	
	// CAMBIO AQUÍ: Inicializamos la lista aquí mismo para que exista desde el segundo 1
	private List<ProductoTienda> productos = new ArrayList<>();

	/**
     * Constructor de Pack.
     */
    public Pack(UUID ID, String nombre, String descripcion, String foto,
                float precio, int stock) {
        super(ID, nombre, descripcion, foto, precio, stock);
        // Ya no hace falta el this.productos = new ArrayList<>(); aquí
    }

    /**
     * Calcula la suma de los precios de los componentes.
     */
    public float calcularSumaPreciosComponentes() {
        // Seguridad: Si por algún motivo la lista es null, devolvemos 0
        if (this.productos == null) return 0;
        
        float suma = 0;
        for (ProductoTienda p : productos) {
            if (p != null) suma += p.getPrecio();
        }
        return suma;
    }

    @Override
    public void setPrecio(float precio) {
        // Durante la creación del objeto (super constructor), productos será gestionado
        float sumaComponentes = calcularSumaPreciosComponentes();
        
        // Si el pack está vacío (suma 0) o el precio es una oferta válida
        if (sumaComponentes == 0 || precio < sumaComponentes) {
            super.setPrecio(precio);
        } else {
            System.err.println("Error en Pack '" + getNombre() + "': El precio (" + precio + 
                               "€) debe ser menor que la suma de componentes (" + 
                               sumaComponentes + "€).");
        }
    }

	public List<ProductoTienda> getProductos() {
		return this.productos;
	}

	public void añadeProducto(ProductoTienda producto) {
		if (producto != null) {
			this.productos.add(producto);
		}
	}
	
	public void eliminaProducto(ProductoTienda producto) {
		if (this.productos != null) {
			this.productos.remove(producto);
		}
	}
}