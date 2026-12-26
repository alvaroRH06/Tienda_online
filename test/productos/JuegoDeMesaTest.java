package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.TipoJuego;

class JuegoDeMesaTest {

    private JuegoDeMesa juego;

    @BeforeEach
    void setUp() {
        juego = new JuegoDeMesa(UUID.randomUUID(), "Catan", "Juego de estrategia",
                "catan.jpg", 79.90f, 3, 4, "10+", TipoJuego.tablero);
    }

    @Test
    void testConstructor() {
        assertEquals("Catan", juego.getNombre());
        assertEquals(79.90f, juego.getPrecio(), 0.01);
        assertEquals(3, juego.getStock());
        assertEquals(4, juego.getNumeroJugadores());
        assertEquals("10+", juego.getRangoEdad());
        assertEquals(TipoJuego.tablero, juego.getTipo());
    }

    @Test
    void testSetNumeroJugadores() {
        juego.setNumeroJugadores(6);
        assertEquals(6, juego.getNumeroJugadores());
    }

    @Test
    void testSetRangoEdad() {
        juego.setRangoEdad("14+");
        assertEquals("14+", juego.getRangoEdad());
    }

    @Test
    void testSetTipo() {
        juego.setTipo(TipoJuego.cartas);
        assertEquals(TipoJuego.cartas, juego.getTipo());
    }
}
