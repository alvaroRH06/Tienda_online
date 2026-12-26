package pedidos;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import productos.Figura;


class ProductoCarritoTest {
    private ProductoCarrito item;
    private Figura figura;
    private int stockInicial = 10;
    private int cantidadPedida = 3;

    @BeforeEach
    void setUp() throws Exception {
        figura = new Figura(UUID.randomUUID(), "Legolas", "Arquero", "lego.jpg", 45.0f, stockInicial, "Weta", "PVC", "18cm");
        item = new ProductoCarrito(figura, cantidadPedida);
    }

    @Test
    void testConstructorYGetters() {
        assertEquals(cantidadPedida, item.getCantidad()); 
        assertEquals(figura, item.getProducto());
        assertNotNull(item.getFechaProductoAñadido()); 
    }

    @Test
    void testReservarStockExito() {
        boolean resultado = item.reservarStock();
        
        assertTrue(resultado); 
        assertEquals(7, figura.getStock());
        assertEquals(3, figura.getStockReservado());
    }

    @Test
    void testReservarStockFallido() {
        ProductoCarrito itemExcesivo = new ProductoCarrito(figura, 100);
        
        assertFalse(itemExcesivo.reservarStock());
        assertEquals(stockInicial, figura.getStock());
    }

    @Test
    void testCalcularTiempoRestante() {
        int tiempoLimite = 48;

        int restante = item.calcularTiempoRestante(tiempoLimite);
        
        assertTrue(restante <= 48 && restante >= 0);
    }
}
