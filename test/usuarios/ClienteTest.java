package usuarios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.ENotificaciones;
import enums.EstadoObjeto;
import intercambios.Intercambio;
import intercambios.Oferta;
import pedidos.Pedido;
import productos.Categoria;
import productos.ObjetoIntercambio;
import sistema.Sistema;

class ClienteTest {

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        String contraseñaCifrada = Sistema.cifrarContraseña("password123");
        cliente = new Cliente("mario", contraseñaCifrada, "12345678A", 1, new Date());
    }

    // ===================== Constructor (hereda de Usuario) =====================

    @Test
    void testConstructor() {
        assertEquals("mario", cliente.getUsuario());
        assertEquals("12345678A", cliente.getDNI());
        assertEquals(1, cliente.getID());
        assertNotNull(cliente.getFechaCreacion());
        assertNotNull(cliente.getCartera());
        assertNotNull(cliente.getCarritoCliente());
        assertNotNull(cliente.getPedidosCliente());
        assertNotNull(cliente.getOfertasRealizadas());
        assertNotNull(cliente.getOfertasRecibidas());
        assertNotNull(cliente.getCategoriasDeInteres());
    }

    @Test
    void testConstructorListasVacias() {
        assertEquals(0, cliente.getCartera().size());
        assertEquals(0, cliente.getPedidosCliente().size());
        assertEquals(0, cliente.getOfertasRealizadas().size());
        assertEquals(0, cliente.getOfertasRecibidas().size());
        assertEquals(0, cliente.getCategoriasDeInteres().size());
    }

    // ===================== Contraseña con cifrado =====================

    @Test
    void testContraseñaCifrada() {
        String cifrada = Sistema.cifrarContraseña("password123");
        assertEquals(cifrada, cliente.getContraseña());
        assertNotEquals("password123", cliente.getContraseña());
    }

    @Test
    void testCambiarContraseñaCorrecta() {
        String antigua = "password123";
        String nueva = "nueva456";
        boolean resultado = cliente.cambiarContraseña(antigua, nueva);
        assertTrue(resultado);
        assertEquals(Sistema.cifrarContraseña(nueva), cliente.getContraseña());
    }

    @Test  
    void testCambiarContraseñaIncorrecta() {
    	String incorrecta = "otraContraseña"; 
        String nueva = "nueva456";
        boolean resultado = cliente.cambiarContraseña(incorrecta, nueva);
        assertFalse(resultado);
    }

    // ===================== Cartera =====================

    @Test
    void testAñadirProductoCartera() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        assertTrue(cliente.añadirProductoCartera(obj, false));
        assertEquals(1, cliente.getCartera().size());
    }

    @Test
    void testAñadirProductoCarteraNull() {
        assertFalse(cliente.añadirProductoCartera(null, false));
        assertEquals(0, cliente.getCartera().size());
    }

    @Test
    void testRetirarProductoCartera() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(obj, false);
        assertTrue(cliente.retirarProductoCartera(obj));
        assertEquals(0, cliente.getCartera().size());
    }

    @Test
    void testRetirarProductoCarteraNoExistente() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        assertFalse(cliente.retirarProductoCartera(obj));
    }

    @Test
    void testRetirarIntercambioDeCartera() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(obj, false);
        assertTrue(cliente.retirarIntercambioDeCartera(obj));
        assertEquals(0, cliente.getCartera().size());
    }

    @Test
    void testRetirarIntercambioDeCarteraNull() {
        assertFalse(cliente.retirarIntercambioDeCartera(null));
    }

 // ===================== Publicar intercambio =====================

    @Test
    void testPublicarIntercambio() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(obj, false);
        obj.realizarTasacion(30, EstadoObjeto.MuyBueno);

        Intercambio inter = cliente.publicarIntercambio(obj, "Busco figuras", LocalDate.now().plusDays(7));
        assertNotNull(inter);
        assertEquals(obj, inter.getObjetoPrincipal());
        assertEquals(cliente, inter.getDueño());
        assertTrue(obj.getEnOferta());
    }

    @Test
    void testPublicarIntercambioObjetoNoTasado() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(obj, false);

        Intercambio inter = cliente.publicarIntercambio(obj, "Busco figuras", LocalDate.now().plusDays(7));
        assertNull(inter);
    }

    @Test
    void testPublicarIntercambioObjetoNoEnCartera() {
        ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo",
                "Desc", "foto.jpg", cliente);
        obj.realizarTasacion(30, EstadoObjeto.MuyBueno);

        Intercambio inter = cliente.publicarIntercambio(obj, "Busco figuras", LocalDate.now().plusDays(7));
        assertNull(inter);
    }

    @Test
    void testPublicarIntercambioObjetoNull() {
        Intercambio inter = cliente.publicarIntercambio(null, "Busco figuras", LocalDate.now().plusDays(7));
        assertNull(inter);
    }

    // ===================== Hacer oferta =====================

    @Test
    void testHacerOferta() {
        // dueño publica intercambio
        Cliente dueño = new Cliente("dueño", Sistema.cifrarContraseña("pass"), "99999999Z", 2, new Date());
        ObjetoIntercambio objDueño = new ObjetoIntercambio(UUID.randomUUID(), "Figura Goku",
                "Desc", "foto.jpg", dueño);
        dueño.añadirProductoCartera(objDueño, false);
        objDueño.realizarTasacion(30, EstadoObjeto.MuyBueno);
        Intercambio inter = dueño.publicarIntercambio(objDueño, "Busco comics", LocalDate.now().plusDays(7));

        // cliente hace oferta
        ObjetoIntercambio objOferta = new ObjetoIntercambio(UUID.randomUUID(), "Comic Batman",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(objOferta, false);
        objOferta.realizarTasacion(28, EstadoObjeto.Perfecto);

        List<ObjetoIntercambio> objetos = new ArrayList<>();
        objetos.add(objOferta);

        Oferta oferta = cliente.hacerOferta(inter, objetos);
        assertNotNull(oferta);
        assertEquals(cliente, oferta.getOfertor());
        assertEquals(1, oferta.getObjetosOfertados().size());
        assertEquals(1, inter.getOfertas().size());
        assertTrue(cliente.getOfertasRealizadas().contains(oferta));
    }

    @Test
    void testHacerOfertaATiMismo() {
        ObjetoIntercambio obj1 = new ObjetoIntercambio(UUID.randomUUID(), "Comic",
                "Desc", "foto.jpg", cliente);
        ObjetoIntercambio obj2 = new ObjetoIntercambio(UUID.randomUUID(), "Figura",
                "Desc", "foto.jpg", cliente);
        cliente.añadirProductoCartera(obj1, false);
        cliente.añadirProductoCartera(obj2, false);
        obj1.realizarTasacion(30, EstadoObjeto.MuyBueno);
        obj2.realizarTasacion(25, EstadoObjeto.Perfecto);

        Intercambio inter = cliente.publicarIntercambio(obj1, "Busco cosas", LocalDate.now().plusDays(7));

        List<ObjetoIntercambio> objetos = new ArrayList<>();
        objetos.add(obj2);

        Oferta oferta = cliente.hacerOferta(inter, objetos);
        assertNull(oferta);
    }

    @Test
    void testHacerOfertaObjetosNoEnCartera() {
        Cliente dueño = new Cliente("dueño", Sistema.cifrarContraseña("pass"), "99999999Z", 2, new Date());
        ObjetoIntercambio objDueño = new ObjetoIntercambio(UUID.randomUUID(), "Figura",
                "Desc", "foto.jpg", dueño);
        dueño.añadirProductoCartera(objDueño, false);
        objDueño.realizarTasacion(30, EstadoObjeto.MuyBueno);
        Intercambio inter = dueño.publicarIntercambio(objDueño, "Busco comics", LocalDate.now().plusDays(7));

        // objeto que NO esta en la cartera del cliente
        ObjetoIntercambio objFuera = new ObjetoIntercambio(UUID.randomUUID(), "Comic suelto",
                "Desc", "foto.jpg", cliente);
        objFuera.realizarTasacion(20, EstadoObjeto.UsoLigero);

        List<ObjetoIntercambio> objetos = new ArrayList<>();
        objetos.add(objFuera);

        Oferta oferta = cliente.hacerOferta(inter, objetos);
        assertNull(oferta);
    }

    @Test
    void testHacerOfertaNull() {
        Oferta oferta = cliente.hacerOferta(null, new ArrayList<>());
        assertNull(oferta);
    }
    
    // ===================== Categorias de interes =====================

    @Test
    void testAñadirCategoriaInteres() {
        Categoria cat = new Categoria("Comics", "Desc");
        assertTrue(cliente.añadirCategoriaInteres(cat));
        assertEquals(1, cliente.getCategoriasDeInteres().size());
    }

    @Test
    void testAñadirCategoriaInteresDuplicada() {
        Categoria cat = new Categoria("Comics", "Desc");
        cliente.añadirCategoriaInteres(cat);
        assertFalse(cliente.añadirCategoriaInteres(cat));
        assertEquals(1, cliente.getCategoriasDeInteres().size());
    }

    @Test
    void testAñadirCategoriaInteresNull() {
        assertFalse(cliente.añadirCategoriaInteres(null));
    }

    @Test
    void testEliminarCategoriaInteres() {
        Categoria cat = new Categoria("Comics", "Desc");
        cliente.añadirCategoriaInteres(cat);
        assertTrue(cliente.eliminarCategoriaInteres(cat));
        assertEquals(0, cliente.getCategoriasDeInteres().size());
    }

    // ===================== Pedidos =====================

    @Test
    void testAñadirPedido() {
        Pedido pedido = new Pedido(50.0, new ArrayList<>(), cliente);
        assertTrue(cliente.añadirPedido(pedido));
        assertEquals(1, cliente.getPedidosCliente().size());
    }

    @Test
    void testAñadirPedidoDuplicado() {
        Pedido pedido = new Pedido(50.0, new ArrayList<>(), cliente);
        cliente.añadirPedido(pedido);
        assertFalse(cliente.añadirPedido(pedido));
        assertEquals(1, cliente.getPedidosCliente().size());
    }

    @Test
    void testAñadirPedidoNull() {
        assertFalse(cliente.añadirPedido(null));
    }

    // ===================== Notificaciones (hereda de Usuario) =====================

    @Test
    void testRecibirNotificacionesSinPreferencias() {
        assertFalse(cliente.recibirNotificaciones());
    }

    @Test
    void testRecibirNotificacionesConPreferencias() {
        // Usamos una preferencia válida de nuestro nuevo Enum
        cliente.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesDescuentos);
        
        // Comprobamos que el cliente tiene las notificaciones activadas
        assertTrue(cliente.recibirNotificaciones());
    }
}
