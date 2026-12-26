package productos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoObjeto;
import enums.EstadoObjetoMiCartera;
import sistema.Sistema;
import usuarios.Cliente;

class ObjetoIntercambioTest {

    private ObjetoIntercambio obj;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("mario", Sistema.cifrarContraseña("pass"), "12345678A", 1, new Date());
        obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Comic de segunda mano", "comic.jpg", cliente);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals("Comic viejo", obj.getNombre());
        assertEquals(0, obj.getPrecio(), 0.01);
        assertEquals(-1, obj.getCuantiaTasacionPagada(), 0.01);
        assertFalse(obj.getEnOferta());
        assertNull(obj.getFechaTasacion());
        assertEquals(EstadoObjeto.NoValorado, obj.getEstadoObjeto());
        assertEquals(EstadoObjetoMiCartera.SinPedirValoracion, obj.getEstadoEnCartera());
        assertEquals(cliente, obj.getUsuario());
    }
    
    // ===================== solicitarTasacion =====================

    @Test
    void testSolicitarTasacion() {
        cliente.setNumeroTarjeta("1234567890123456");
        obj.solicitarTasacion();
        assertEquals(7, obj.getCuantiaTasacionPagada(), 0.01);
        assertEquals(EstadoObjetoMiCartera.PendienteValorar, obj.getEstadoEnCartera());
    }

    @Test
    void testSolicitarTasacionSinTarjeta() {
        // sin asignar tarjeta, deberia fallar
        obj.solicitarTasacion();
        assertEquals(-1, obj.getCuantiaTasacionPagada(), 0.01);
        assertEquals(EstadoObjetoMiCartera.SinPedirValoracion, obj.getEstadoEnCartera());
    }

    @Test
    void testSolicitarTasacionTarjetaInvalida() {
        cliente.setNumeroTarjeta("0000");
        obj.solicitarTasacion();
        assertEquals(-1, obj.getCuantiaTasacionPagada(), 0.01);
        assertEquals(EstadoObjetoMiCartera.SinPedirValoracion, obj.getEstadoEnCartera());
    }

    // ===================== realizarTasacion =====================

    @Test
    void testRealizarTasacion() {
        obj.realizarTasacion(30, EstadoObjeto.MuyBueno);
        assertEquals(30, obj.getPrecio(), 0.01);
        assertEquals(EstadoObjeto.MuyBueno, obj.getEstadoObjeto());
        assertNotNull(obj.getFechaTasacion());
        assertEquals(EstadoObjetoMiCartera.ValoradoSinIntercambio, obj.getEstadoEnCartera());
    }

    @Test
    void testRealizarTasacionPerfecto() {
        obj.realizarTasacion(50, EstadoObjeto.Perfecto);
        assertEquals(EstadoObjeto.Perfecto, obj.getEstadoObjeto());
        assertEquals(50, obj.getPrecio(), 0.01);
    }

    @Test
    void testRealizarTasacionDañado() {
        obj.realizarTasacion(5, EstadoObjeto.Dañado);
        assertEquals(EstadoObjeto.Dañado, obj.getEstadoObjeto());
        assertEquals(5, obj.getPrecio(), 0.01);
    }

    // ===================== marcarEnIntercambio =====================

    @Test
    void testMarcarEnIntercambio() {
        obj.realizarTasacion(30, EstadoObjeto.MuyBueno);
        obj.marcarEnIntercambio();
        assertTrue(obj.getEnOferta());
        assertEquals(EstadoObjetoMiCartera.Intercambiandose, obj.getEstadoEnCartera());
    }

    // ===================== retirarDeIntercambio =====================

    @Test
    void testRetirarDeIntercambio() {
        obj.realizarTasacion(30, EstadoObjeto.MuyBueno);
        obj.marcarEnIntercambio();
        obj.retirarDeIntercambio();
        assertFalse(obj.getEnOferta());
        assertEquals(EstadoObjetoMiCartera.ValoradoSinIntercambio, obj.getEstadoEnCartera());
    }

    // ===================== Comision =====================

    @Test
    void testComisionActualPorDefecto() {
        assertEquals(7, obj.getComisionActual(), 0.01);
    }

    @Test
    void testCambiarComision() {
        obj.setComisionActual(10);
        assertEquals(10, obj.getComisionActual(), 0.01);
        obj.setComisionActual(7);
    }

    // ===================== Setters =====================

    @Test
    void testSetEstadoObjeto() {
        obj.setEstadoObjeto(EstadoObjeto.UsoLigero);
        assertEquals(EstadoObjeto.UsoLigero, obj.getEstadoObjeto());
    }

    @Test
    void testSetUsuario() {
        Cliente otro = new Cliente("otro", Sistema.cifrarContraseña("pass"), "99999999Z", 2, new Date());
        obj.setUsuario(otro);
        assertEquals(otro, obj.getUsuario());
    }

    // ===================== Flujo completo =====================

    @Test
    void testFlujoCompleto() {
        assertEquals(EstadoObjetoMiCartera.SinPedirValoracion, obj.getEstadoEnCartera());
        assertEquals(EstadoObjeto.NoValorado, obj.getEstadoObjeto());

        obj.realizarTasacion(25, EstadoObjeto.UsoLigero);
        assertEquals(EstadoObjetoMiCartera.ValoradoSinIntercambio, obj.getEstadoEnCartera());
        assertEquals(25, obj.getPrecio(), 0.01);

        obj.marcarEnIntercambio();
        assertEquals(EstadoObjetoMiCartera.Intercambiandose, obj.getEstadoEnCartera());
        assertTrue(obj.getEnOferta());

        obj.retirarDeIntercambio();
        assertEquals(EstadoObjetoMiCartera.ValoradoSinIntercambio, obj.getEstadoEnCartera());
        assertFalse(obj.getEnOferta());
    }
}