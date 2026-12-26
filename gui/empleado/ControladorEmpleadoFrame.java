package empleado;

import java.awt.Window;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import notificaciones.Notificacion;
import notificaciones.NotificacionPedido;
import sistema.Sistema;
import usuarios.Empleado;

/**
 * Controlador del marco principal del empleado.
 * Gestiona navegación, paneles y acciones generales de la vista.
 */
public class ControladorEmpleadoFrame implements ActionListener {

    private final EmpleadoFrame vista;
    private final Empleado empleado;
    private final Sistema sistema;
    private ControladorCatalogoVentas controladorCatalogo;

    /**
     * Inicializa el controlador principal del empleado y registra subcontroladores.
     */
    public ControladorEmpleadoFrame(EmpleadoFrame vista, Empleado empleado, Sistema sistema) {
        this.vista = vista;
        this.empleado = empleado;
        this.sistema = sistema;

        vista.setControlador(this);

        // Otross controladores por si el panel ya fue creado
        if (vista.getPanelCatalogoVentas() != null)
            controladorCatalogo = new ControladorCatalogoVentas(vista.getPanelCatalogoVentas(), sistema, empleado);
        if (vista.getPanelNuevoProducto() != null)
            new ControladorNuevoProducto(vista.getPanelNuevoProducto(), sistema, empleado);
        if (vista.getPanelGestionPedidos() != null)
            new ControladorGestionPedidos(vista.getPanelGestionPedidos(), sistema, empleado);
        if (vista.getPanelValoraciones() != null)
            new ControladorValoraciones(vista.getPanelValoraciones(), sistema, empleado);
        if (vista.getPanelIntercambiosEmpleado() != null)
            new ControladorIntercambiosEmpleado(vista.getPanelIntercambiosEmpleado(), sistema, empleado);

        // Panel por defecto
        vista.mostrarPanel(EmpleadoFrame.CARD_CATALOGO_VENTAS);
    }

    /**
     * Atiende los eventos de la interfaz y ejecuta la acción correspondiente.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
        case EmpleadoFrame.CMD_CATALOGO:
            if (controladorCatalogo != null)
                controladorCatalogo.recargar();
            vista.mostrarPanel(EmpleadoFrame.CARD_CATALOGO_VENTAS);
            break;
        case EmpleadoFrame.CMD_NUEVO_PRODUCTO_FORM:
            vista.mostrarPanel(EmpleadoFrame.CARD_NUEVO_PRODUCTO);
            break;
        case EmpleadoFrame.CMD_NUEVA_CATEGORIA:
            mostrarDialogoNuevaCategoria();
            break;
        case EmpleadoFrame.CMD_PEDIDOS:
            if (vista.getPanelGestionPedidos() != null)
                vista.getPanelGestionPedidos().recargar();
            vista.mostrarPanel(EmpleadoFrame.CARD_PEDIDOS);
            break;
        case EmpleadoFrame.CMD_VALORACIONES:
            if (vista.getPanelValoraciones() != null)
                vista.getPanelValoraciones().recargar();
            vista.mostrarPanel(EmpleadoFrame.CARD_VALORACIONES);
            break;
        case EmpleadoFrame.CMD_INTERCAMBIOS_EMP:
            if (vista.getPanelIntercambiosEmpleado() != null)
                vista.getPanelIntercambiosEmpleado().recargar();
            vista.mostrarPanel(EmpleadoFrame.CARD_INTERCAMBIOS_EMP);
            break;
        case EmpleadoFrame.CMD_PERFIL:
            mostrarPerfil();
            break;
        case EmpleadoFrame.CMD_NOTIFICACIONES:
            mostrarNotificaciones();
            break;
        case EmpleadoFrame.CMD_LOGOUT:
            Runnable cb = vista.getLogoutCallback();
            if (cb != null)
                cb.run();
            break;
        default:
            break;
        }
    }

    /**
     * Cambia la vista al panel de perfil del empleado.
     */
    private void mostrarPerfil() {
        vista.mostrarPanel(EmpleadoFrame.CARD_PERFIL);
    }

    /**
     * Abre el diálogo de nueva categoría y refresca categorías en paneles relacionados.
     */
    private void mostrarDialogoNuevaCategoria() {
        java.awt.Window ventana = SwingUtilities.getWindowAncestor(vista);
        new ControladorNuevaCategoria(ventana, sistema);

        java.util.List<productos.Categoria> cats = sistema.getCategorias();
        if (vista.getPanelCatalogoVentas() != null)
            vista.getPanelCatalogoVentas().recargarCategorias(cats);
        if (vista.getPanelNuevoProducto() != null)
            vista.getPanelNuevoProducto().cargarCategorias(cats);
    }

    /**
     * Muestra notificaciones de pedidos pendientes y las marca como leídas.
     */
    private void mostrarNotificaciones() {
        // Recoger solo las NotificacionPedido no leídas del empleado
        List<NotificacionPedido> pendientes = new ArrayList<>();
        for (Notificacion n : empleado.getNotificaciones()) {
            if (n instanceof NotificacionPedido) {
                NotificacionPedido np = (NotificacionPedido) n;
                if (np.isParaEmpleado() && !np.getLectura()) {
                    pendientes.add(np);
                }
            }
        }

        if (pendientes.isEmpty()) {
            DialogoSinNotificaciones.mostrar(SwingUtilities.getWindowAncestor(vista));
            return;
        }

        // Mostrar un diálogo detallado por cada pedido pendiente y marcar como leída
        Window ventana = SwingUtilities.getWindowAncestor(vista);
        for (NotificacionPedido np : pendientes) {
            new DialogoNotificacionPedido(ventana, np.getPedido()).setVisible(true);
            np.marcarComoLeida();
        }

        // Recargar el panel de pedidos si está activo para reflejar cambios de estado
        if (vista.getPanelGestionPedidos() != null) {
            vista.getPanelGestionPedidos().recargar();
        }
    }
}