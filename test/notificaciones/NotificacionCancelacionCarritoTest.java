package notificaciones;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pedidos.Carrito;
import usuarios.Cliente;


class NotificacionCancelacionCarritoTest {

    private NotificacionCancelacionCarrito notificacion;
    private Date fechaTest;

    @BeforeEach
    void setUp() {
        fechaTest = new Date();
        notificacion = new NotificacionCancelacionCarrito(fechaTest);
    }

    // ===================== Constructor y Heredados =====================

    @Test
    void testConstructorInicializaCorrectamente() {
        assertEquals("Aviso: Carrito Cancelado", notificacion.getTitulo());
        assertEquals(fechaTest, notificacion.getFecha());
        assertNotNull(notificacion.getID());
        assertFalse(notificacion.getLectura()); // Por defecto debe nacer "no leída"
    }

    @Test
    void testMensajeDinamicoIncluyeTiempoReserva() {
        // Obtenemos el tiempo actual del carrito para comprobar que el string lo incluye
        int tiempoReserva = Carrito.getTiempoReserva();
        String mensajeEsperado = "Tu carrito ha sido cancelado automáticamente porque han pasado más de " + 
                                 tiempoReserva + " horas sin completarse el pago. " +
                                 "El stock de los productos ha sido devuelto a la tienda.";
        
        assertEquals(mensajeEsperado, notificacion.getMensaje());
    }

    // ===================== Métodos Heredados de Notificaciones =====================

    @Test
    void testMarcarComoLeida() {
        notificacion.marcarComoLeida();
        assertTrue(notificacion.getLectura());
    }

    @Test
    void testMarcarComoNoLeida() {
        notificacion.marcarComoLeida(); // La leemos primero
        notificacion.marcarComoNoLeida(); // La volvemos a desmarcar
        assertFalse(notificacion.getLectura());
    }

    @Test
    void testMandarNotificaciones() {
        // Simulamos un cliente para enviarle la notificación
        Cliente cliente = new Cliente("userTest", "pass", "12345678Z", 1, new Date());
        
        Notificacion enviada = notificacion.mandarNotificaciones(cliente);
        
        assertNotNull(enviada);
        assertEquals(1, cliente.getNotificaciones().size());
        assertEquals(notificacion, cliente.getNotificaciones().get(0));
    }

    @Test
    void testMandarNotificacionesUsuarioNull() {
        Notificacion enviada = notificacion.mandarNotificaciones(null);
        assertNull(enviada);
    }
}