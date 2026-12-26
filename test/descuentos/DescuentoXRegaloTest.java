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

class DescuentoXRegaloTest {

    private DescuentoXRegalo descuentoConRegalo;
    private DescuentoXRegalo descuentoSinRegalo;
    private List<ProductoTienda> productos;
    private Figura figuraPrincipal;
    private Figura figuraRegalo;

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        figuraPrincipal = new Figura(UUID.randomUUID(), "Geralt de Rivia", "Estatua", "geralt.jpg", 120.0f, 5, "CD Projekt", "Resina", "30cm");
        figuraRegalo = new Figura(UUID.randomUUID(), "Llavero Witcher", "Merchandising", "llavero.jpg", 15.0f, 100, "Jinx", "Metal", "5cm");
        
        productos.add(figuraPrincipal);

        descuentoConRegalo = new DescuentoXRegalo(501L, new Date(), new Date(), "Compra a Geralt y llévate un llavero", productos, figuraRegalo);
        
        descuentoSinRegalo = new DescuentoXRegalo(502L, new Date(), new Date(), "Promoción vacía", productos, null);
    }

    @Test
    void testCalcularRebajaConRegalo() {
        double rebaja = descuentoConRegalo.calcularRebaja(120.0, 1);
        assertEquals(15.0, rebaja, 0.001); 
        
        assertEquals(15.0, descuentoConRegalo.calcularRebaja(120.0, 5), 0.001);
    }

    @Test
    void testCalcularRebajaSinRegalo() {
        double rebaja = descuentoSinRegalo.calcularRebaja(120.0, 1);
        assertEquals(0.0, rebaja, 0.001);
    }

    @Test
    void testGetProductoRegalado() {
        assertEquals(figuraRegalo, descuentoConRegalo.getProductoRegalado()); 
        assertNull(descuentoSinRegalo.getProductoRegalado()); 
    }

    @Test
    void testHerenciaGetters() {
        assertEquals(501L, descuentoConRegalo.getID());
        assertEquals("Compra a Geralt y llévate un llavero", descuentoConRegalo.getDescripcion());
        assertTrue(descuentoConRegalo.getProductos().contains(figuraPrincipal));
    }
}