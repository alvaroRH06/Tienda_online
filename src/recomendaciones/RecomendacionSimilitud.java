package recomendaciones;

import java.util.*;
import usuarios.Cliente;
import productos.*;
import pedidos.*;

/**
 * Estrategia de recomendación basada en filtrado colaborativo 
 */
public class RecomendacionSimilitud extends Recomendacion {
	private static final long serialVersionUID = 1L;	
    private List<Cliente> todosLosClientes;

    /**
     * Constructor que inicializa la estrategia con la lista global de clientes.
     * @param clientes Lista de todos los clientes registrados en el sistema.
     */
    public RecomendacionSimilitud(List<Cliente> clientes) {
        this.todosLosClientes = clientes;
    }

    /**
     * Genera recomendaciones buscando "vecinos" similares en el sistema.
     * * @param c El cliente para el que se desean generar las sugerencias.
     * @return Lista de productos recomendados ordenados por la puntuación calculada (score).
     */
    @Override
    public List<Producto> recomendar(Cliente c) {
        Map<Producto, Double> mapaScores = new HashMap<>();

        for (Cliente otro : todosLosClientes) {
            if (otro.getID() == c.getID()) continue;

            double similitud = calcularSimilitudCoseno(c, otro);

            if (similitud > 0) {
                for (Pedido pedOtro : otro.getPedidosCliente()) {
                    for (ProductoCarrito pcOtro : pedOtro.getProductosComprados()) {
                        ProductoTienda p = pcOtro.getProducto();
                        
                        if (p instanceof Pack || p.getValoracionMedia() < 3 || yaComprado(c, p)) continue;

                        double contribucion = similitud * p.getValoracionMedia();
                        mapaScores.put(p, mapaScores.getOrDefault(p, 0.0) + contribucion);
                    }
                }
            }
        }
        return ordenarResultados(mapaScores);
    }


    /**
     * Calcula la similitud de coseno entre dos perfiles de usuario
     * * @param c1 Primer cliente para la comparación.
     * @param c2 Segundo cliente para la comparación.
     * @return Valor entre 0 y 1 que representa el grado de similitud.
     */
    private double calcularSimilitudCoseno(Cliente c1, Cliente c2) {
        Map<UUID, Float> v1 = obtenerVectorValoraciones(c1);
        Map<UUID, Float> v2 = obtenerVectorValoraciones(c2);

        double productoPunto = 0.0;
        double normaV1 = 0.0;
        double normaV2 = 0.0;

        for (UUID id : v1.keySet()) {
            float val1 = v1.get(id);
            if (v2.containsKey(id)) {
                productoPunto += val1 * v2.get(id);
            }
            normaV1 += Math.pow(val1, 2);
        }

        for (float val2 : v2.values()) {
            normaV2 += Math.pow(val2, 2);
        }

        if (normaV1 == 0 || normaV2 == 0) return 0.0;

        return productoPunto / (Math.sqrt(normaV1) * Math.sqrt(normaV2));
    }

    /**
     * Transforma el historial de compras y valoraciones de un cliente en un vector numérico.
     * * @param c Cliente a procesar.
     * @return Mapa que asocia el identificador del producto con su valoración media.
     */
    private Map<UUID, Float> obtenerVectorValoraciones(Cliente c) {
        Map<UUID, Float> vector = new HashMap<>();
        for (Pedido p : c.getPedidosCliente()) {
            for (ProductoCarrito pc : p.getProductosComprados()) {
                vector.put(pc.getProducto().getID(), pc.getProducto().getValoracionMedia());
            }
        }
        return vector;
    }

    /**
     * Verifica si el cliente ya ha adquirido previamente un producto concreto
     * * @param c Cliente a validar.
     * @param p Producto a buscar en el historial.
     * @return true si el producto ya existe en los pedidos del cliente.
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
     * Ordena el mapa de resultados por score de forma descendente
     * * @param mapa Mapa con los productos candidatos y sus puntuaciones.
     * @return Lista de productos final ordenada por relevancia.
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