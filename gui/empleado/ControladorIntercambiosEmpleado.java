package empleado;

import java.awt.event.*;
import java.util.*;
import javax.swing.*;

import enums.EstadoOferta;
import intercambios.IntercambioAceptado;
import intercambios.Oferta;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Usuario;

/**
 * Controla la gestión de intercambios pendientes en la vista de empleado.
 * Carga intercambios aceptados y permite marcarlos como completados.
 */
public class ControladorIntercambiosEmpleado implements ActionListener {

    private final PanelIntercambiosEmpleado vista;
    private final Sistema sistema;

    /**
     * Inicializa el controlador y configura la recarga de intercambios.
     */
    public ControladorIntercambiosEmpleado(PanelIntercambiosEmpleado vista, Sistema sistema,
            @SuppressWarnings("unused") Empleado empleado) {
        this.vista = vista;
        this.sistema = sistema;
        vista.setControlador(this);
        vista.setOnRecargar(this::cargarIntercambios);
        cargarIntercambios();
    }

    //Carga

    /**
     * Carga los intercambios aceptados que aún no han sido completados.
     */
    private void cargarIntercambios() {
        List<IntercambioAceptado> pendientes = new ArrayList<>();
        for (Usuario u : sistema.getUsuarios()) {
            if (u instanceof Cliente) {
                for (Oferta o : ((Cliente) u).getOfertasRealizadas()) {
                    if (o.getEstado() == EstadoOferta.Aceptada && o.getIntercambio() != null
                            && o.getIntercambio().getIntercambioAceptado() != null) {
                        IntercambioAceptado ia = o.getIntercambio().getIntercambioAceptado();
                        // Solo mostrar los que aún no han sido supervisados
                        if (!ia.getCompletado() && !pendientes.contains(ia)) {
                            pendientes.add(ia);
                        }
                    }
                }
            }
        }
        vista.setIntercambios(pendientes);
    }

    //Eventos

    /**
     * Procesa las acciones de finalización de intercambios desde la interfaz.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        if (cmd.startsWith(PanelIntercambiosEmpleado.CMD_FINALIZAR)) {
            String idxStr = cmd.substring(PanelIntercambiosEmpleado.CMD_FINALIZAR.length());
            try {
                int idx = Integer.parseInt(idxStr);
                List<IntercambioAceptado> lista = vista.getIntercambios();
                if (idx >= 0 && idx < lista.size()) {
                    finalizarIntercambio(lista.get(idx), idx);
                }
            } catch (NumberFormatException ex) {
                // no creo que vaya a dar fallo esto nunca
            }
        }
    }

    //Lógica de finalización

    /**
     * Finaliza un intercambio añadiendo observaciones y actualizando la vista.
     */
    private void finalizarIntercambio(IntercambioAceptado ia, int idx) {
        String obs = vista.getObservaciones(idx);

        if (obs.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(vista,
                    "No has escrito observaciones. ¿Deseas finalizar el intercambio igualmente?",
                    "Observaciones vacías", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION)
                return;
        }

        ia.añadirObservaciones(obs);
        ia.intercambioCompletado();

        // Recargar: el intercambio ya aparece como completado y el filtro no debería enseñarlo
        cargarIntercambios();
    }
}