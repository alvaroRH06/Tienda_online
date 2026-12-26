package notificaciones;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import descuentos.DescuentoFijoPorcentaje;
import productos.Comic;
import productos.Figura;

class NotificacionDescuentoTest {

    private Date fechaTest;
    private Comic comic;
    private Figura figura;
    private DescuentoFijoPorcentaje descuentoReal;

    @BeforeEach
    void setUp() {
        fechaTest = new Date();
        
        comic = new Comic(UUID.randomUUID(), "Spiderman", "Comic Marvel",
                "spiderman.jpg", 15.0f, 10, 24, "Stan Lee", "Marvel", 1962);
        figura = new Figura(UUID.randomUUID(), "Goku", "Figura DBZ",
                "goku.jpg", 40.0f, 5, "Bandai", "PVC", "20x10x5");

        
        Date fechaFin = new Date(fechaTest.getTime() + 100000000L);
        descuentoReal = new DescuentoFijoPorcentaje(1L, fechaTest, fechaFin, "Rebajas de verano", new ArrayList<>(), 20, true); 
    }

    // ===================== Constructor y Getters =====================

    @Test
    void testConstructor() {
        NotificacionDescuento noti = new NotificacionDescuento(fechaTest, descuentoReal);

        assertEquals("Descuento", noti.getTitulo());
        assertEquals("Nuevo descuento aplicado", noti.getMensaje());
        assertEquals(fechaTest, noti.getFecha());
        assertEquals(descuentoReal, noti.getDescuento());
    }

    // ===================== Tests del toString() =====================

    @Test
    void testToStringUnProducto() {
        descuentoReal.agregarProducto(comic);

        NotificacionDescuento noti = new NotificacionDescuento(fechaTest, descuentoReal);
        String resultado = noti.toString();

        assertTrue(resultado.contains("este producto: " + comic.toString()));
        assertTrue(resultado.contains("al producto " + comic.toString() + "."));
    }

    @Test
    void testToStringVariosProductos() {
        // Añadimos varios productos
        descuentoReal.agregarProducto(comic);
        descuentoReal.agregarProducto(figura);

        NotificacionDescuento noti = new NotificacionDescuento(fechaTest, descuentoReal);
        String resultado = noti.toString();

        String nombresEsperados = comic.toString() + ", " + figura.toString();
        
        assertTrue(resultado.contains("estos productos: " + nombresEsperados));
        assertTrue(resultado.contains("a los productos " + nombresEsperados + "."));
    }

    @Test
    void testToStringSinProductos() {
        NotificacionDescuento noti = new NotificacionDescuento(fechaTest, descuentoReal);
        String resultado = noti.toString();

        assertTrue(resultado.contains("estos productos: ningún producto"));
        assertTrue(resultado.contains("a los productos ningún producto."));
    }
}