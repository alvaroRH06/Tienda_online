package usuarios;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.TipoEmpleado;
import sistema.Sistema;

class GestorTest {

    private Gestor gestor;

    @BeforeEach
    void setUp() {
        String contraseñaCifrada = Sistema.cifrarContraseña("admin");
        gestor = new Gestor("admin", contraseñaCifrada, "00000000A", 0, new Date());
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals("admin", gestor.getUsuario());
        assertEquals("00000000A", gestor.getDNI());
        assertEquals(0, gestor.getID());
    }

    // ===================== Cambiar contraseña propia =====================

    @Test
    void testCambiarMiContraseña() {
    	boolean resultado = gestor.cambiarMiContraseña("admin", "nuevaAdmin");
        assertTrue(resultado);
        assertEquals(Sistema.cifrarContraseña("nuevaAdmin"), gestor.getContraseña());
    }

    @Test
    void testCambiarMiContraseñaAntiguaIncorrecta() {
        String antes = gestor.getContraseña();
        boolean resultado = gestor.cambiarMiContraseña("claveEquivocada", "nuevaAdmin");
        assertFalse(resultado);
        assertEquals(antes, gestor.getContraseña());
    }
    
    @Test
    void testCambiarMiContraseñaNull() {
    	String antes = gestor.getContraseña();
        boolean resultado = gestor.cambiarMiContraseña("admin", null);
        assertFalse(resultado);
        assertEquals(antes, gestor.getContraseña());
    }

    @Test
    void testCambiarMiContraseñaVacia() {
    	String antes = gestor.getContraseña();
        boolean resultado = gestor.cambiarMiContraseña("admin", "");
        assertFalse(resultado);
        assertEquals(antes, gestor.getContraseña());
    }

    // ===================== Cambiar contraseña empleado =====================

    @Test
    void testCambiarContraseñaEmpleadoNull() {
        assertFalse(gestor.cambiarContraseñaEmpl(null, "nueva"));
    }

    @Test
    void testCambiarContraseñaEmpleadoContraseñaNull() {
        Empleado emp = new Empleado("emp1", Sistema.cifrarContraseña("vieja"),
                "11111111B", 1, new Date(), TipoEmpleado.Ventas);
        assertFalse(gestor.cambiarContraseñaEmpl(emp, null));
    }

    @Test
    void testCambiarContraseñaEmpleadoContraseñaVacia() {
        Empleado emp = new Empleado("emp1", Sistema.cifrarContraseña("vieja"),
                "11111111B", 1, new Date(), TipoEmpleado.Ventas);
        assertFalse(gestor.cambiarContraseñaEmpl(emp, ""));
    }
}
