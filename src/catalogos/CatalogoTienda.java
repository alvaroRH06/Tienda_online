package catalogos;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import enums.TipoJuego;
import productos.Categoria;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.ProductoTienda;
import sistema.Sistema;

/**
 * Catalogo que gestiona los productos de venta de la tienda.
 * Implementado como singleton para que solo exista una instancia.
 * Hereda las funciones comunes de Catalogo y añade filtrado por puntuacion,
 * ordenacion por varios criterios y carga de productos desde fichero.
 * 
 * El formato del fichero de carga es:
 * COMIC;nombre;descripcion;foto;precio;stock;numeroPaginas;autor;editorial;año
 * FIGURA;nombre;descripcion;foto;precio;stock;marca;material;dimensiones
 * JUEGO;nombre;descripcion;foto;precio;stock;numeroJugadores;rangoEdad;tipo
 */
public class CatalogoTienda extends Catalogo<ProductoTienda> {
	private static final long serialVersionUID = 1L;	
	private static CatalogoTienda instancia;
	
	/**
	 * Constructor privado para el patron Singleton.
	 */
	private CatalogoTienda() {
        super();
    }
	
	/**
	 * Devuelve la unica instancia del catalogo de tienda.
	 * Si no existe, la crea.
	 * 
	 * @return la instancia de CatalogoTienda
	 */
	public static CatalogoTienda getInstancia() {
        if (instancia == null) {
            instancia = new CatalogoTienda();
        }
        return instancia;
    }
	
	/**
	 * Filtra los productos cuya valoracion media sea mayor que la puntuacion dada.
	 * 
	 * @param puntuacion puntuacion minima para incluir el producto
	 * @return lista de productos con valoracion superior a la indicada
	 */
	public List<ProductoTienda> filtrarPorPuntuacion(int puntuacion){
		List<ProductoTienda> nuevaLista = new ArrayList<>();
		
		for(ProductoTienda prod : this.getProductos()) {
			if(prod.getValoracionMedia() > puntuacion) {
				nuevaLista.add(prod);
			}
		}
		return nuevaLista;	
	}
	
	/**
	 * Ordena los productos por valoracion media de mayor a menor.
	 * 
	 * @return nueva lista ordenada por puntuacion descendente
	 */
	public List<ProductoTienda> ordenarPorPuntuacion() {
	    List<ProductoTienda> nuevaLista = new ArrayList<>(this.getProductos());
	    Collections.sort(nuevaLista, (a, b) -> Float.compare(b.getValoracionMedia(), a.getValoracionMedia()));
	    return nuevaLista;
	}

	/**
	 * Ordena los productos por numero de comentarios de mayor a menor.
	 * 
	 * @return nueva lista ordenada por cantidad de reseñas descendente
	 */
	public List<ProductoTienda> ordenarPorComentarios() {
	    List<ProductoTienda> nuevaLista = new ArrayList<>(this.getProductos());
	    Collections.sort(nuevaLista, (a, b) -> b.getReseñas().size() - a.getReseñas().size());
	    return nuevaLista;
	}

	/**
	 * Ordena los productos alfabeticamente por nombre.
	 * 
	 * @param ascendente true para A-Z, false para Z-A
	 * @return nueva lista ordenada alfabeticamente
	 */
	public List<ProductoTienda> ordenarPorAlfabetico(boolean ascendente) {
	    List<ProductoTienda> nuevaLista = new ArrayList<>(this.getProductos());
	    if (ascendente) {
	        Collections.sort(nuevaLista, (a, b) -> a.getNombre().compareTo(b.getNombre()));
	    } else {
	        Collections.sort(nuevaLista, (a, b) -> b.getNombre().compareTo(a.getNombre()));
	    }
	    return nuevaLista;
	}
	
	/**
	 * Ordena los productos por numero de ventas de mayor a menor.
	 * 
	 * @return nueva lista ordenada por ventas descendente
	 */
	public List<ProductoTienda> ordenarPorVentas() {
	    List<ProductoTienda> nuevaLista = new ArrayList<>(this.getProductos());
	    Collections.sort(nuevaLista, (a, b) -> b.getVentas() - a.getVentas());
	    return nuevaLista;
	}
	
	/**
	 * Busca un producto en el catalogo por su nombre exacto.
	 * 
	 * @param nombre nombre del producto a buscar
	 * @return el producto si se encuentra, null en caso contrario
	 */
	private ProductoTienda buscarPorNombre(String nombre) {
	    for (ProductoTienda prod : this.getProductos()) {
	        if (prod.getNombre().equals(nombre)) {
	            return prod;
	        }
	    }
	    return null;
	}
	
	/**
	 * Busca un producto en el catalogo por su ID exacto.
	 * * @param id Identificador unico del producto
	 * @return el producto si se encuentra, null en caso contrario
	 */
	public ProductoTienda buscarPorID(UUID id) {
	    for (ProductoTienda prod : this.getProductos()) {
	        if (prod.getID().equals(id)) {
	            return prod;
	        }
	    }
	    return null;
	}
	
	/**
	 * Carga productos desde un fichero de texto.
	 * Cada linea del fichero representa un producto con sus campos separados por ";".
	 * Si ya existe un producto con el mismo nombre, solo se le suma el stock.
	 * 
	 * @param rutaFichero ruta del fichero .txt a cargar
	 */
	public void cargarStockDesdeFichero(String rutaFichero) {
	    BufferedReader lector = null;

	    try {
	        lector = new BufferedReader(new FileReader(rutaFichero));
	        String linea;

	        // saltamos la cabecera
	        lector.readLine();

	        while ((linea = lector.readLine()) != null) {
	            String[] campos = linea.split(";", -1);

	            String tipo = campos[0];

	            UUID idFichero;
	            try {
	                idFichero = UUID.fromString(campos[1]);
	            } catch (IllegalArgumentException e) {
	                System.out.println("Error: El ID del producto '" + campos[2] + "' no tiene un formato UUID válido. Se salta este producto.");
	                continue;
	            }
	            
	            String nombre = campos[2];
	            String descripcion = campos[3];
	            float precio = Float.parseFloat(campos[4]);
	            int stock = Integer.parseInt(campos[5]);
	            String categorias = campos[6]; // separadas por comas

	            ProductoTienda existente = buscarPorID(idFichero);
	            if (existente != null) {
	                // Si ya existe (ej: estamos recargando stock de un producto ya creado)
	                existente.añadirStock(stock);
	                continue;
	            }

	            ProductoTienda nuevo = null;

	            // CORRECCIÓN 3: Le pasamos a los constructores el idFichero, NO uno random
	            if (tipo.equals("C")) {
	                int paginas = Integer.parseInt(campos[7]);
	                String autor = campos[8];
	                String editorial = campos[9];
	                int año = Integer.parseInt(campos[10]);
	                nuevo = new Comic(idFichero, nombre, descripcion, "", precio, stock,
	                                  paginas, autor, editorial, año);

	            } else if (tipo.equals("J")) {
	                int jugadores = Integer.parseInt(campos[11]);
	                String rangoEdad = campos[12];
	                TipoJuego tipoJuego = TipoJuego.valueOf(campos[13].toLowerCase());
	                nuevo = new JuegoDeMesa(idFichero, nombre, descripcion, "", precio, stock,
	                                        jugadores, rangoEdad, tipoJuego);

	            } else if (tipo.equals("F")) {
	                String marca = campos[14];
	                String material = campos[15];
	                String dimensiones = campos[16];
	                nuevo = new Figura(idFichero, nombre, descripcion, "", precio, stock,
	                                   marca, material, dimensiones);
	            }

	            if (nuevo != null) {
	                // asignar categorias al producto
	                if (!categorias.isEmpty()) {
	                    String[] cats = categorias.split(",");
	                    for (String catNombre : cats) {
	                        Categoria cat = buscarOCrearCategoria(catNombre.trim());
	                        nuevo.añadeCategoria(cat);
	                    }
	                }
	                this.altaProducto(nuevo);
	            }
	        }

	    } catch (FileNotFoundException e) {
	        System.out.println("No se encontró el fichero: " + rutaFichero);
	    } catch (IOException e) {
	        System.out.println("Error al leer el fichero: " + rutaFichero);
	    } finally {
	        try {
	            if (lector != null) {
	                lector.close();
	            }
	        } catch (IOException e) {
	            System.out.println("Error al cerrar el fichero");
	        }
	    }
	}

	/**
	 * Busca o crea una categoria dependiendo si existe.
	 * 
	 * @param nombre nombre del producto a buscar
	 * @return el producto si se encuentra, null en caso contrario
	 */
	private Categoria buscarOCrearCategoria(String nombre) {
	    List<Categoria> categorias = Sistema.getInstancia().getCategorias();
	    for (Categoria cat : categorias) {
	        if (cat.getNombre().equals(nombre)) {
	            return cat;
	        }
	    }
	    return Sistema.getInstancia().crearCategoria(nombre, "");
	}
}
