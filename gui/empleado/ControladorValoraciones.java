package empleado;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import catalogos.CatalogoIntercambio;
import enums.EstadoObjeto;
import enums.EstadoObjetoMiCartera;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Usuario;

/**
 * Controla la valoración de objetos de intercambio desde la vista de empleado.
 * Carga objetos pendientes y permite tasarlos.
 */
public class ControladorValoraciones implements ActionListener {

    private final PanelValoraciones vista;
    private final Sistema sistema;
    private final CatalogoIntercambio catalogoIntercambio;

    /**
     * Inicializa el controlador y configura la recarga de objetos pendientes.
     */
    public ControladorValoraciones(PanelValoraciones vista, Sistema sistema,
            @SuppressWarnings("unused") Empleado empleado) {
        this.vista = vista;
        this.sistema = sistema;
        this.catalogoIntercambio = CatalogoIntercambio.getInstancia();
        vista.setControlador(this);
        vista.setOnRecargar(this::cargarObjetos);
        cargarObjetos();
    }

    /**
     * Carga los objetos de clientes que están pendientes de valorar.
     */
    private void cargarObjetos() {
        List<ObjetoIntercambio> todos = new ArrayList<>();
        for (Usuario u : sistema.getUsuarios()) {
            if (u instanceof Cliente) {
                for (ObjetoIntercambio o : ((Cliente) u).getCartera()) {
                    if (o.getEstadoEnCartera() == EstadoObjetoMiCartera.PendienteValorar) {
                        todos.add(o);
                    }
                }
            }
        }
        vista.setObjetos(todos);
    }

    /**
     * Gestiona la acción de valorar un objeto seleccionado.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        if (cmd.startsWith(PanelValoraciones.CMD_VALORAR)) {
            String uid = cmd.substring(PanelValoraciones.CMD_VALORAR.length());
            ObjetoIntercambio obj = buscarObjeto(uid);
            if (obj != null)
                mostrarDialogoValoracion(obj);
        }
    }

    /**
     * Muestra el diálogo para introducir valor y estado físico del objeto.
     */
    private void mostrarDialogoValoracion(ObjetoIntercambio obj) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        panel.add(new JLabel("Valor tasado (€):"));
        JTextField txtValor = new JTextField("0");
        panel.add(txtValor);

        panel.add(new JLabel("Estado fisico:"));
        String[] estados = { "Perfecto", "MuyBueno", "UsoLigero", "UsoEvidente", "MuyUsado", "Daniado" };
        JComboBox<String> cbEstado = new JComboBox<>(estados);
        panel.add(cbEstado);

        JLabel lblNombre = new JLabel("<html><b>" + obj.getNombre() + "</b></html>");
        String propietario = obj.getUsuario() != null ? obj.getUsuario().getUsuario() : "?";
        JLabel lblOwner = new JLabel("Propietario: " + propietario);

        JPanel info = new JPanel(new BorderLayout(0, 4));
        info.add(lblNombre, BorderLayout.NORTH);
        info.add(lblOwner, BorderLayout.CENTER);
        info.add(panel, BorderLayout.SOUTH);

        int res = JOptionPane.showConfirmDialog(vista, info, "Valorar objeto", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            int valor;
            try {
                valor = Integer.parseInt(txtValor.getText().trim());
                if (valor < 0)
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(vista, "El valor debe ser un numero entero positivo.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            EstadoObjeto estadoFisico = mapEstado((String) cbEstado.getSelectedItem());
            obj.realizarTasacion(valor, estadoFisico);
            catalogoIntercambio.altaProducto(obj);

            JOptionPane.showMessageDialog(
                    vista, "Objeto «" + obj.getNombre() + "» valorado en " + valor + "€ como "
                            + cbEstado.getSelectedItem() + ".",
                    "Valoracion completada", JOptionPane.INFORMATION_MESSAGE);
            cargarObjetos();
        }
    }

    /**
     * Convierte el texto del estado seleccionado a su enum correspondiente.
     */
    private EstadoObjeto mapEstado(String s) {
        switch (s) {
        case "Perfecto":
            return EstadoObjeto.Perfecto;
        case "MuyBueno":
            return EstadoObjeto.MuyBueno;
        case "UsoLigero":
            return EstadoObjeto.UsoLigero;
        case "UsoEvidente":
            return EstadoObjeto.UsoEvidente;
        case "MuyUsado":
            return EstadoObjeto.MuyUsado;
        default:
            return EstadoObjeto.Dañado;
        }
    }

    /**
     * Busca un objeto de intercambio por su identificador.
     */
    private ObjetoIntercambio buscarObjeto(String uid) {
        for (Usuario u : sistema.getUsuarios()) {
            if (u instanceof Cliente) {
                for (ObjetoIntercambio o : ((Cliente) u).getCartera()) {
                    if (o.getID().toString().equals(uid))
                        return o;
                }
            }
        }
        return null;
    }
}