package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class CategoriaTest {

    private Categoria categoria;
    @SuppressWarnings("unused")
	private Categoria subcat1;
    @SuppressWarnings("unused")
	private Categoria subcat2;

    @BeforeEach
    void setUp() {
        categoria = new Categoria("Comics", "Categoria de comics");
        subcat1 = new Categoria("DC", "Comics de DC");
        subcat2 = new Categoria("Marvel", "Comics de Marvel");
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals("Comics", categoria.getNombre());
        assertEquals("Categoria de comics", categoria.getDescripcion());
        assertNotNull(categoria.getProductos());
        assertEquals(0, categoria.getProductos().size());
    }

    // ===================== Setters =====================

    @Test
    void testSetNombre() {
        categoria.setNombre("Juegos");
        assertEquals("Juegos", categoria.getNombre());
    }

    @Test
    void testSetDescripcion() {
        categoria.setDescripcion("Nueva descripcion");
        assertEquals("Nueva descripcion", categoria.getDescripcion());
    }

    // ===================== Productos en categoria =====================

    @Test
    void testProductoSeAñadeDesdeProducto() {
        Comic comic = new Comic(UUID.randomUUID(), "Batman", "Comic de Batman",
                "batman.jpg", 24.90f, 10, 48, "Frank Miller", "DC", 1987);
        comic.añadeCategoria(categoria);

        assertEquals(1, categoria.getProductos().size());
        assertTrue(categoria.getProductos().contains(comic));
    }

    @Test
    void testProductoSeEliminaDesdeProducto() {
        Comic comic = new Comic(UUID.randomUUID(), "Batman", "Comic de Batman",
                "batman.jpg", 24.90f, 10, 48, "Frank Miller", "DC", 1987);
        comic.añadeCategoria(categoria);
        comic.eliminaCategoria(categoria);

        assertEquals(0, categoria.getProductos().size());
    }
}
