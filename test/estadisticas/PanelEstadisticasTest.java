package estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import catalogos.CatalogoIntercambio;
import enums.EstadoObjeto;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.Comic;
import productos.Figura;
import productos.ObjetoIntercambio;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Cliente;

class PanelEstadisticasTest {

    private PanelEstadisticas panel;
    private Sistema sistema;
    private CatalogoIntercambio catalogoIntercambio;
    private Cliente cliente1;
    private Cliente cliente2;
    private Comic comic;
    private Figura figura;
    private int mesActual;
    private int añoActual;

    @BeforeEach
    void setUp() {
        sistema = Sistema.getInstancia();
        panel = PanelEstadisticas.getInstancia();
        catalogoIntercambio = CatalogoIntercambio.getInstancia();
        catalogoIntercambio.vaciarCatalogo();

        String id = String.valueOf(System.nanoTime());
        cliente1 = sistema.registrarCliente("user1_" + id, "pass1", "11111111A");
        cliente2 = sistema.registrarCliente("user2_" + id, "pass2", "22222222B");

        comic = new Comic(UUID.randomUUID(), "Batman", "Comic de Batman",
                "batman.jpg", 25.0f, 50, 48, "Frank Miller", "DC", 1987);
        figura = new Figura(UUID.randomUUID(), "Ironman", "Figura de Ironman",
                "ironman.jpg", 12.0f, 30, "Marvel", "PVC", "30x15x10");

        mesActual = LocalDateTime.now().getMonthValue();
        añoActual = LocalDateTime.now().getYear();
    }

    private Pedido crearPedidoConProductos(Cliente cliente, ProductoTienda producto, int cantidad) {
        ProductoCarrito pc = new ProductoCarrito(producto, cantidad);
        List<ProductoCarrito> lista = new ArrayList<>();
        lista.add(pc);
        Pedido pedido = new Pedido(producto.getPrecio() * cantidad, lista, cliente);
        cliente.añadirPedido(pedido);
        return pedido;
    }

    // ===================== recaudacionMensualProductos =====================

    @Test
    void testRecaudacionConUnPedido() {
        crearPedidoConProductos(cliente1, comic, 2);
        double resultado = panel.recaudacionMensualProductos(mesActual, añoActual);
        assertTrue(resultado >= 50.0);
    }

    @Test
    void testRecaudacionConVariosPedidosYClientes() {
        crearPedidoConProductos(cliente1, comic, 1);
        crearPedidoConProductos(cliente1, figura, 3);
        crearPedidoConProductos(cliente2, comic, 2);
        double resultado = panel.recaudacionMensualProductos(mesActual, añoActual);
        assertTrue(resultado >= 111.0);
    }

    @Test
    void testRecaudacionMesSinPedidos() {
        int mesSinDatos = (mesActual == 1) ? 12 : 1;
        int añoSinDatos = (mesActual == 1) ? añoActual - 1 : añoActual;
        double resultado = panel.recaudacionMensualProductos(mesSinDatos, añoSinDatos);
        assertEquals(0, resultado, 0.01);
    }

    // ===================== recaudacionMensualTasaciones =====================

    @Test
    void testRecaudacionTasacionesConObjetos() {
        ObjetoIntercambio obj1 = new ObjetoIntercambio(UUID.randomUUID(), "Obj1",
                "Desc", "foto.jpg", cliente1);
        obj1.setCuantiaTasacionPagada(7);
        obj1.realizarTasacion(30, EstadoObjeto.MuyBueno);

        ObjetoIntercambio obj2 = new ObjetoIntercambio(UUID.randomUUID(), "Obj2",
                "Desc", "foto.jpg", cliente2);
        obj2.setCuantiaTasacionPagada(7);
        obj2.realizarTasacion(20, EstadoObjeto.UsoLigero);

        catalogoIntercambio.altaProducto(obj1);
        catalogoIntercambio.altaProducto(obj2);

        double resultado = panel.recaudacionMensualTasaciones(mesActual, añoActual);
        assertEquals(14.0, resultado, 0.01);
    }

    @Test
    void testRecaudacionTasacionesSinObjetos() {
        double resultado = panel.recaudacionMensualTasaciones(mesActual, añoActual);
        assertEquals(0, resultado, 0.01);
    }

    @Test
    void testRecaudacionTasacionesObjetoSinTasar() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Obj",
                "Desc", "foto.jpg", cliente1);
        catalogoIntercambio.altaProducto(obj);
        double resultado = panel.recaudacionMensualTasaciones(mesActual, añoActual);
        assertEquals(0, resultado, 0.01);
    }

    // ===================== gananciasMensualesTotal =====================

    @Test
    void testGananciasTotalSumaCorrectamente() {
        crearPedidoConProductos(cliente1, comic, 1);

        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Obj",
                "Desc", "foto.jpg", cliente1);
        obj.setCuantiaTasacionPagada(7);
        obj.realizarTasacion(30, EstadoObjeto.Perfecto);
        catalogoIntercambio.altaProducto(obj);

        double productos = panel.recaudacionMensualProductos(mesActual, añoActual);
        double tasaciones = panel.recaudacionMensualTasaciones(mesActual, añoActual);
        double total = panel.gananciasMensualesTotal(mesActual, añoActual);

        assertEquals(productos + tasaciones, total, 0.01);
    }

    // ===================== rankingProductos =====================

    @Test
    void testRankingProductosOrdenado() {
        crearPedidoConProductos(cliente1, comic, 1);
        crearPedidoConProductos(cliente2, figura, 5);
        crearPedidoConProductos(cliente1, comic, 2);

        List<Map.Entry<ProductoTienda, int[]>> ranking = panel.rankingProductos(mesActual, añoActual);

        int ventasFigura = 0;
        int ventasComic = 0;
        int posFigura = -1;
        int posComic = -1;

        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getKey() == figura) {
                ventasFigura = ranking.get(i).getValue()[0];
                posFigura = i;
            }
            if (ranking.get(i).getKey() == comic) {
                ventasComic = ranking.get(i).getValue()[0];
                posComic = i;
            }
        }

        assertEquals(5, ventasFigura);
        assertEquals(3, ventasComic);
        assertTrue(posFigura < posComic);
    }

    @Test
    void testRankingProductosGananciaCorrecta() {
        crearPedidoConProductos(cliente1, comic, 4);

        List<Map.Entry<ProductoTienda, int[]>> ranking = panel.rankingProductos(mesActual, añoActual);

        for (Map.Entry<ProductoTienda, int[]> entry : ranking) {
            if (entry.getKey() == comic) {
                assertEquals(4, entry.getValue()[0]);
                assertEquals(100, entry.getValue()[1]);
            }
        }
    }

    @Test
    void testRankingProductosVacioMesSinDatos() {
        int mesSinDatos = (mesActual == 1) ? 12 : 1;
        int añoSinDatos = (mesActual == 1) ? añoActual - 1 : añoActual;

        List<Map.Entry<ProductoTienda, int[]>> ranking = panel.rankingProductos(mesSinDatos, añoSinDatos);
        assertEquals(0, ranking.size());
    }

    // ===================== rankingUsuarios =====================

    @Test
    void testRankingUsuariosOrdenadoPorCompras() {
        crearPedidoConProductos(cliente1, comic, 1);
        crearPedidoConProductos(cliente1, figura, 1);
        crearPedidoConProductos(cliente1, comic, 1);
        crearPedidoConProductos(cliente2, figura, 1);

        List<Map.Entry<Cliente, int[]>> ranking = panel.rankingUsuarios(mesActual, añoActual);

        int posCliente1 = -1;
        int posCliente2 = -1;
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getKey() == cliente1) posCliente1 = i;
            if (ranking.get(i).getKey() == cliente2) posCliente2 = i;
        }

        assertTrue(posCliente1 >= 0);
        assertTrue(posCliente2 >= 0);
        assertTrue(posCliente1 < posCliente2);
    }

    @Test
    void testRankingUsuariosDatosCorrectos() {
        crearPedidoConProductos(cliente1, comic, 1);
        crearPedidoConProductos(cliente1, figura, 1);

        List<Map.Entry<Cliente, int[]>> ranking = panel.rankingUsuarios(mesActual, añoActual);

        for (Map.Entry<Cliente, int[]> entry : ranking) {
            if (entry.getKey() == cliente1) {
                assertTrue(entry.getValue()[0] >= 2);
                assertEquals(0, entry.getValue()[1]);
                assertEquals(entry.getValue()[0] + entry.getValue()[1], entry.getValue()[2]);
            }
        }
    }

    @Test
    void testRankingUsuariosSinActividad() {
        List<Map.Entry<Cliente, int[]>> ranking = panel.rankingUsuarios(mesActual, añoActual);

        for (Map.Entry<Cliente, int[]> entry : ranking) {
            if (entry.getKey() == cliente1 || entry.getKey() == cliente2) {
                assertEquals(0, entry.getValue()[0]);
                assertEquals(0, entry.getValue()[1]);
                assertEquals(0, entry.getValue()[2]);
            }
        }
    }
}
