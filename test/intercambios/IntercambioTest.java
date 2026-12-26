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

class IntercambioTest {

    private Cliente dueño;
    private Cliente ofertor1;
    private Cliente ofertor2;
    private ObjetoIntercambio objPrincipal;
    private ObjetoIntercambio objOferta1;
    private ObjetoIntercambio objOferta2;
    private ObjetoIntercambio objOferta3;
    private Intercambio intercambio;

    @BeforeEach
    void setUp() {
        dueño = new Cliente("dueño", "pass123", "12345678A", 1, new Date());
        ofertor1 = new Cliente("ofertor1", "pass123", "87654321B", 2, new Date());
        ofertor2 = new Cliente("ofertor2", "pass123", "11111111C", 3, new Date());

        objPrincipal = new ObjetoIntercambio(UUID.randomUUID(), "Comic Batman",
                "Comic en buen estado", "batman.jpg", dueño);
        objPrincipal.realizarTasacion(30, EstadoObjeto.MuyBueno);

        objOferta1 = new ObjetoIntercambio(UUID.randomUUID(), "Figura Goku",
                "Figura de Dragon Ball", "goku.jpg", ofertor1);
        objOferta1.realizarTasacion(28, EstadoObjeto.Perfecto);

        objOferta2 = new ObjetoIntercambio(UUID.randomUUID(), "Juego Risk",
                "Juego de mesa", "risk.jpg", ofertor2);
        objOferta2.realizarTasacion(25, EstadoObjeto.UsoLigero);

        objOferta3 = new ObjetoIntercambio(UUID.randomUUID(), "Comic Watchmen",
                "Comic clasico", "watchmen.jpg", ofertor2);
        objOferta3.realizarTasacion(32, EstadoObjeto.MuyBueno);

        // intercambio con fecha de fin en 7 dias
        intercambio = new Intercambio(objPrincipal, "Busco figuras o juegos",
                LocalDate.now().plusDays(7), dueño);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals(objPrincipal, intercambio.getObjetoPrincipal());
        assertEquals("Busco figuras o juegos", intercambio.getDescripcion());
        assertEquals(dueño, intercambio.getDueño());
        assertNull(intercambio.getIntercambioAceptado());
        assertEquals(0, intercambio.getOfertas().size());
    }

    // ===================== añadeOferta =====================

    @Test
    void testAñadeOferta() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        assertEquals(1, intercambio.getOfertas().size());
        assertTrue(intercambio.getOfertas().contains(oferta));
    }

    @Test
    void testAñadeVariasOfertas() {
        Oferta oferta1 = new Oferta(ofertor1, intercambio);
        oferta1.añadeObjeto(objOferta1);
        Oferta oferta2 = new Oferta(ofertor2, intercambio);
        oferta2.añadeObjeto(objOferta2);

        intercambio.añadeOferta(oferta1);
        intercambio.añadeOferta(oferta2);

        assertEquals(2, intercambio.getOfertas().size());
    }

    // ===================== eliminaOferta =====================

    @Test
    void testEliminaOferta() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        intercambio.eliminaOferta(oferta);
        assertEquals(0, intercambio.getOfertas().size());
        assertNull(oferta.getIntercambio());
    }

    @Test
    void testEliminaOfertaNoExistente() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        int tamañoAntes = intercambio.getOfertas().size();
        intercambio.eliminaOferta(oferta);
        assertEquals(tamañoAntes, intercambio.getOfertas().size());
    }

    // ===================== prorrogarIntercambio =====================

    @Test
    void testProrrogarIntercambioNoExpirado() {
        // la fecha de fin es dentro de 7 dias, no deberia prorrogarse
        boolean resultado = intercambio.prorrogarIntercambio();
        assertFalse(resultado);
    }

    @Test
    void testProrrogarIntercambioExpirado() {
        // ponemos la fecha de fin en el pasado
        intercambio.setFechafin(LocalDate.now().minusDays(1));
        boolean resultado = intercambio.prorrogarIntercambio();
        assertTrue(resultado);
        // la nueva fecha deberia ser hoy + dias de prorroga
        assertEquals(LocalDate.now().plusDays(Intercambio.getDiasProrroga()), intercambio.getFechafin());
    }

    @Test
    void testCambiarDiasProrroga() {
        Intercambio.cambiarDiasProrroga(14);
        assertEquals(14, Intercambio.getDiasProrroga());
        // restauramos para no afectar otros tests
        Intercambio.cambiarDiasProrroga(7);
    }

    // ===================== aceptarOferta =====================

    @Test
    void testAceptarOferta() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        intercambio.aceptarOferta(oferta);

        assertEquals(EstadoOferta.Aceptada, oferta.getEstado());
        assertNotNull(intercambio.getIntercambioAceptado());
        assertTrue(objPrincipal.getEnOferta());
    }

    @Test
    void testAceptarOfertaRechazaLasDemas() {
        Oferta oferta1 = new Oferta(ofertor1, intercambio);
        oferta1.añadeObjeto(objOferta1);
        Oferta oferta2 = new Oferta(ofertor2, intercambio);
        oferta2.añadeObjeto(objOferta2);

        intercambio.añadeOferta(oferta1);
        intercambio.añadeOferta(oferta2);

        intercambio.aceptarOferta(oferta1);

        assertEquals(EstadoOferta.Aceptada, oferta1.getEstado());
        assertEquals(EstadoOferta.Rechazada, oferta2.getEstado());
    }

    @Test
    void testAceptarOfertaNoExistente() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        intercambio.aceptarOferta(oferta);
        assertNull(intercambio.getIntercambioAceptado());
    }

    @Test
    void testAceptarOfertaYaHayUnaAceptada() {
        Oferta oferta1 = new Oferta(ofertor1, intercambio);
        oferta1.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta1);
        intercambio.aceptarOferta(oferta1);

        // intentamos aceptar otra
        Oferta oferta2 = new Oferta(ofertor2, intercambio);
        oferta2.añadeObjeto(objOferta2);
        intercambio.añadeOferta(oferta2);
        intercambio.aceptarOferta(oferta2);

        // la segunda no deberia aceptarse
        assertEquals(EstadoOferta.Aceptada, oferta1.getEstado());
        assertNotEquals(EstadoOferta.Aceptada, oferta2.getEstado());
    }

    @Test
    void testAceptarOfertaRechazada() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        intercambio.rechazarOferta(oferta);
        intercambio.aceptarOferta(oferta);

        // no deberia aceptarse una oferta ya rechazada
        assertNull(intercambio.getIntercambioAceptado());
        assertEquals(EstadoOferta.Rechazada, oferta.getEstado());
    }

    // ===================== rechazarOferta =====================

    @Test
    void testRechazarOferta() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        intercambio.rechazarOferta(oferta);

        assertEquals(EstadoOferta.Rechazada, oferta.getEstado());
        assertFalse(objOferta1.getEnOferta());
    }

    @Test
    void testRechazarOfertaNoExistente() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.setEstado(EstadoOferta.Pendiente);
        intercambio.rechazarOferta(oferta);
        // no deberia cambiar el estado porque no esta en la lista
        assertEquals(EstadoOferta.Pendiente, oferta.getEstado());
    }

    @Test
    void testRechazarOfertaLiberaObjetos() {
        Oferta oferta = new Oferta(ofertor1, intercambio);
        oferta.añadeObjeto(objOferta1);
        intercambio.añadeOferta(oferta);

        assertTrue(objOferta1.getEnOferta());
        intercambio.rechazarOferta(oferta);
        assertFalse(objOferta1.getEnOferta());
    }
}
