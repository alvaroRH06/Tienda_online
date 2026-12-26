package cliente;

import java.awt.event.*;
import javax.swing.*;

import enums.EstadoObjetoMiCartera;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC del diálogo de solicitud de valoración. Gestiona el pago de
 * la tasación y la actualización del estado del producto.
 */
public class ControladorSolicitarValoracion implements ActionListener {

	private final DialogSolicitarValoracion vista;
	@SuppressWarnings("unused")
	private final Sistema sistema;
	private final Cliente clienteActivo;
	private final ObjetoIntercambio objeto;

	public ControladorSolicitarValoracion(DialogSolicitarValoracion vista, ObjetoIntercambio objeto, Sistema sistema,
			Cliente clienteActivo) {
		this.vista = vista;
		this.objeto = objeto;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);

		String tarjetaGuardada = clienteActivo.getNumeroTarjeta();
		if (tarjetaGuardada != null && !tarjetaGuardada.isEmpty()) {
			vista.preRellenarTarjeta(tarjetaGuardada);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (DialogSolicitarValoracion.CMD_PROCEDER_PAGO.equals(e.getActionCommand())) {
			onProcederPago();
		}
	}

	private void onProcederPago() {
		String numTarjeta = vista.getNumeroTarjeta();

		if (numTarjeta.isEmpty()) {
			vista.mostrarError("Introduce un número de tarjeta.");
			return;
		}

		clienteActivo.setNumeroTarjeta(numTarjeta);
		objeto.solicitarTasacion();

		if (objeto.getEstadoEnCartera() == EstadoObjetoMiCartera.PendienteValorar) {
			JOptionPane.showMessageDialog(vista,
					"Solicitud de valoración registrada correctamente.\n"
							+ "Acércate a la tienda para completar la tasación presencial.",
					"Solicitud enviada", JOptionPane.INFORMATION_MESSAGE);
			vista.dispose();
		} else {
			vista.mostrarError("El pago no pudo procesarse. Verifica el número de tarjeta e inténtalo de nuevo.");
		}
	}
}
