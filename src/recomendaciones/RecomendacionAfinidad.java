package recomendaciones;

import java.util.*;
import usuarios.Cliente;
import productos.*;
import pedidos.*;

/**
 * Estrategia de recomendación basada en la afinidad de categorías 
 */
public class RecomendacionAfinidad extends Recomendacion {
	private static final long serialVersionUID = 1L;	
    private List<Categoria> todasCategorias;

    /**
     * Constructor que inicializa la estrategia con el catálogo de categorías del sistema.
     * * @param categorias Lista de todas las categorías que contienen productos.
     */
    public RecomendacionAfinidad(List<Categoria> categorias) {
        this.todasCategorias = categorias;
    }

    /**
     * Genera recomendaciones personalizadas analizando el historial del cliente.
     * * @param c El cliente para el que se calculan las afinidades.
     * @return Lista de productos ordenados por relevancia (score) descendente
     */
    @Override
    public List<Producto> recomendar(Cliente c) {
        Map<Categoria, Double> perfilUsuario = new HashMap<>();
        
        for (Pedido ped : c.getPedidosCliente()) {
            for (ProductoCarrito pc : ped.getProductosComprados()) {
                ProductoTienda p = pc.getProducto();
                double peso = p.getValoracionMedia(); 
                
                for (Categoria cat : p.getCategorias()) {
                    perfilUsuario.put(cat, perfilUsuario.getOrDefault(cat, 0.0) + peso);
                }
            }
        }

        
        Map<Producto, Double> mapaScores = new HashMap<>();
        for (Categoria catGlobal : todasCategorias) {
            for (Producto p : catGlobal.getProductos()) {
                
                if (!(p instanceof ProductoTienda) || p instanceof Pack || yaComprado(c, p)) continue;
                
                ProductoTienda pt = (ProductoTienda) p;
                if (pt.getValoracionMedia() < 3) continue; 

                double score = 0;
                for (Categoria catProd : pt.getCategorias()) {
                    score += perfilUsuario.getOrDefault(catProd, 0.0);
                }
                
                if (score > 0) {
                    mapaScores.put(pt, score);
                }
            }
        }

        return ordenarResultados(mapaScores);
    }

    /**
     * Verifica si un producto ya forma parte del historial de compras del cliente.
     * * @param c El cliente a consultar.
     * @param p El producto a verificar.
     * @return true si el producto ya ha sido adquirido
     */
    private boolean yaComprado(Cliente c, Producto p) {
        for (Pedido ped : c.getPedidosCliente()) {
            for (ProductoCarrito pc : ped.getProductosComprados()) {
                if (pc.getProducto().getID().equals(p.getID())) return true;
            }
        }
        return false;
    }

    /**
     * Transforma el mapa de puntuaciones en una lista de productos ordenada.
     * * @param mapa Mapa que vincula cada producto con su score de afinidad.
     * @return Lista de productos ordenada de mayor a menor relevancia
     */
    private List<Producto> ordenarResultados(Map<Producto, Double> mapa) {
        List<Map.Entry<Producto, Double>> lista = new ArrayList<>(mapa.entrySet());
        lista.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        List<Producto> resultado = new ArrayList<>();
        for (Map.Entry<Producto, Double> entrada : lista) {
            resultado.add(entrada.getKey());
        }
        return resultado;
    }
}