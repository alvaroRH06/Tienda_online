package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class FiguraTest {

    private Figura figura;

    @BeforeEach
    void setUp() {
        figura = new Figura(UUID.randomUUID(), "Figura Ironman", "Figura de Ironman",
                "ironman.jpg", 12.00f, 8, "Marvel", "PVC", "30x15x10");
    }

    @Test
    void testConstructor() {
        assertEquals("Figura Ironman", figura.getNombre());
        assertEquals(12.00f, figura.getPrecio(), 0.01);
        assertEquals(8, figura.getStock());
        assertEquals("Marvel", figura.getMarca());
        assertEquals("PVC", figura.getMaterial());
        assertEquals("30x15x10", figura.getDimensiones());
    }

    @Test
    void testSetMarca() {
        figura.setMarca("DC");
        assertEquals("DC", figura.getMarca());
    }

    @Test
    void testSetMaterial() {
        figura.setMaterial("Resina");
        assertEquals("Resina", figura.getMaterial());
    }

    @Test
    void testSetDimensiones() {
        figura.setDimensiones("20x10x10");
        assertEquals("20x10x10", figura.getDimensiones());
    }
}
