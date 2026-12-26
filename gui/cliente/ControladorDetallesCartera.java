package cliente;

import java.awt.event.*;
import javax.swing.*;

import intercambios.Intercambio;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC de DialogDetallesCartera. Gestiona la acción "Retirar Oferta"
 * sobre un producto en estado Intercambiandose.
 */
public class ControladorDetallesCartera implements ActionListener {

	private final DialogDetallesCartera vista;
	@SuppressWarnings("unused")
	private final Sistema sistema;
	@SuppressWarnings("unused")
	private final Cliente clienteActivo;
	private final ObjetoIntercambio objeto;
	private final Intercambio intercambio;

	/**
	 * @param vista         diálogo de detalles ya construido
	 * @param objeto        producto cuyo detalle se muestra
	 * @param intercambio   intercambio activo asociado (puede ser null)
	 * @param sistema       instancia singleton de Sistema
	 * @param clienteActivo cliente propietario del objeto
	 */
	public ControladorDetallesCartera(DialogDetallesCartera vista, ObjetoIntercambio objeto, Intercambio intercambio,
			Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.objeto = objeto;
		this.intercambio = intercambio;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (DialogDetallesCartera.CMD_RETIRAR_OFERTA.equals(e.getActionCommand())) {
			onRetirarOferta();
		}
	}

	private void onRetirarOferta() {
		int confirmacion = JOptionPane.showConfirmDialog(vista,
				"<html>¿Seguro que deseas retirar <b>\"" + objeto.getNombre() + "\"</b> del intercambio?<br>"
						+ "El objeto volverá a estar disponible en tu cartera.</html>",
				"Retirar del intercambio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (confirmacion != JOptionPane.YES_OPTION)
			return;

		if (intercambio != null) {

			intercambio.cancelarIntercambioAutomaticamente();
		} else {
			objeto.retirarDeIntercambio();
		}

		JOptionPane.showMessageDialog(vista, "\"" + objeto.getNombre() + "\" retirado del intercambio correctamente.",
				"Retirado", JOptionPane.INFORMATION_MESSAGE);

		vista.dispose();
	}
}
