package navigation;

import javax.swing.JOptionPane;

import cliente.ClienteFrame;
import empleado.EmpleadoFrame;
import gestor.VentanaGestor;
import login.LoginFrame;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Gestor;
import usuarios.Usuario;

/**
 * Este controlador decide qué pantalla enseñar después del login.
 * También permite volver al login cuando se cierra sesión.
 */
public class NavigationController implements LoginCallback {

    private static final String CARD_LOGIN = "login";
    private static final String CARD_CLIENTE = "cliente";
    private static final String CARD_EMPLEADO = "empleado";
    private static final String CARD_GESTOR = "gestor";

    private final MainWindow ventana;
    private final Sistema sistema;

    /**
     * Guarda la ventana principal y el sistema para movernos entre vistas.
     */
    public NavigationController(MainWindow ventana, Sistema sistema) {
        this.ventana = ventana;
        this.sistema = sistema;
    }

    /**
     * Crea y muestra la pantalla de login.
     */
    public void mostrarLogin() {
        LoginFrame loginPanel = new LoginFrame(sistema, this);
        ventana.registrarCarta(CARD_LOGIN, loginPanel);
        ventana.mostrarCarta(CARD_LOGIN);
    }

    /**
     * Según el usuario que entra, abre su panel correspondiente.
     */
    @Override
    public void onLoginSuccess(Usuario usuario, Sistema sistema) {
        if (usuario instanceof Gestor) {
            VentanaGestor gestorPanel = new VentanaGestor((Gestor) usuario);
            gestorPanel.setLogoutCallback(this::mostrarLogin);
            ventana.registrarCarta(CARD_GESTOR, gestorPanel);
            ventana.mostrarCarta(CARD_GESTOR);
        } else if (usuario instanceof Empleado) {
            EmpleadoFrame empPanel = new EmpleadoFrame((Empleado) usuario, sistema);
            empPanel.setLogoutCallback(this::mostrarLogin);
            ventana.registrarCarta(CARD_EMPLEADO, empPanel);
            ventana.mostrarCarta(CARD_EMPLEADO);
        } else if (usuario instanceof Cliente || usuario == null) {
            // usuario == null → modo invitado (puede navegar el catálogo sin login)
            ClienteFrame clientePanel = new ClienteFrame((Cliente) usuario, sistema);
            clientePanel.setLogoutCallback(this::mostrarLogin);
            ventana.registrarCarta(CARD_CLIENTE, clientePanel);
            ventana.mostrarCarta(CARD_CLIENTE);
        } else {
            JOptionPane.showMessageDialog(ventana, "Tipo de usuario no reconocido.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}