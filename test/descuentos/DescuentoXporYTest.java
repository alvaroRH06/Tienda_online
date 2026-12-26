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

class DescuentoXporYTest {

    private DescuentoXporY promo3x2;
    private DescuentoXporY promo2x1;
    private List<ProductoTienda> productos;
    private Figura figuraPrueba;

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        figuraPrueba = new Figura(UUID.randomUUID(), "Goku Ultra Instinct", "Figura resina", "goku.jpg", 30.0f, 15, "Banpresto", "PVC", "25cm");
        productos.add(figuraPrueba);

        promo3x2 = new DescuentoXporY(401L, new Date(), new Date(), "Lleva 3 y paga 2", productos, 3, 2);
        
        promo2x1 = new DescuentoXporY(402L, new Date(), new Date(), "Segunda unidad gratis", productos, 2, 1);
    }

    @Test
    void testCalcularRebaja3x2() {
        double rebaja = promo3x2.calcularRebaja(30.0, 3);
        assertEquals(30.0, rebaja, 0.001); 

        assertEquals(30.0, promo3x2.calcularRebaja(30.0, 5), 0.001);

        assertEquals(60.0, promo3x2.calcularRebaja(30.0, 6), 0.001);
    }

    @Test
    void testCalcularRebaja2x1() {
        assertEquals(30.0, promo2x1.calcularRebaja(30.0, 2), 0.001);

        assertEquals(0.0, promo2x1.calcularRebaja(30.0, 1), 0.001);
    }

    @Test
    void testGetters() {
        assertEquals(3, promo3x2.getX());
        assertEquals(2, promo3x2.getY());
        
        assertEquals(2, promo2x1.getX());
        assertEquals(1, promo2x1.getY());
    }

    @Test
    void testAtributosHeredados() {
        assertEquals(401L, promo3x2.getID());
        assertEquals("Lleva 3 y paga 2", promo3x2.getDescripcion());
        assertNotNull(promo3x2.getProductos()); 
    }
}
