package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.TipoJuego;

class PackTest {

    private Pack pack;
    private Comic comic;
    private Figura figura;
    private JuegoDeMesa juego;

    @BeforeEach
    void setUp() {
        // Inicializamos el pack con un precio base de 50.0f
        pack = new Pack(UUID.randomUUID(), "Pack Iniciacion", "Pack para nuevos coleccionistas",
                "pack.jpg", 50.00f, 5);
        
        comic = new Comic(UUID.randomUUID(), "Batman", "Comic de Batman",
                "batman.jpg", 24.90f, 10, 48, "Frank Miller", "DC", 1987);
        
        figura = new Figura(UUID.randomUUID(), "Ironman", "Figura de Ironman",
                "ironman.jpg", 12.00f, 8, "Marvel", "PVC", "30x15x10");
        
        juego = new JuegoDeMesa(UUID.randomUUID(), "Catan", "Juego de estrategia",
                "catan.jpg", 79.90f, 3, 4, "10+", TipoJuego.tablero);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals("Pack Iniciacion", pack.getNombre());
        // Ahora usamos getPrecio() heredado de Producto
        assertEquals(50.00f, pack.getPrecio(), 0.01);
        assertEquals(0, pack.getProductos().size());
    }

    // ===================== Gestión de Productos =====================

    @Test
    void testAñadeProducto() {
        pack.añadeProducto(comic);
        assertEquals(1, pack.getProductos().size());
        assertTrue(pack.getProductos().contains(comic));
    }

    @Test
    void testEliminaProducto() {
        pack.añadeProducto(comic);
        pack.eliminaProducto(comic);
        assertEquals(0, pack.getProductos().size());
        assertFalse(pack.getProductos().contains(comic));
    }

    // ===================== Lógica de Precios y Validación =====================

    @Test
    void testCalcularSumaPreciosComponentes() {
        pack.añadeProducto(comic);  // 24.90
        pack.añadeProducto(figura); // 12.00
        // La suma debería ser 36.90
        assertEquals(36.90f, pack.calcularSumaPreciosComponentes(), 0.01);
    }

    @Test
    void testSetPrecioValido() {
        pack.añadeProducto(comic);  // 24.90
        pack.añadeProducto(figura); // 12.00
        // Suma = 36.90. Ponemos un precio de oferta válido (30.00)
        pack.setPrecio(30.00f);
        assertEquals(30.00f, pack.getPrecio(), 0.01);
    }

    @Test
    void testSetPrecioInvalido() {
        pack.añadeProducto(comic);  // 24.90
        pack.añadeProducto(figura); // 12.00
        // Suma = 36.90. Intentamos poner un precio mayor (40.00)
        float precioAnterior = pack.getPrecio();
        pack.setPrecio(40.00f);
        
        // El precio no debería haber cambiado porque la validación falla
        assertEquals(precioAnterior, pack.getPrecio(), 0.01);
    }

    // ===================== Pack anidado =====================

    @Test
    void testPackAnidado() {
        Pack subPack = new Pack(UUID.randomUUID(), "Sub pack", "Pack dentro de pack",
                "subpack.jpg", 15.00f, 2);
        subPack.añadeProducto(figura); // 12.00. El precio del subpack (15) es inválido según nuestra regla (15 > 12)
        // Pero si el pack está vacío al inicio permite setear precio. 
        // Vamos a forzar un precio válido para el subpack
        subPack.setPrecio(10.00f); 

        pack.añadeProducto(subPack);
        assertEquals(1, pack.getProductos().size());
        assertTrue(pack.getProductos().contains(subPack));
        assertEquals(10.00f, pack.calcularSumaPreciosComponentes(), 0.01);
    }
}