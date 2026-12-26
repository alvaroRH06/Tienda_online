package login;

import java.awt.event.*;
import sistema.Sistema;

/**
 * Este controlador conecta el botón del login con la vista.
 * Cuando llega una acción, intenta iniciar la sesión.
 */
public class ControladorLogin implements ActionListener {

    private final LoginFrame vista;

    /**
     * Guarda la referencia de la vista para poder lanzar el login desde aquí.
     */
    public ControladorLogin(LoginFrame vista, Sistema sistema) {
        this.vista = vista;
    }

    /**
     * Se ejecuta al pulsar en el login y le dice a la vista que lo intente.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        vista.intentarLogin();
    }
}