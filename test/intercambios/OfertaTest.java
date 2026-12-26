package intercambios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoObjeto;
import enums.EstadoOferta;
import productos.ObjetoIntercambio;
import usuarios.Cliente;

class OfertaTest {

    private Cliente dueño;
    private Cliente ofertor;
    private ObjetoIntercambio objPrincipal;
    private ObjetoIntercambio obj1;
    private ObjetoIntercambio obj2;
    private ObjetoIntercambio obj3;
    private Intercambio intercambio;
    private Oferta oferta;

    @BeforeEach
    void setUp() {
        dueño = new Cliente("dueño", "pass123", "12345678A", 1, new Date());
        ofertor = new Cliente("ofertor", "pass123", "87654321B", 2, new Date());

        objPrincipal = new ObjetoIntercambio(UUID.randomUUID(), "Comic Batman",
                "Comic en buen estado", "batman.jpg", dueño);
        objPrincipal.realizarTasacion(30, EstadoObjeto.MuyBueno);

        obj1 = new ObjetoIntercambio(UUID.randomUUID(), "Figura Goku",
                "Figura de Dragon Ball", "goku.jpg", ofertor);
        obj1.realizarTasacion(15, EstadoObjeto.Perfecto);

        obj2 = new ObjetoIntercambio(UUID.randomUUID(), "Juego Risk",
                "Juego de mesa", "risk.jpg", ofertor);
        obj2.realizarTasacion(10, EstadoObjeto.UsoLigero);

        obj3 = new ObjetoIntercambio(UUID.randomUUID(), "Comic Watchmen",
                "Comic clasico", "watchmen.jpg", ofertor);
        obj3.realizarTasacion(20, EstadoObjeto.MuyBueno);

        intercambio = new Intercambio(objPrincipal, "Busco figuras",
                LocalDate.now().plusDays(7), dueño);

        oferta = new Oferta(ofertor, intercambio);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals(EstadoOferta.Pendiente, oferta.getEstado());
        assertEquals(ofertor, oferta.getOfertor());
        assertEquals(intercambio, oferta.getIntercambio());
        assertEquals(0, oferta.getObjetosOfertados().size());
    }

    // ===================== añadeObjeto =====================

    @Test
    void testAñadeObjeto() {
        oferta.añadeObjeto(obj1);
        assertEquals(1, oferta.getObjetosOfertados().size());
        assertTrue(oferta.getObjetosOfertados().contains(obj1));
        assertTrue(obj1.getEnOferta());
    }

    @Test
    void testAñadeVariosObjetos() {
        oferta.añadeObjeto(obj1);
        oferta.añadeObjeto(obj2);
        assertEquals(2, oferta.getObjetosOfertados().size());
    }

    @Test
    void testAñadeObjetoDuplicado() {
        oferta.añadeObjeto(obj1);
        oferta.añadeObjeto(obj1);
        assertEquals(1, oferta.getObjetosOfertados().size());
    }

    @Test
    void testAñadeObjetoYaEnOtraOferta() {
        // obj1 ya esta en oferta (marcado por otra oferta)
        oferta.añadeObjeto(obj1);

        Oferta otraOferta = new Oferta(ofertor, intercambio);
        otraOferta.añadeObjeto(obj1);

        // no deberia añadirse porque ya esta en oferta
        assertEquals(0, otraOferta.getObjetosOfertados().size());
    }

    @Test
    void testAñadeObjetoLoMarcaEnIntercambio() {
        assertFalse(obj1.getEnOferta());
        oferta.añadeObjeto(obj1);
        assertTrue(obj1.getEnOferta());
    }

    // ===================== eliminaObjeto =====================

    @Test
    void testEliminaObjeto() {
        oferta.añadeObjeto(obj1);
        oferta.eliminaObjeto(obj1);
        assertEquals(0, oferta.getObjetosOfertados().size());
        assertFalse(obj1.getEnOferta());
    }

    @Test
    void testEliminaObjetoNoExistente() {
        oferta.añadeObjeto(obj1);
        oferta.eliminaObjeto(obj2);
        // no deberia cambiar nada
        assertEquals(1, oferta.getObjetosOfertados().size());
    }

    @Test
    void testEliminaObjetoLoLibera() {
        oferta.añadeObjeto(obj1);
        assertTrue(obj1.getEnOferta());
        oferta.eliminaObjeto(obj1);
        assertFalse(obj1.getEnOferta());
    }

    // ===================== calcularPrecioOferta =====================

    @Test
    void testCalcularPrecioOfertaVacia() {
        assertEquals(0, oferta.calcularPrecioOferta(), 0.01);
    }

    @Test
    void testCalcularPrecioOfertaUnObjeto() {
        oferta.añadeObjeto(obj1); // tasado a 15
        assertEquals(15, oferta.calcularPrecioOferta(), 0.01);
    }

    @Test
    void testCalcularPrecioOfertaVariosObjetos() {
        oferta.añadeObjeto(obj1); // 15
        oferta.añadeObjeto(obj2); // 10
        assertEquals(25, oferta.calcularPrecioOferta(), 0.01);
    }

    // ===================== estado =====================

    @Test
    void testEstadoInicialPendiente() {
        assertEquals(EstadoOferta.Pendiente, oferta.getEstado());
    }

    @Test
    void testCambiarEstado() {
        oferta.setEstado(EstadoOferta.Aceptada);
        assertEquals(EstadoOferta.Aceptada, oferta.getEstado());
    }
}
