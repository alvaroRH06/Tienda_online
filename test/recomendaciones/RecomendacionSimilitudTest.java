package recomendaciones;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

import productos.Figura;
import productos.Producto;
import productos.Reseña;
import usuarios.Cliente;
import pedidos.Pedido;
import pedidos.ProductoCarrito;

class RecomendacionSimilitudTest {

    private RecomendacionSimilitud estrategia;
    private Cliente clienteA;
    private Cliente clienteB;
    private Figura figuraComun;
    private Figura figuraObjetivo;

    @BeforeEach
    void setUp() throws Exception {
        figuraComun = new Figura(UUID.randomUUID(), "Figura A", "Común", "url1", 20.0f, 10, "Marca", "PVC", "10cm");
        figuraComun.añadirReseña(new Reseña(5, "Top")); 

        figuraObjetivo = new Figura(UUID.randomUUID(), "Figura B", "Recomendación", "url2", 25.0f, 10, "Marca", "PVC", "10cm");
        figuraObjetivo.añadirReseña(new Reseña(4, "Buena")); 

        clienteA = new Cliente("userA", "passA", "11111111A", 1, new Date());
        clienteB = new Cliente("userB", "passB", "22222222B", 2, new Date());

        List<ProductoCarrito> compraComun = new ArrayList<>();
        compraComun.add(new ProductoCarrito(figuraComun, 1));
        
        clienteA.añadirPedido(new Pedido(20.0, compraComun,clienteA));
        clienteB.añadirPedido(new Pedido(20.0, compraComun,clienteB));

        List<ProductoCarrito> compraExtra = new ArrayList<>();
        compraExtra.add(new ProductoCarrito(figuraObjetivo, 1));
        clienteB.añadirPedido(new Pedido(25.0, compraExtra,clienteB));

        List<Cliente> clientesSistema = new ArrayList<>();
        clientesSistema.add(clienteA);
        clientesSistema.add(clienteB);
        
        estrategia = new RecomendacionSimilitud(clientesSistema);
    }

    @Test
    void testRecomendarPorSimilitudDeUsuarios() {
        List<Producto> sugerencias = estrategia.recomendar(clienteA);

        assertNotNull(sugerencias);
        assertFalse(sugerencias.isEmpty());
        assertEquals(figuraObjetivo.getID(), sugerencias.get(0).getID());
    }

    @Test
    void testNoRecomendarLoYaComprado() {
        List<Producto> sugerencias = estrategia.recomendar(clienteA);
        
        for(Producto p : sugerencias) {
            assertNotEquals(figuraComun.getID(), p.getID());
        }
    }

    @Test
    void testSimilitudCeroSinComprasComunes() {
        Cliente clienteC = new Cliente("userC", "passC", "33333333C", 3, new Date());
        
        List<Producto> sugerencias = estrategia.recomendar(clienteC);       
        assertTrue(sugerencias.isEmpty());
    }
}