package estadisticas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import catalogos.CatalogoIntercambio;
import intercambios.IntercambioAceptado;
import intercambios.Oferta;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.ObjetoIntercambio;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Usuario;

/**
 * Panel de estadisticas del sistema, accesible solo por el gestor.
 * Calcula recaudaciones mensuales, rankings de productos y rankings de usuarios.
 * Implementado como singleton.
 * Obtiene los datos de los usuarios a traves de Sistema y las tasaciones
 * a traves del CatalogoIntercambio.
 */
public class PanelEstadisticas implements Serializable{
	private static final long serialVersionUID = 1L;
	private static PanelEstadisticas instancia;

    private CatalogoIntercambio catalogo;

    /**
     * Constructor privado para el patron Singleton.
     * Inicializa la conexion con el catalogo de intercambios.
     */
    private PanelEstadisticas() {
        this.catalogo = CatalogoIntercambio.getInstancia();
    }

    /**
     * Devuelve la unica instancia del panel de estadisticas.
     * Si no existe, la crea.
     * 
     * @return la instancia de PanelEstadisticas
     */
    public static PanelEstadisticas getInstancia() {
        if (instancia == null) {
            instancia = new PanelEstadisticas();
        }
        return instancia;
    }
    
    /**
     * Obtiene todos los clientes registrados en el sistema.
     * Filtra la lista de usuarios para quedarse solo con los de tipo Cliente.
     * 
     * @return lista de clientes del sistema
     */
    private List<Cliente> obtenerClientes() {
        List<Cliente> clientes = new ArrayList<>();
        for (Usuario u : Sistema.getInstancia().getUsuarios()) {
            if (u instanceof Cliente) {
                clientes.add((Cliente) u);
            }
        }
        return clientes;
    }

    /**
     * Calcula la recaudacion por ventas de productos en un mes concreto.
     * Recorre los pedidos de todos los clientes y suma los que correspondan al mes y año.
     * 
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return la recaudacion total por ventas de productos en ese mes
     */
    public double recaudacionMensualProductos(int mes, int año) {
        double total = 0;
        for (Cliente cliente : this.obtenerClientes()) {
            for (Pedido pedido : cliente.getPedidosCliente()) {
                if (pedido.getFechaPedido().getMonthValue() == mes &&
                    pedido.getFechaPedido().getYear() == año) {
                    total += pedido.getPrecioPagado();
                }
            }
        }
        return total;
    }

    /**
     * Calcula la recaudacion por comisiones de tasaciones en un mes concreto.
     * Recorre los objetos del catalogo de intercambio y suma las tasaciones del mes.
     * 
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return la recaudacion total por tasaciones en ese mes
     */
    public double recaudacionMensualTasaciones(int mes, int año) {
        double total = 0;
        for (ObjetoIntercambio obj : this.catalogo.getProductos()) {
            if (obj.getCuantiaTasacionPagada() > 0 && obj.getFechaTasacion() != null) {
                if (obj.getFechaTasacion().getMonthValue() == mes &&
                    obj.getFechaTasacion().getYear() == año) {
                    total += obj.getCuantiaTasacionPagada();
                }
            }
        }
        return total;
    }

    /**
     * Calcula la recaudacion total del mes sumando ventas de productos y tasaciones.
     * 
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return la recaudacion total del mes
     */
    public double gananciasMensualesTotal(int mes, int año) {
        return recaudacionMensualProductos(mes, año) + recaudacionMensualTasaciones(mes, año);
    }

    /**
     * Genera el ranking de productos mas vendidos en un mes.
     * Cada entrada contiene el producto y un array con [ventas, ganancia].
     * Ordenado de mas a menos vendidos.
     * 
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return lista de entradas producto-datos ordenada por ventas descendente
     */
    public List<Map.Entry<ProductoTienda, int[]>> rankingProductos(int mes, int año) {
        Map<ProductoTienda, int[]> mapa = new HashMap<>();
        int cant;
        ProductoTienda prod;

        for (Cliente cliente : this.obtenerClientes()) {
            for (Pedido pedido : cliente.getPedidosCliente()) {
                if (pedido.getFechaPedido().getMonthValue() != mes ||
                    pedido.getFechaPedido().getYear() != año) {
                    continue;
                }
                for (ProductoCarrito pc : pedido.getProductosComprados()) {
                    prod = pc.getProducto();
                    cant = pc.getCantidad();

                    if (!mapa.containsKey(prod)) {
                        mapa.put(prod, new int[]{0, 0});
                    }
                    mapa.get(prod)[0] += cant;
                    mapa.get(prod)[1] += (int)(prod.getPrecio() * cant);
                }
            }
        }

        List<Map.Entry<ProductoTienda, int[]>> ranking = new ArrayList<>(mapa.entrySet());
        Collections.sort(ranking, (a, b) -> b.getValue()[0] - a.getValue()[0]);
        return ranking;
    }
    
    /**
     * Cuenta los intercambios completados de una lista de ofertas en un mes concreto.
     * Metodo auxiliar usado por rankingUsuarios.
     * 
     * @param ofertas lista de ofertas a revisar
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return numero de intercambios completados en ese mes
     */
    private int contarIntercambiosMes(List<Oferta> ofertas, int mes, int año) {
        int count = 0;
        for (Oferta oferta : ofertas) {
            IntercambioAceptado ia = oferta.getIntercambio().getIntercambioAceptado();
            if (ia == null || !ia.getCompletado()) {
                continue;
            }
            if (ia.getFechaHoraCitacion().getMonthValue() == mes &&
                ia.getFechaHoraCitacion().getYear() == año) {
                count++;
            }
        }
        return count;
    }

    /**
     * Genera el ranking de usuarios con mayor actividad en un mes.
     * Cada entrada contiene el cliente y un array con [compras, intercambios, total].
     * Ordenado de mayor a menor actividad total.
     * 
     * @param mes mes a consultar (1-12)
     * @param año año a consultar
     * @return lista de entradas cliente-datos ordenada por actividad total descendente
     */
    public List<Map.Entry<Cliente, int[]>> rankingUsuarios(int mes, int año) {
        Map<Cliente, int[]> mapa = new HashMap<>();
        for (Cliente cliente : this.obtenerClientes()) {
            int compras = 0;
            for (Pedido pedido : cliente.getPedidosCliente()) {
                if (pedido.getFechaPedido().getMonthValue() == mes &&
                    pedido.getFechaPedido().getYear() == año) {
                    compras++;
                }
            }

            int intercambios = contarIntercambiosMes(cliente.getOfertasRealizadas(), mes, año)
                             + contarIntercambiosMes(cliente.getOfertasRecibidas(), mes, año);

            mapa.put(cliente, new int[]{compras, intercambios, compras + intercambios});
        }

        List<Map.Entry<Cliente, int[]>> ranking = new ArrayList<>(mapa.entrySet());
        Collections.sort(ranking, (a, b) -> b.getValue()[2] - a.getValue()[2]);
        return ranking;
    }
}
