package pedidos;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;


import productos.Figura;
import usuarios.Cliente;
import enums.EstadoPedido;


class PedidoTest {
    private Pedido pedido;
    private List<ProductoCarrito> productos;
    private double precioTotal;
    private Cliente clientePrueba;

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        Figura f = new Figura(UUID.randomUUID(), "Gandalf", "Mago", "gandalf.jpg", 60.0f, 5, "Weta", "Resina", "20cm");
        productos.add(new ProductoCarrito(f, 1));
        clientePrueba = new Cliente("user123", "pass.1234", "12345678X", 1, new Date());
        
        precioTotal = 60.0;
        pedido = new Pedido(precioTotal, productos,clientePrueba);
    }

    @Test
    void testConstructorYEstadoInicial() {
        assertNotNull(pedido.getId());
        
        assertEquals(precioTotal, pedido.getPrecioPagado(), 0.001); 
        
        assertEquals(EstadoPedido.pagado, pedido.getEstado());
      
        assertNotSame(productos, pedido.getProductosComprados()); 
        assertEquals(1, pedido.getProductosComprados().size());
    }

    @Test
    void testGenerarCodigoRecogida() {
        String codigo = pedido.getCodigoRecogida();
        
        assertNotNull(codigo); 
        assertTrue(codigo.startsWith("REC-")); 
        
        LocalDateTime ahora = LocalDateTime.now();
        String mesAño = "" + ahora.getMonthValue() + ahora.getYear();
        assertTrue(codigo.endsWith(mesAño));
    }

    @Test
    void testActualizarEstadoPedido() {
        pedido.actualizarEstadoPedido(EstadoPedido.listo);
        
        assertEquals(EstadoPedido.listo, pedido.getEstado());
    }
}