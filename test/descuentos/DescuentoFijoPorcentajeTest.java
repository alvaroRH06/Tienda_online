package descuentos;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import productos.Figura;
import productos.ProductoTienda;


class DescuentoFijoPorcentajeTest {

    private DescuentoFijoPorcentaje descuentoFijo;
    private DescuentoFijoPorcentaje descuentoPorcentual;
    private List<ProductoTienda> productos;
    private Figura figuraPrueba;

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        figuraPrueba = new Figura(UUID.randomUUID(), "Estatua Batman", "Resina 1/4", "batman.jpg", 100.0f, 10, "Sideshow", "Resina", "50cm");
        productos.add(figuraPrueba);

        descuentoFijo = new DescuentoFijoPorcentaje(301L, new Date(), new Date(), "10€ menos por unidad", productos, 10, true);
        
        descuentoPorcentual = new DescuentoFijoPorcentaje(302L, new Date(), new Date(), "15% de descuento", productos, 15, false);
    }

    @Test
    void testCalcularRebajaFija() {
        double rebaja = descuentoFijo.calcularRebaja(100.0, 2);
        assertEquals(20.0, rebaja, 0.001);
    }

    @Test
    void testCalcularRebajaFijaLimite() {
        DescuentoFijoPorcentaje descCaro = new DescuentoFijoPorcentaje(303L, new Date(), new Date(), "Error", productos, 150, true);

        double rebaja = descCaro.calcularRebaja(100.0, 1);
        assertEquals(100.0, rebaja, 0.001); 
    }

    @Test
    void testCalcularRebajaPorcentual() {
        double rebaja = descuentoPorcentual.calcularRebaja(100.0, 2);
        assertEquals(30.0, rebaja, 0.001);
    }

    @Test
    void testGetters() {
        assertEquals(10, descuentoFijo.getValorDescuento()); 
        assertTrue(descuentoFijo.getEsFijo());
        
        assertEquals(15, descuentoPorcentual.getValorDescuento());
        assertFalse(descuentoPorcentual.getEsFijo());
    }

    @Test
    void testGettersHeredados() {
        assertEquals(301L, descuentoFijo.getID());
        assertEquals("10€ menos por unidad", descuentoFijo.getDescripcion());
        assertEquals(productos, descuentoFijo.getProductos());
    }
}
