package navigation;

import java.awt.*;
import javax.swing.*;
import sistema.Sistema;

/**
 * Esta es la ventana principal de toda la aplicación.
 * Aquí se van mostrando los paneles con un CardLayout.
 */
public class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelRaiz = new JPanel(cardLayout);

    /**
     * Configura la ventana y arranca mostrando la pantalla de login.
     */
    public MainWindow(Sistema sistema) {
        super("El Santuario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setContentPane(panelRaiz);

        NavigationController navCtrl = new NavigationController(this, sistema);
        navCtrl.mostrarLogin();
    }

    /**
     * Registra un panel nuevo dentro del CardLayout con su nombre.
     */
    void registrarCarta(String nombre, JPanel panel) {
        panelRaiz.add(panel, nombre);
    }

    /**
     * Cambia a la vista especificada y refresca el contenido de la ventana.
     */
    void mostrarCarta(String nombre) {
        cardLayout.show(panelRaiz, nombre);
        panelRaiz.revalidate();
        panelRaiz.repaint();
    }
}