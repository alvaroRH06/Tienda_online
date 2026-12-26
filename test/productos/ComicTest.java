package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class ComicTest {

    private Comic comic;

    @BeforeEach
    void setUp() {
        comic = new Comic(UUID.randomUUID(), "Batman Año Uno", "Comic de Batman",
                "batman.jpg", 24.90f, 10, 48, "Frank Miller", "DC", 1987);
    }

    // ===================== Constructor y getters =====================

    @Test
    void testConstructor() {
        assertEquals("Batman Año Uno", comic.getNombre());
        assertEquals("Comic de Batman", comic.getDescripcion());
        assertEquals("batman.jpg", comic.getFoto());
        assertEquals(24.90f, comic.getPrecio(), 0.01);
        assertEquals(10, comic.getStock());
        assertEquals(48, comic.getNumeroPaginas());
        assertEquals("Frank Miller", comic.getAutor());
        assertEquals("DC", comic.getEditorial());
        assertEquals(1987, comic.getAño());
    }

    // ===================== Setters propios de Comic =====================

    @Test
    void testSetNumeroPaginas() {
        comic.setNumeroPaginas(100);
        assertEquals(100, comic.getNumeroPaginas());
    }

    @Test
    void testSetAutor() {
        comic.setAutor("Alan Moore");
        assertEquals("Alan Moore", comic.getAutor());
    }

    @Test
    void testSetEditorial() {
        comic.setEditorial("Marvel");
        assertEquals("Marvel", comic.getEditorial());
    }

    @Test
    void testSetAño() {
        comic.setAño(2020);
        assertEquals(2020, comic.getAño());
    }

    // ===================== Metodos heredados de Producto =====================

    @Test
    void testSetNombre() {
        comic.setNombre("Watchmen");
        assertEquals("Watchmen", comic.getNombre());
    }

    @Test
    void testAñadeCategoria() {
        Categoria cat = new Categoria("Comics", "Categoria de comics");
        comic.añadeCategoria(cat);
        assertEquals(1, comic.getCategorias().size());
        assertTrue(cat.getProductos().contains(comic));
    }

    @Test
    void testAñadeCategoriaDuplicada() {
        Categoria cat = new Categoria("Comics", "Categoria de comics");
        comic.añadeCategoria(cat);
        comic.añadeCategoria(cat);
        assertEquals(1, comic.getCategorias().size());
    }

    @Test
    void testEliminaCategoria() {
        Categoria cat = new Categoria("Comics", "Categoria de comics");
        comic.añadeCategoria(cat);
        comic.eliminaCategoria(cat);
        assertEquals(0, comic.getCategorias().size());
        assertFalse(cat.getProductos().contains(comic));
    }

    // ===================== Metodos heredados de ProductoTienda =====================

    @Test
    void testAñadirStock() {
        comic.añadirStock(5);
        assertEquals(15, comic.getStock());
    }

    @Test
    void testAñadirStockNegativo() {
        comic.añadirStock(-3);
        assertEquals(10, comic.getStock());
    }

    @Test
    void testRetirarStock() {
        comic.retirarStock(3);
        assertEquals(7, comic.getStock());
    }

    @Test
    void testRetirarStockNegativo() {
        comic.retirarStock(-5);
        assertEquals(10, comic.getStock());
    }

    @Test
    void testAñadirVentas() {
        comic.añadirVentas(20);
        assertEquals(20, comic.getVentas());
    }

    @Test
    void testAñadirVentasNegativo() {
        comic.añadirVentas(-5);
        assertEquals(0, comic.getVentas());
    }

    @Test
    void testAñadirReseña() {
        comic.añadirReseña(new Reseña(5, "Muy bueno"));
        assertEquals(1, comic.getReseñas().size());
        assertEquals(5.0f, comic.getValoracionMedia(), 0.01);
    }

    @Test
    void testValoracionMediaVariasReseñas() {
        comic.añadirReseña(new Reseña(5, "Genial"));
        comic.añadirReseña(new Reseña(3, "Normal"));
        assertEquals(4.0f, comic.getValoracionMedia(), 0.01);
    }

    @Test
    void testEliminarReseña() {
        Reseña r1 = new Reseña(5, "Genial");
        Reseña r2 = new Reseña(3, "Normal");
        comic.añadirReseña(r1);
        comic.añadirReseña(r2);
        comic.eliminarReseña(r1);
        assertEquals(1, comic.getReseñas().size());
        assertEquals(3.0f, comic.getValoracionMedia(), 0.01);
    }

    @Test
    void testStockReservado() {
        comic.añadirStockReservado(3);
        assertEquals(3, comic.getStockReservado());
        comic.retirarStockReservado(2);
        assertEquals(1, comic.getStockReservado());
    }
}
