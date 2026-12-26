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


class DescuentoUmbralTest {

    private DescuentoUmbral descuentoFijo;
    private DescuentoUmbral descuentoPorcentaje;
    private List<ProductoTienda> productos;
    private Figura figuraPrueba;

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        figuraPrueba = new Figura(UUID.randomUUID(), "Spider-Man", "Classic Suit", "spidey.jpg", 50.0f, 10, "Marvel", "PVC", "20cm");
        productos.add(figuraPrueba);

        descuentoFijo = new DescuentoUmbral(201L, new Date(), new Date(), "20€ menos si gastas 100€", productos, 100.0, 20.0, false);
        
        descuentoPorcentaje = new DescuentoUmbral(202L, new Date(), new Date(), "10% menos si gastas 100€", productos, 100.0, 10.0, true);
    }

    @Test
    void testCalcularRebajaBajoUmbral() {
        double rebaja = descuentoFijo.calcularRebaja(50.0, 1);
        assertEquals(0.0, rebaja, 0.001); 
    }

    @Test
    void testCalcularRebajaFijaAlcanzada() {
        double rebaja = descuentoFijo.calcularRebaja(50.0, 2);
        assertEquals(20.0, rebaja, 0.001);
    }

    @Test
    void testCalcularRebajaPorcentajeAlcanzada() {
        double rebaja = descuentoPorcentaje.calcularRebaja(50.0, 3);
        assertEquals(15.0, rebaja, 0.001);
    }

    @Test
    void testCalcularRebajaFijaMaximo() {
        DescuentoUmbral descExtremo = new DescuentoUmbral(203L, new Date(), new Date(), "Test", productos, 10.0, 100.0, false);
        
        double rebaja = descExtremo.calcularRebaja(50.0, 1);
        assertEquals(50.0, rebaja, 0.001);
    }

    @Test
    void testGetters() {
        assertEquals(100.0, descuentoFijo.getDineroUmbral(), 0.001);
        assertEquals(20.0, descuentoFijo.getValorDescuento(), 0.001);
        assertFalse(descuentoFijo.getEsPorcentaje());
        
        assertTrue(descuentoPorcentaje.getEsPorcentaje());
    }

    @Test
    void testGettersHeredados() {
        assertEquals(201L, descuentoFijo.getID());
        assertNotNull(descuentoFijo.getDescripcion()); 
        assertEquals(productos, descuentoFijo.getProductos());
    }
}
