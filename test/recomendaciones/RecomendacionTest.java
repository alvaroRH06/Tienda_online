package recomendaciones;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;


import productos.Producto;
import usuarios.Cliente;


class RecomendacionTest {

    private Recomendacion recomendacionPrueba;
    private Cliente clientePrueba;


    private class RecomendacionPrueba extends Recomendacion {
    	private static final long serialVersionUID = 1L;
        @Override
        public List<Producto> recomendar(Cliente c) {
            if (c == null) return new ArrayList<>();
            return new ArrayList<>(); 
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        clientePrueba = new Cliente("user_test", "pass123", "99999999Z", 99, new Date());
        recomendacionPrueba = new RecomendacionPrueba();
    }

    @Test
    void testContratoRecomendar() {
        List<Producto> resultado = recomendacionPrueba.recomendar(clientePrueba);
        
        assertNotNull(resultado);
        assertTrue(resultado instanceof List);
    }

    @Test
    void testRecomendarClienteNull() {
        List<Producto> resultado = recomendacionPrueba.recomendar(null);
        
        assertNotNull(resultado);
        assertEquals(0, resultado.size()); 
    }
}