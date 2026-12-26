package catalogos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import productos.Categoria;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.ProductoTienda;
import enums.TipoJuego;

class CatalogoTest {

    private CatalogoTienda catalogo;
    private Comic comic1;
    private Comic comic2;
    private Figura figura1;
    private JuegoDeMesa juego1;
    private Categoria catComics;
    private Categoria catFiguras;

    @BeforeEach
    void setUp() {
        catalogo = CatalogoTienda.getInstancia();
        catalogo.vaciarCatalogo();

        comic1 = new Comic(UUID.randomUUID(), "Batman Año Uno", "Comic de Batman",
                "batman.jpg", 24.90f, 10, 48, "Frank Miller", "DC", 1987);
        comic2 = new Comic(UUID.randomUUID(), "Watchmen", "Comic de Alan Moore",
                "watchmen.jpg", 29.90f, 5, 416, "Alan Moore", "DC", 1986);
        figura1 = new Figura(UUID.randomUUID(), "Figura Ironman", "Figura de Ironman",
                "ironman.jpg", 12.00f, 8, "Marvel", "PVC", "30x15x10");
        juego1 = new JuegoDeMesa(UUID.randomUUID(), "Catan", "Juego de estrategia",
                "catan.jpg", 79.90f, 3, 4, "10+", TipoJuego.tablero);

        catComics = new Categoria("Comics", "Categoria de comics");
        catFiguras = new Categoria("Figuras", "Categoria de figuras");
    }

    // ===================== altaProducto =====================

    @Test
    void testAltaProducto() {
        catalogo.altaProducto(comic1);
        assertEquals(1, catalogo.getProductos().size());
        assertTrue(catalogo.getProductos().contains(comic1));
    }

    @Test
    void testAltaProductoDuplicado() {
        catalogo.altaProducto(comic1);
        catalogo.altaProducto(comic1);
        assertEquals(1, catalogo.getProductos().size());
    }

    @Test
    void testAltaVariosProductos() {
        catalogo.altaProducto(comic1);
        catalogo.altaProducto(figura1);
        catalogo.altaProducto(juego1);
        assertEquals(3, catalogo.getProductos().size());
    }

    // ===================== bajaProducto =====================

    @Test
    void testBajaProducto() {
        catalogo.altaProducto(comic1);
        catalogo.bajaProducto(comic1);
        assertEquals(0, catalogo.getProductos().size());
        assertFalse(catalogo.getProductos().contains(comic1));
    }

    @Test
    void testBajaProductoNoExistente() {
        catalogo.altaProducto(comic1);
        catalogo.bajaProducto(comic2);
        assertEquals(1, catalogo.getProductos().size());
    }

    // ===================== filtrarPorCategoria =====================

    @Test
    void testFiltrarPorCategoria() {
        comic1.añadeCategoria(catComics);
        comic2.añadeCategoria(catComics);
        figura1.añadeCategoria(catFiguras);

        catalogo.altaProducto(comic1);
        catalogo.altaProducto(comic2);
        catalogo.altaProducto(figura1);

        List<ProductoTienda> resultado = catalogo.filtrarPorCategoria(catComics);
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(comic1));
        assertTrue(resultado.contains(comic2));
        assertFalse(resultado.contains(figura1));
    }

    @Test
    void testFiltrarPorCategoriaSinResultados() {
        catalogo.altaProducto(comic1);
        List<ProductoTienda> resultado = catalogo.filtrarPorCategoria(catFiguras);
        assertEquals(0, resultado.size());
    }

    // ===================== filtrarPorTexto =====================

    @Test
    void testFiltrarPorTextoNombre() {
        catalogo.altaProducto(comic1);
        catalogo.altaProducto(comic2);
        catalogo.altaProducto(figura1);

        List<ProductoTienda> resultado = catalogo.filtrarPorTexto("Batman");
        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(comic1));
    }

    @Test
    void testFiltrarPorTextoDescripcion() {
        catalogo.altaProducto(comic1);
        catalogo.altaProducto(figura1);

        List<ProductoTienda> resultado = catalogo.filtrarPorTexto("Ironman");
        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(figura1));
    }

    @Test
    void testFiltrarPorTextoIgnoraMayusculas() {
        catalogo.altaProducto(comic1);
        List<ProductoTienda> resultado = catalogo.filtrarPorTexto("batman");
        assertEquals(1, resultado.size());
    }

    @Test
    void testFiltrarPorTextoSinResultados() {
        catalogo.altaProducto(comic1);
        List<ProductoTienda> resultado = catalogo.filtrarPorTexto("Pokemon");
        assertEquals(0, resultado.size());
    }

    // ===================== filtrarPorPrecio =====================

    @Test
    void testFiltrarPorPrecio() {
        catalogo.altaProducto(comic1);   // 24.90
        catalogo.altaProducto(comic2);   // 29.90
        catalogo.altaProducto(figura1);  // 12.00
        catalogo.altaProducto(juego1);   // 79.90

        List<ProductoTienda> resultado = catalogo.filtrarPorPrecio(20, 30);
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(comic1));
        assertTrue(resultado.contains(comic2));
    }

    @Test
    void testFiltrarPorPrecioLimitesIncluidos() {
        catalogo.altaProducto(figura1);  // 12.00
        List<ProductoTienda> resultado = catalogo.filtrarPorPrecio(12.00, 12.00);
        assertEquals(1, resultado.size());
    }

    @Test
    void testFiltrarPorPrecioSinResultados() {
        catalogo.altaProducto(comic1);   // 24.90
        List<ProductoTienda> resultado = catalogo.filtrarPorPrecio(100, 200);
        assertEquals(0, resultado.size());
    }

    // ===================== ordenarPorPrecio =====================

    @Test
    void testOrdenarPorPrecioAscendente() {
        catalogo.altaProducto(comic1);   // 24.90
        catalogo.altaProducto(juego1);   // 79.90
        catalogo.altaProducto(figura1);  // 12.00

        List<ProductoTienda> resultado = catalogo.ordenarPorPrecio(true);
        assertEquals(figura1, resultado.get(0));
        assertEquals(comic1, resultado.get(1));
        assertEquals(juego1, resultado.get(2));
    }

    @Test
    void testOrdenarPorPrecioDescendente() {
        catalogo.altaProducto(comic1);   // 24.90
        catalogo.altaProducto(juego1);   // 79.90
        catalogo.altaProducto(figura1);  // 12.00

        List<ProductoTienda> resultado = catalogo.ordenarPorPrecio(false);
        assertEquals(juego1, resultado.get(0));
        assertEquals(comic1, resultado.get(1));
        assertEquals(figura1, resultado.get(2));
    }

    @Test
    void testOrdenarPorPrecioNoModificaOriginal() {
        catalogo.altaProducto(comic1);
        catalogo.altaProducto(juego1);
        catalogo.altaProducto(figura1);

        ProductoTienda primeroAntes = catalogo.getProductos().get(0);
        catalogo.ordenarPorPrecio(true);
        ProductoTienda primeroDespues = catalogo.getProductos().get(0);

        assertEquals(primeroAntes, primeroDespues);
    }
}
