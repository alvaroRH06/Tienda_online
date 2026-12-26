package notificaciones;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoPedido;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.Comic;
import usuarios.Cliente;

class NotificacionPedidoTest {

    private Date fechaTest;
    private Cliente comprador;
    private Comic comic;
    private ProductoCarrito prodCarrito1;
    private List<ProductoCarrito> listaProductos;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        fechaTest = new Date();
        
        comprador = new Cliente("mario", "pass123", "12345678A", 1, new Date());

        comic = new Comic(UUID.randomUUID(), "Spiderman", "Comic Marvel",
                "spiderman.jpg", 15.0f, 10, 24, "Stan Lee", "Marvel", 1962);
        
        prodCarrito1 = new ProductoCarrito(comic, 2); // 2 unidades de Spiderman

        listaProductos = new ArrayList<>();
        listaProductos.add(prodCarrito1);
        
        pedido = new Pedido(30.0, listaProductos, comprador);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructorParaEmpleado() {
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, true);

        assertEquals("NUEVO PEDIDO RECIBIDO", noti.getTitulo());
        assertTrue(noti.isParaEmpleado());
        assertEquals(pedido, noti.getPedido());
    }

    @Test
    void testConstructorParaCliente() {
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, false);

        assertEquals("Actualización de tu pedido", noti.getTitulo());
        assertFalse(noti.isParaEmpleado());
    }

    // ===================== Tests del toString() para EMPLEADO =====================

    @Test
    void testToStringParaEmpleado() {
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, true);
        String resultado = noti.toString();

        assertTrue(resultado.contains("AVISO PARA EMPLEADO (SECCIÓN PEDIDOS)"));
        
        assertTrue(resultado.contains("DNI: 12345678A"));
        assertTrue(resultado.contains("Código de Recogida: " + pedido.getCodigoRecogida()));
        
        assertTrue(resultado.contains("- 2x Spiderman"));
    }

    // ===================== Tests del toString() para CLIENTE =====================

    @Test
    void testToStringParaClienteEstadoPagado() {
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, false);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Tu pedido está pagado"));
        assertTrue(resultado.contains("Tu pago se ha procesado correctamente. En breve comenzaremos a prepararlo."));
    }

    @Test
    void testToStringParaClienteEstadoEnPreparacion() {
        pedido.actualizarEstadoPedido(EstadoPedido.enPreparacion);
        
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, false);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Tu pedido está enPreparacion"));
        assertTrue(resultado.contains("¡Buenas noticias! Tu pedido ya está en preparación. Te avisaremos cuando esté listo para recoger."));
    }

    @Test
    void testToStringParaClienteEstadoListo() {
        pedido.actualizarEstadoPedido(EstadoPedido.listo);
        
        NotificacionPedido noti = new NotificacionPedido(fechaTest, pedido, false);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Título: ¡Tu pedido está Listo para recoger!"));
        assertTrue(resultado.contains("indica el siguiente código en la recogida: " + pedido.getCodigoRecogida()));
    }
}