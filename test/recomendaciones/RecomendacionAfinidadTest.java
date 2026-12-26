package recomendaciones;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;


import productos.Figura;
import productos.Categoria;
import productos.Producto;
import productos.Reseña;
import usuarios.Cliente;
import pedidos.Pedido;
import pedidos.ProductoCarrito;


class RecomendacionAfinidadTest {

    private RecomendacionAfinidad estrategia;
    private Cliente clientePrueba;
    private Categoria catMarvel;
    private Figura figuraComprada;
    private Figura figuraSugerida;

    @BeforeEach
    void setUp() throws Exception {
        catMarvel = new Categoria("Marvel", "Coleccionables de superhéroes");
        List<Categoria> catalogo = new ArrayList<>();
        catalogo.add(catMarvel);

        figuraComprada = new Figura(UUID.randomUUID(), "Hulk", "Verde", "url1", 30.0f, 10, "Hasbro", "PVC", "20cm");
        figuraSugerida = new Figura(UUID.randomUUID(), "Iron Man", "Rojo", "url2", 40.0f, 10, "Hasbro", "PVC", "15cm");

        figuraComprada.añadeCategoria(catMarvel);
        figuraSugerida.añadeCategoria(catMarvel);

        figuraComprada.añadirReseña(new Reseña(5, "Excelente articulación"));
        figuraSugerida.añadirReseña(new Reseña(4, "Buen acabado"));

        clientePrueba = new Cliente("user1", "pass1", "12345678X", 1, new Date());
        
        estrategia = new RecomendacionAfinidad(catalogo);
    }

    @Test
    void testRecomendarProductoDeMismaCategoria() {
        List<ProductoCarrito> productos = new ArrayList<>();
        productos.add(new ProductoCarrito(figuraComprada, 1));
        clientePrueba.añadirPedido(new Pedido(30.0, productos,clientePrueba));

       
        List<Producto> sugerencias = estrategia.recomendar(clientePrueba);

        assertNotNull(sugerencias); 
        assertTrue(sugerencias.contains(figuraSugerida)); 
        assertFalse(sugerencias.contains(figuraComprada)); 
    }

    @Test
    void testFiltroValoracionBaja() {
        Figura figuraMala = new Figura(UUID.randomUUID(), "Relleno", "Fea", "url", 5.0f, 10, "Marca", "Plástico", "5cm");
        figuraMala.añadeCategoria(catMarvel);
        figuraMala.añadirReseña(new Reseña(1, "Muy mala calidad"));

        List<ProductoCarrito> productos = new ArrayList<>();
        productos.add(new ProductoCarrito(figuraComprada, 1));
        clientePrueba.añadirPedido(new Pedido(30.0, productos,clientePrueba));

        List<Producto> sugerencias = estrategia.recomendar(clientePrueba);

        assertFalse(sugerencias.contains(figuraMala));
    }
}