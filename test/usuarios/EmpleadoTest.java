package usuarios;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import enums.TipoEmpleado;
import sistema.Sistema;

class EmpleadoTest {

    private Empleado empleado;

    @BeforeEach
    void setUp() {
        String contraseñaCifrada = Sistema.cifrarContraseña("emp123");
        empleado = new Empleado("empleado1", contraseñaCifrada, "11111111B", 10,
                new Date(), TipoEmpleado.Ventas);
    }

    // ===================== Constructor =====================

    @Test
    void testConstructor() {
        assertEquals("empleado1", empleado.getUsuario());
        assertEquals("11111111B", empleado.getDNI());
        assertEquals(10, empleado.getID());
        assertNotNull(empleado.getRoles());
    }

    @Test
    void testContraseñaCifrada() {
        String cifrada = Sistema.cifrarContraseña("emp123");
        assertEquals(cifrada, empleado.getContraseña());
        assertNotEquals("emp123", empleado.getContraseña());
    }

    // ===================== Roles =====================

    @Test
    void testSetRoles() {
        List<TipoEmpleado> roles = new ArrayList<>();
        roles.add(TipoEmpleado.Ventas);
        roles.add(TipoEmpleado.Pedidos);
        empleado.setRoles(roles);
        assertEquals(2, empleado.getRoles().size());
        assertTrue(empleado.getRoles().contains(TipoEmpleado.Ventas));
        assertTrue(empleado.getRoles().contains(TipoEmpleado.Pedidos));
    }

    @Test
    void testModificarPermisos() {
        Empleado otro = new Empleado("empleado2", Sistema.cifrarContraseña("pass"),
                "22222222C", 11, new Date(), TipoEmpleado.Pedidos);

        List<TipoEmpleado> nuevosRoles = new ArrayList<>();
        nuevosRoles.add(TipoEmpleado.Valoracion);
        nuevosRoles.add(TipoEmpleado.Ventas);

        empleado.modificarPermisos(otro, nuevosRoles);
        assertEquals(2, otro.getRoles().size());
        assertTrue(otro.getRoles().contains(TipoEmpleado.Valoracion));
    }

    @Test
    void testModificarPermisosNull() {
        empleado.modificarPermisos(null, new ArrayList<>());
        // no debe lanzar excepcion
    }

    @Test
    void testModificarPermisosRolesNull() {
        Empleado otro = new Empleado("empleado2", Sistema.cifrarContraseña("pass"),
                "22222222C", 11, new Date(), TipoEmpleado.Pedidos);
        empleado.modificarPermisos(otro, null);
        // no debe cambiar nada ni lanzar excepcion
    }
}
