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


class DescuentoTest {

    private Descuento descuentoPrueba;
    private List<ProductoTienda> productos;
    private Date inicio;
    private Date fin;
    private Figura figura1;

    private class DescuentoPrueba extends Descuento {
    	private static final long serialVersionUID = 1L; 
        public DescuentoPrueba(long id, Date inicio, Date fin, String desc, List<ProductoTienda> prods) {
            super(id, inicio, fin, desc, prods);
        }
        @Override
        public double calcularRebaja(double precio, int cant) {
            return 0; 
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        productos = new ArrayList<>();
        figura1 = new Figura(UUID.randomUUID(), "Iron Man", "Figura articulada", "foto.jpg", 25.0f, 10, "Hasbro", "Plástico", "15cm");
        
        long diaEnMillis = 24 * 60 * 60 * 1000;
        inicio = new Date(System.currentTimeMillis() - diaEnMillis);
        fin = new Date(System.currentTimeMillis() + diaEnMillis);
        
        descuentoPrueba = new DescuentoPrueba(101L, inicio, fin, "Descuento General", productos);
    }

    @Test
    void testEstaActivo() {
        assertTrue(descuentoPrueba.estaActivo(new Date())); 
        
        Date futuro = new Date(System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000));
        assertFalse(descuentoPrueba.estaActivo(futuro));
    }

    @Test
    void testAgregarProducto() {
        assertEquals(0, descuentoPrueba.getProductos().size()); 
        
        
        descuentoPrueba.agregarProducto(figura1);
        
        
        assertEquals(1, descuentoPrueba.getProductos().size());
        assertTrue(descuentoPrueba.getProductos().contains(figura1));
        
       
        descuentoPrueba.agregarProducto(figura1);
        assertEquals(1, descuentoPrueba.getProductos().size());
        
        
        descuentoPrueba.agregarProducto(null);
        assertEquals(1, descuentoPrueba.getProductos().size());
    }

    @Test
    void testGetters() {
        assertEquals(101L, descuentoPrueba.getID());
        assertEquals(inicio, descuentoPrueba.getFechaInicio());
        assertEquals(fin, descuentoPrueba.getFechaFin());
        assertEquals("Descuento General", descuentoPrueba.getDescripcion());
        assertEquals(productos, descuentoPrueba.getProductos());
        
        assertNotNull(descuentoPrueba.getFechaInicio());
        assertNotNull(descuentoPrueba.getFechaFin());
        assertNotNull(descuentoPrueba.getDescripcion());
    }
}