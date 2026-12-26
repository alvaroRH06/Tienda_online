package notificaciones;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoOferta;
import intercambios.Intercambio;
import intercambios.Oferta;
import productos.ObjetoIntercambio;
import usuarios.Cliente;

class NotificacionIntercambioTest {

    private Date fechaTest;
    private Cliente ofertor;
    private Cliente receptor;
    private ObjetoIntercambio objetoDeseado;
    private ObjetoIntercambio objetoOfrecido1;
    private ObjetoIntercambio objetoOfrecido2;
    private Intercambio intercambio;
    private Oferta oferta;

    @BeforeEach
    void setUp() {
        fechaTest = new Date();
        
        ofertor = new Cliente("mario", "pass123", "12345678A", 1, new Date());
        receptor = new Cliente("luigi", "pass456", "87654321B", 2, new Date());

        objetoDeseado = new ObjetoIntercambio(UUID.randomUUID(), "Cromo Charizard", "Primera edicion", "charizard.jpg", receptor);
        objetoOfrecido1 = new ObjetoIntercambio(UUID.randomUUID(), "Cromo Blastoise", "Usado", "blastoise.jpg", ofertor);
        objetoOfrecido2 = new ObjetoIntercambio(UUID.randomUUID(), "Cromo Venusaur", "Nuevo", "venusaur.jpg", ofertor);

        intercambio = new Intercambio(
        		objetoDeseado, 
        		"Busco cromos de tipo agua", 
        		LocalDate.now().plusDays(5), // Caduca en 5 días
        		receptor
        );

        oferta = new Oferta(ofertor, intercambio);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        NotificacionIntercambio noti = new NotificacionIntercambio(fechaTest, oferta);

        assertEquals("Actualización de Intercambio", noti.getTitulo());
        assertEquals("Hay novedades en tu oferta", noti.getMensaje());
        assertEquals(fechaTest, noti.getFecha());
        assertEquals(oferta, noti.getOferta());
    }

    // ===================== Tests del toString() =====================

    @Test
    void testToStringOfertaPendienteUnObjeto() {
        oferta.añadeObjeto(objetoOfrecido1);
        
        NotificacionIntercambio noti = new NotificacionIntercambio(fechaTest, oferta);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Oferta Pendiente por: " + objetoDeseado.toString()));
        assertTrue(resultado.contains("Has recibido una nueva oferta. Te ofrecen: " + objetoOfrecido1.toString() + "."));
    }

    @Test
    void testToStringOfertaPendienteVariosObjetos() {
        oferta.añadeObjeto(objetoOfrecido1);
        oferta.añadeObjeto(objetoOfrecido2);
        
        NotificacionIntercambio noti = new NotificacionIntercambio(fechaTest, oferta);
        String resultado = noti.toString();

        String nombresEsperados = objetoOfrecido1.toString() + ", " + objetoOfrecido2.toString();
        assertTrue(resultado.contains("Te ofrecen: " + nombresEsperados + "."));
    }

    @Test
    void testToStringOfertaAceptada() {
        oferta.añadeObjeto(objetoOfrecido1);
        oferta.setEstado(EstadoOferta.Aceptada); 
        
        NotificacionIntercambio noti = new NotificacionIntercambio(fechaTest, oferta);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Oferta Aceptada por: " + objetoDeseado.toString()));
        assertTrue(resultado.contains("Tu oferta ofreciendo (" + objetoOfrecido1.toString() + ") ha sido Aceptada."));
    }

    @Test
    void testToStringOfertaRechazada() {
        oferta.añadeObjeto(objetoOfrecido1);
        oferta.setEstado(EstadoOferta.Rechazada); 
        
        NotificacionIntercambio noti = new NotificacionIntercambio(fechaTest, oferta);
        String resultado = noti.toString();

        assertTrue(resultado.contains("Oferta Rechazada por: " + objetoDeseado.toString()));
        assertTrue(resultado.contains("Tu oferta ofreciendo (" + objetoOfrecido1.toString() + ") ha sido Rechazada."));
    }
}