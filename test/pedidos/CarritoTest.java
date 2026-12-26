package pedidos;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Date;
import java.lang.reflect.Field;
import productos.Figura;
import usuarios.Cliente;
import descuentos.Descuento;
import descuentos.DescuentoFijoPorcentaje;


class CarritoTest {
    private Carrito carrito;
    private Figura figura1;
    private ProductoCarrito item1;
    private Cliente clienteTest;

    @BeforeEach
    void setUp() throws Exception {
        carrito = new Carrito();
        
        
        figura1 = new Figura(UUID.randomUUID(), "Batman", "Figura DC", "bat.jpg", 50.0f, 20, "McFarlane", "PVC", "18cm");
        item1 = new ProductoCarrito(figura1, 2); 
        
        
        clienteTest = new Cliente("userTest", "pass123", "12345678X", 101, new Date());
    }

    @Test
    void testCalcularDescuentoEspecifico() {
        carrito.añadirProducto(item1);
        
        
        List<productos.ProductoTienda> lista = new ArrayList<>();
        lista.add(figura1);
        Descuento d = new DescuentoFijoPorcentaje(99L, new java.util.Date(), new java.util.Date(), "10%", lista, 10, false);
        
        
        assertEquals(10.0, carrito.calcularDescuento(d), 0.001);
    }
    
    @Test
    void testCambiarTiempoReservaCarrito() {
        
        assertTrue(Carrito.cambiarTiempoReservaCarrito(24));
        assertEquals(24, Carrito.getTiempoReserva());
        
        
        assertFalse(Carrito.cambiarTiempoReservaCarrito(-5));
        assertEquals(24, Carrito.getTiempoReserva());
    }
    
    @Test
    void testCalcularTodosLosDescuentos() {
        carrito.añadirProducto(item1);
        
        
        Date ayer = new Date(System.currentTimeMillis() - 86400000);
        Date mañana = new Date(System.currentTimeMillis() + 86400000);
        
        List<productos.ProductoTienda> lista = new ArrayList<>();
        lista.add(figura1);
        
       
        Descuento d = new DescuentoFijoPorcentaje(500L, ayer, mañana, "Oferta", lista, 20, false);
        List<Descuento> sistema = new ArrayList<>();
        sistema.add(d);
        
        
        double ahorro = carrito.calcularTodosLosDescuentos(sistema);
        assertEquals(20.0, ahorro, 0.001);
    }

    @Test
    void testRealizarCompraExito() throws Exception {
        carrito.añadirProducto(item1);
        
       
        Field f = clienteTest.getClass().getDeclaredField("numeroTarjeta");
        f.setAccessible(true);
        f.set(clienteTest, "1234567812345670"); 

        List<Descuento> desc = new ArrayList<>();
        
        Pedido p = carrito.realizarCompra(clienteTest, desc);
        
        assertNotNull(p);
        assertEquals(100.0, p.getPrecioPagado(), 0.001);
        assertTrue(carrito.getProductos().isEmpty()); 
    }

    
    @Test
    void testRealizarCompraCarritoVacio() {
        Pedido p = carrito.realizarCompra(clienteTest, new ArrayList<>());
        assertNull(p);
    }
    @Test
    void testLimpiarSiCaducadoNoExpirado() {
        carrito.añadirProducto(item1);
        
        boolean resultado = carrito.limpiarSiCaducado();
         
        assertFalse(resultado);
        assertEquals(1, carrito.getProductos().size());
    }

    @Test
    void testLimpiarSiCaducadoExpirado() throws Exception {
        java.lang.reflect.Field fStock = figura1.getClass().getSuperclass().getDeclaredField("stock");
        java.lang.reflect.Field fReser = figura1.getClass().getSuperclass().getDeclaredField("stockReservado");
        fStock.setAccessible(true);
        fReser.setAccessible(true);
        fStock.set(figura1, 20);
        fReser.set(figura1, 0);

        
        ProductoCarrito itemCaducado = new ProductoCarrito(figura1, 5); 
        itemCaducado.reservarStock(); 
        
        
        carrito.vaciarCarrito(); 
        carrito.añadirProducto(itemCaducado);
        
        java.lang.reflect.Field fieldFecha = itemCaducado.getClass().getDeclaredField("fechaProductoAñadido");
        fieldFecha.setAccessible(true);
        fieldFecha.set(itemCaducado, java.time.LocalDateTime.now().minusHours(100));
        
        boolean resultado = carrito.limpiarSiCaducado();
        
        assertTrue(resultado, "El método debería detectar la caducidad");
        assertTrue(carrito.getProductos().isEmpty(), "El carrito debería haberse vaciado");
        
        assertEquals(20, figura1.getStock(), "El stock debería haber vuelto a 20");
        assertEquals(0, figura1.getStockReservado(), "El stock reservado debería haber vuelto a 0");
    }
}
