package recomendaciones;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Date;


import productos.Figura;
import productos.Producto;
import usuarios.Cliente;
import pedidos.ProductoCarrito;
import pedidos.Pedido;


class GestorRecomendacionesTest {

    private GestorRecomendaciones gestor;
    private Cliente clientePrueba;
    private Figura figura1;
    private Figura figura2;

    private class RecomendacionPrueba extends Recomendacion {
    	private static final long serialVersionUID = 1L;
        private List<Producto> listaSimulada;
        public RecomendacionPrueba(List<Producto> lista) { this.listaSimulada = lista; }
        @Override
        public List<Producto> recomendar(Cliente c) { return listaSimulada; }
    }

    @BeforeEach
    void setUp() throws Exception {
        gestor = GestorRecomendaciones.getInstancia();
        java.lang.reflect.Field field = gestor.getClass().getDeclaredField("estrategias");
        field.setAccessible(true);
        ((List<?>) field.get(gestor)).clear();

        clientePrueba = new Cliente("user123", "pass.1234", "12345678X", 1, new Date());
        figura1 = new Figura(UUID.randomUUID(), "Hulk", "Verde", "url", 30f, 10, "Marvel", "PVC", "20cm");
    }

    @Test
    void testSingleton() {
        GestorRecomendaciones otraInstancia = GestorRecomendaciones.getInstancia();
        assertSame(gestor, otraInstancia); 
    }

    @Test
    void testCambiarNumRecomendaciones() {
        assertTrue(gestor.cambiarNumRecomendaciones(5));
    }

    @Test
    void testFiltradoDuplicadosYLimites() {
        gestor.cambiarNumRecomendaciones(1);
        
        List<Producto> sugerencias = new ArrayList<>();
        sugerencias.add(figura1);
        sugerencias.add(figura1); 
        
        
        gestor.añadirEstrategia(new RecomendacionPrueba(sugerencias));
        
        List<Producto> resultado = gestor.generarRecomendaciones(clientePrueba);
        
        assertEquals(1, resultado.size());
        assertEquals(figura1, resultado.get(0));
    }

    @Test
    void testFiltroYaComprado() {
        gestor.cambiarNumRecomendaciones(5);
        
        List<ProductoCarrito> compra = new ArrayList<>();
        compra.add(new ProductoCarrito(figura1, 1));
        Pedido pedidoHistorico = new Pedido(30.0, compra,clientePrueba);
        
        clientePrueba.añadirPedido(pedidoHistorico);
        
        List<Producto> sugerencias = new ArrayList<>();
        sugerencias.add(figura1); 
        sugerencias.add(figura2); 
        
        gestor.añadirEstrategia(new RecomendacionPrueba(sugerencias));
        
        List<Producto> resultado = gestor.generarRecomendaciones(clientePrueba);
        
        assertEquals(1, resultado.size());
        assertFalse(resultado.contains(figura1));
        assertTrue(resultado.contains(figura2));
    }
}