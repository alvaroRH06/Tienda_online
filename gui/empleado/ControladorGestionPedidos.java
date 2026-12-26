package empleado;

import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import enums.EstadoPedido;
import pedidos.Pedido;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Usuario;

/**
 * Controla la gestión de pedidos en la vista de empleado.
 * Carga pedidos activos y actualiza su estado.
 */
public class ControladorGestionPedidos implements ActionListener {

    private final PanelGestionPedidos vista;
    private final Sistema sistema;
    private final Empleado empleado;

    /**
     * Inicializa el controlador y enlaza la recarga de pedidos con la vista.
     */
    public ControladorGestionPedidos(PanelGestionPedidos vista, Sistema sistema, Empleado empleado) {
        this.vista = vista;
        this.sistema = sistema;
        this.empleado = empleado;
        // El controlador se lo creo antes de los pedidos para que crearTarjeta vaya bien, me daba fallo sino.
        vista.setControlador(this);
        vista.setOnRecargar(this::cargarPedidos);
        cargarPedidos();
    }

    //Carga y refresco

    /**
     * Carga todos los pedidos no recogidos y los muestra ordenados por fecha.
     */
    private void cargarPedidos() {
        List<Pedido> todos = new ArrayList<>();
        for (Usuario u : sistema.getUsuarios()) {
            if (u instanceof Cliente) {
                for (Pedido p : ((Cliente) u).getPedidosCliente()) {
                    if (p.getEstado() != EstadoPedido.recogido) {
                        todos.add(p);
                    }
                }
            }
        }
        todos.sort((a, b) -> b.getFechaPedido().compareTo(a.getFechaPedido()));
        vista.setPedidos(todos);
    }

    //Manejo de acciones de los botones

    /**
     * Gestiona las acciones para cambiar el estado de los pedidos.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.startsWith(PanelGestionPedidos.CMD_EN_PREPARACION)) {
            String uid = cmd.substring(PanelGestionPedidos.CMD_EN_PREPARACION.length());
            Pedido p = buscarPedido(uid);
            if (p != null) {
                boolean ok = sistema.actualizarEstadoPedido(empleado, p, EstadoPedido.enPreparacion);
                if (!ok)
                    JOptionPane.showMessageDialog(vista, "No se pudo actualizar el estado del pedido.", "Error",
                            JOptionPane.ERROR_MESSAGE);
            }
            cargarPedidos();

        } else if (cmd.startsWith(PanelGestionPedidos.CMD_LISTO)) {
            String uid = cmd.substring(PanelGestionPedidos.CMD_LISTO.length());
            Pedido p = buscarPedido(uid);
            if (p != null) {
                boolean ok = sistema.actualizarEstadoPedido(empleado, p, EstadoPedido.listo);
                if (!ok)
                    JOptionPane.showMessageDialog(vista, "No se pudo marcar el pedido como listo.", "Error",
                            JOptionPane.ERROR_MESSAGE);
            }
            cargarPedidos();

        } else if (cmd.startsWith(PanelGestionPedidos.CMD_RECOGIDO)) {
            String uid = cmd.substring(PanelGestionPedidos.CMD_RECOGIDO.length());
            Pedido p = buscarPedido(uid);
            if (p != null) {
                boolean ok = sistema.actualizarEstadoPedido(empleado, p, EstadoPedido.recogido);
                if (!ok)
                    JOptionPane.showMessageDialog(vista, "No se pudo registrar la entrega del pedido.", "Error",
                            JOptionPane.ERROR_MESSAGE);
            }
            // cargarPedidos() y luego la tarjeta debería desaparecer sola
            cargarPedidos();
        }
    }

    /**
     * Busca un pedido por su identificador textual.
     */
    private Pedido buscarPedido(String uid) {
        for (Usuario u : sistema.getUsuarios()) {
            if (u instanceof Cliente) {
                for (Pedido p : ((Cliente) u).getPedidosCliente()) {
                    if (p.getId().toString().equals(uid))
                        return p;
                }
            }
        }
        return null;
    }

    /**
     * Muestra un diálogo con la notificación de un nuevo pedido.
     */
    public void mostrarNotificacionNuevoPedido(Pedido pedido) {
        if (pedido == null)
            return;
        Window ventanaPadre = SwingUtilities.getWindowAncestor(vista);
        DialogoNotificacionPedido dialog = new DialogoNotificacionPedido(ventanaPadre, pedido);
        dialog.setVisible(true);
    }
}