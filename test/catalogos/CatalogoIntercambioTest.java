package catalogos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.EstadoObjeto;
import productos.ObjetoIntercambio;

class CatalogoIntercambioTest {

    private CatalogoIntercambio catalogo;
    private ObjetoIntercambio obj1;
    private ObjetoIntercambio obj2;
    private ObjetoIntercambio obj3;
    private ObjetoIntercambio obj4;

    @BeforeEach
    void setUp() {
        catalogo = CatalogoIntercambio.getInstancia();
        catalogo.vaciarCatalogo();

        obj1 = new ObjetoIntercambio(UUID.randomUUID(), "Comic viejo", "Comic usado", "foto1.jpg", null);
        obj2 = new ObjetoIntercambio(UUID.randomUUID(), "Figura rota", "Figura con daños", "foto2.jpg", null);
        obj3 = new ObjetoIntercambio(UUID.randomUUID(), "Juego completo", "Juego en buen estado", "foto3.jpg", null);
        obj4 = new ObjetoIntercambio(UUID.randomUUID(), "Figura nueva", "Figura sin abrir", "foto4.jpg", null);

        // simulamos que han sido tasados con distintos estados
        obj1.realizarTasacion(15, EstadoObjeto.UsoEvidente);
        obj2.realizarTasacion(5, EstadoObjeto.Dañado);
        obj3.realizarTasacion(40, EstadoObjeto.MuyBueno);
        obj4.realizarTasacion(60, EstadoObjeto.Perfecto);

        catalogo.altaProducto(obj1);
        catalogo.altaProducto(obj2);
        catalogo.altaProducto(obj3);
        catalogo.altaProducto(obj4);
    }

    // ===================== filtrarPorEstado =====================

    @Test
    void testFiltrarPorEstadoPerfecto() {
        List<ObjetoIntercambio> resultado = catalogo.filtrarPorEstado(EstadoObjeto.Perfecto);
        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(obj4));
    }

    @Test
    void testFiltrarPorEstadoDañado() {
        List<ObjetoIntercambio> resultado = catalogo.filtrarPorEstado(EstadoObjeto.Dañado);
        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(obj2));
    }

    @Test
    void testFiltrarPorEstadoSinResultados() {
        List<ObjetoIntercambio> resultado = catalogo.filtrarPorEstado(EstadoObjeto.UsoLigero);
        assertEquals(0, resultado.size());
    }

    @Test
    void testFiltrarPorEstadoNoValorado() {
        ObjetoIntercambio objNuevo = new ObjetoIntercambio(UUID.randomUUID(), "Objeto nuevo",
                "Sin valorar", "foto5.jpg", null);
        catalogo.altaProducto(objNuevo);

        List<ObjetoIntercambio> resultado = catalogo.filtrarPorEstado(EstadoObjeto.NoValorado);
        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(objNuevo));
    }

    // ===================== ordenarPorEstado =====================

    @Test
    void testOrdenarPorEstadoAscendente() {
        List<ObjetoIntercambio> resultado = catalogo.ordenarPorEstado(true);
        // de mejor a peor: Perfecto(obj4), MuyBueno(obj3), UsoEvidente(obj1), Dañado(obj2)
        assertEquals(obj4, resultado.get(0));
        assertEquals(obj3, resultado.get(1));
        assertEquals(obj1, resultado.get(2));
        assertEquals(obj2, resultado.get(3));
    }

    @Test
    void testOrdenarPorEstadoDescendente() {
        List<ObjetoIntercambio> resultado = catalogo.ordenarPorEstado(false);
        // de peor a mejor: Dañado(obj2), UsoEvidente(obj1), MuyBueno(obj3), Perfecto(obj4)
        assertEquals(obj2, resultado.get(0));
        assertEquals(obj1, resultado.get(1));
        assertEquals(obj3, resultado.get(2));
        assertEquals(obj4, resultado.get(3));
    }

    @Test
    void testOrdenarPorEstadoNoModificaOriginal() {
        ObjetoIntercambio primeroAntes = catalogo.getProductos().get(0);
        catalogo.ordenarPorEstado(true);
        ObjetoIntercambio primeroDespues = catalogo.getProductos().get(0);
        assertEquals(primeroAntes, primeroDespues);
    }

    // ===================== altaProducto (heredado) =====================

    @Test
    void testAltaProductoDuplicado() {
        int tamañoAntes = catalogo.getProductos().size();
        catalogo.altaProducto(obj1);
        assertEquals(tamañoAntes, catalogo.getProductos().size());
    }

    // ===================== bajaProducto (heredado) =====================

    @Test
    void testBajaProducto() {
        catalogo.bajaProducto(obj1);
        assertEquals(3, catalogo.getProductos().size());
        assertFalse(catalogo.getProductos().contains(obj1));
    }

    @Test
    void testBajaProductoNoExistente() {
        ObjetoIntercambio objFuera = new ObjetoIntercambio(UUID.randomUUID(), "No existe",
                "No esta en catalogo", "foto.jpg", null);
        int tamañoAntes = catalogo.getProductos().size();
        catalogo.bajaProducto(objFuera);
        assertEquals(tamañoAntes, catalogo.getProductos().size());
    }
}
