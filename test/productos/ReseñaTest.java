package productos;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReseñaTest {

    private Reseña reseña;

    @BeforeEach
    void setUp() {
        reseña = new Reseña(4, "Buen producto");
    }

    @Test
    void testConstructor() {
        assertEquals(4, reseña.getPuntuacion());
        assertEquals("Buen producto", reseña.getComentario());
        assertNotNull(reseña.getFechaComentario());
    }

    @Test
    void testSetPuntuacion() {
        reseña.setPuntuacion(5);
        assertEquals(5, reseña.getPuntuacion());
    }

    @Test
    void testFechaSeAsignaAutomaticamente() {
        Reseña nueva = new Reseña(3, "Normal");
        assertNotNull(nueva.getFechaComentario());
    }
}
