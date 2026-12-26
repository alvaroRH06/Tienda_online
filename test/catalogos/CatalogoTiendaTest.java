package catalogos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.ProductoTienda;
import productos.Reseña;
import enums.TipoJuego;

class CatalogoTiendaTest {

    private CatalogoTienda catalogo;
    private Comic comic1;
    private Comic comic2;
    private Figura figura1;
    private JuegoDeMesa juego1;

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

        // añadimos reseñas para poder probar filtros y ordenaciones
        comic1.añadirReseña(new Reseña(5, "Muy bueno"));
        comic1.añadirReseña(new Reseña(4, "Buen comic"));
        // valoracion media comic1 = 4.5

        comic2.añadirReseña(new Reseña(3, "Normal"));
        // valoracion media comic2 = 3.0

        figura1.añadirReseña(new Reseña(5, "Genial"));
        figura1.añadirReseña(new Reseña(5, "Perfecta"));
        figura1.añadirReseña(new Reseña(4, "Bien"));
        // valoracion media figura1 = 4.66

        // juego1 no tiene reseñas, valoracion media = 0

        // añadimos ventas
        comic1.añadirVentas(50);
        comic2.añadirVentas(120);
        figura1.añadirVentas(30);
        juego1.añadirVentas(200);

        catalogo.altaProducto(comic1);
        catalogo.altaProducto(comic2);
        catalogo.altaProducto(figura1);
        catalogo.altaProducto(juego1);
    }

    // ===================== filtrarPorPuntuacion =====================

    @Test
    void testFiltrarPorPuntuacion() {
        List<ProductoTienda> resultado = catalogo.filtrarPorPuntuacion(4);
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(comic1));    // 4.5 > 4
        assertTrue(resultado.contains(figura1));   // 4.66 > 4
    }

    @Test
    void testFiltrarPorPuntuacionAlta() {
        List<ProductoTienda> resultado = catalogo.filtrarPorPuntuacion(5);
        assertEquals(0, resultado.size());
    }

    @Test
    void testFiltrarPorPuntuacionBaja() {
        List<ProductoTienda> resultado = catalogo.filtrarPorPuntuacion(0);
        // todos menos juego1 que tiene 0
        assertEquals(3, resultado.size());
    }

    // ===================== ordenarPorPuntuacion =====================

    @Test
    void testOrdenarPorPuntuacion() {
        List<ProductoTienda> resultado = catalogo.ordenarPorPuntuacion();
        // orden: figura1(4.66), comic1(4.5), comic2(3.0), juego1(0)
        assertEquals(figura1, resultado.get(0));
        assertEquals(comic1, resultado.get(1));
        assertEquals(comic2, resultado.get(2));
        assertEquals(juego1, resultado.get(3));
    }

    // ===================== ordenarPorComentarios =====================

    @Test
    void testOrdenarPorComentarios() {
        List<ProductoTienda> resultado = catalogo.ordenarPorComentarios();
        // figura1(3 reseñas), comic1(2), comic2(1), juego1(0)
        assertEquals(figura1, resultado.get(0));
        assertEquals(comic1, resultado.get(1));
        assertEquals(comic2, resultado.get(2));
        assertEquals(juego1, resultado.get(3));
    }

    // ===================== ordenarPorAlfabetico =====================

    @Test
    void testOrdenarPorAlfabeticoAscendente() {
        List<ProductoTienda> resultado = catalogo.ordenarPorAlfabetico(true);
        // Batman, Catan, Figura Ironman, Watchmen
        assertEquals(comic1, resultado.get(0));
        assertEquals(juego1, resultado.get(1));
        assertEquals(figura1, resultado.get(2));
        assertEquals(comic2, resultado.get(3));
    }

    @Test
    void testOrdenarPorAlfabeticoDescendente() {
        List<ProductoTienda> resultado = catalogo.ordenarPorAlfabetico(false);
        // Watchmen, Figura Ironman, Catan, Batman
        assertEquals(comic2, resultado.get(0));
        assertEquals(figura1, resultado.get(1));
        assertEquals(juego1, resultado.get(2));
        assertEquals(comic1, resultado.get(3));
    }

    // ===================== ordenarPorVentas =====================

    @Test
    void testOrdenarPorVentas() {
        List<ProductoTienda> resultado = catalogo.ordenarPorVentas();
        // juego1(200), comic2(120), comic1(50), figura1(30)
        assertEquals(juego1, resultado.get(0));
        assertEquals(comic2, resultado.get(1));
        assertEquals(comic1, resultado.get(2));
        assertEquals(figura1, resultado.get(3));
    }

    // ===================== cargarStockDesdeFichero =====================

    @Test
    void testCargarStockFicheroNoExistente() {
        catalogo.vaciarCatalogo();
        catalogo.cargarStockDesdeFichero("fichero_que_no_existe.txt");
        // no debe lanzar excepcion, simplemente no carga nada
        assertEquals(0, catalogo.getProductos().size());
    }
}
