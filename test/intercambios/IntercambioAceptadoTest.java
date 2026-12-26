package intercambios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoObjeto;
import productos.ObjetoIntercambio;
import usuarios.Cliente;

class IntercambioAceptadoTest {

    private Cliente dueño;
    private Cliente ofertor;
    private ObjetoIntercambio objPrincipal;
    private ObjetoIntercambio objOferta;
    private Intercambio intercambio;
    private Oferta oferta;
    private IntercambioAceptado ia;

    @BeforeEach
    void setUp() {
        dueño = new Cliente("dueño", "pass123", "12345678A", 1, new Date());
        ofertor = new Cliente("ofertor", "pass123", "87654321B", 2, new Date());

        objPrincipal = new ObjetoIntercambio(UUID.randomUUID(), "Comic Batman",
                "Comic en buen estado", "batman.jpg", dueño);
        objPrincipal.realizarTasacion(30, EstadoObjeto.MuyBueno);

        objOferta = new ObjetoIntercambio(UUID.randomUUID(), "Figura Goku",
                "Figura de Dragon Ball", "goku.jpg", ofertor);
        objOferta.realizarTasacion(28, EstadoObjeto.Perfecto);

        intercambio = new Intercambio(objPrincipal, "Busco figuras",
                LocalDate.now().plusDays(7), dueño);

        oferta = new Oferta(ofertor, intercambio);
        oferta.añadeObjeto(objOferta);
        intercambio.añadeOferta(oferta);

        // aceptamos la oferta para crear el IntercambioAceptado
        intercambio.aceptarOferta(oferta);
        ia = intercambio.getIntercambioAceptado();
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertNotNull(ia);
        assertFalse(ia.getCompletado());
        assertEquals("", ia.getObservaciones());
        assertEquals(oferta, ia.getOfertaAceptada());
        assertEquals(intercambio, ia.getIntercambio());
    }

    @Test
    void testFechaInicialmenteNull() {
        assertNull(ia.getFechaHoraCitacion());
    }

    // ===================== concretarFechaIntercambio =====================

    @Test
    void testConcretarFechaFutura() {
        LocalDateTime fechaFutura = LocalDateTime.now().plusDays(3);
        ia.concretarFechaIntercambio(fechaFutura);
        assertEquals(fechaFutura, ia.getFechaHoraCitacion());
    }

    @Test
    void testConcretarFechaPasada() {
        LocalDateTime fechaPasada = LocalDateTime.now().minusDays(1);
        ia.concretarFechaIntercambio(fechaPasada);
        // no deberia asignar la fecha
        assertNull(ia.getFechaHoraCitacion());
    }

    @Test
    void testCambiarFecha() {
        LocalDateTime fecha1 = LocalDateTime.now().plusDays(3);
        LocalDateTime fecha2 = LocalDateTime.now().plusDays(5);

        ia.concretarFechaIntercambio(fecha1);
        assertEquals(fecha1, ia.getFechaHoraCitacion());

        ia.concretarFechaIntercambio(fecha2);
        assertEquals(fecha2, ia.getFechaHoraCitacion());
    }

    // ===================== intercambioCompletado =====================

    @Test
    void testIntercambioCompletado() {
        assertFalse(ia.getCompletado());
        ia.intercambioCompletado();
        assertTrue(ia.getCompletado());
    }

    // ===================== observaciones =====================

    @Test
    void testAñadirObservaciones() {
        ia.añadirObservaciones("Intercambio realizado sin problemas");
        assertEquals("Intercambio realizado sin problemas", ia.getObservaciones());
    }

    @Test
    void testObservacionesVaciasAlInicio() {
        assertEquals("", ia.getObservaciones());
    }

    @Test
    void testSobreescribirObservaciones() {
        ia.añadirObservaciones("Primera observacion");
        ia.añadirObservaciones("Segunda observacion");
        assertEquals("Segunda observacion", ia.getObservaciones());
    }

    // ===================== getters de referencias =====================

    @Test
    void testGetOfertaAceptada() {
        assertEquals(oferta, ia.getOfertaAceptada());
        assertEquals(ofertor, ia.getOfertaAceptada().getOfertor());
    }

    @Test
    void testGetIntercambio() {
        assertEquals(intercambio, ia.getIntercambio());
        assertEquals(objPrincipal, ia.getIntercambio().getObjetoPrincipal());
    }
}
