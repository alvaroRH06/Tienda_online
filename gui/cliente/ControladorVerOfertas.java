package cliente;

import java.awt.event.*;
import java.util.List;
import javax.swing.*;

import intercambios.Oferta;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC de DialogVerOfertas. Gestiona las acciones "Detalles",
 * "Aceptar" y "Rechazar" de cada oferta, y coordina el sub-diálogo de
 * confirmación (DialogConfirmarOferta).
 */
public class ControladorVerOfertas implements ActionListener {

	private final DialogVerOfertas vista;
	@SuppressWarnings("unused")
	private final Sistema sistema;
	@SuppressWarnings("unused")
	private final Cliente clienteActivo;

	private int indiceOfertaPendiente = -1;
	private DialogConfirmarOferta dialogConfirmar;

	/**
	 * @param vista         diálogo de ofertas ya construido
	 * @param sistema       instancia singleton de Sistema
	 * @param clienteActivo cliente propietario del intercambio
	 */
	public ControladorVerOfertas(DialogVerOfertas vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this); // carga las tarjetas y registra listeners
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (cmd.startsWith(DialogVerOfertas.CMD_VER_DETALLES_OFERTA)) {
			int idx = parseIndice(cmd, DialogVerOfertas.CMD_VER_DETALLES_OFERTA);
			onVerDetallesOferta(idx);

		} else if (cmd.startsWith(DialogVerOfertas.CMD_ACEPTAR_OFERTA)) {
			int idx = parseIndice(cmd, DialogVerOfertas.CMD_ACEPTAR_OFERTA);
			onAceptarOferta(idx);

		} else if (cmd.startsWith(DialogVerOfertas.CMD_RECHAZAR_OFERTA)) {
			int idx = parseIndice(cmd, DialogVerOfertas.CMD_RECHAZAR_OFERTA);
			onRechazarOferta(idx);

		} else if (DialogConfirmarOferta.CMD_CONFIRMAR.equals(cmd)) {
			onConfirmarAceptacion();

		} else if (DialogConfirmarOferta.CMD_CANCELAR.equals(cmd)) {
			onCancelarAceptacion();
		}
	}

	private void onVerDetallesOferta(int indice) {
		Oferta oferta = obtenerOferta(indice);
		if (oferta == null)
			return;

		StringBuilder sb = new StringBuilder("<html><b>Objetos ofertados:</b><br>");
		for (ObjetoIntercambio obj : oferta.getObjetosOfertados()) {
			sb.append("• ").append(obj.getNombre()).append("  (").append(String.format("%.2f", obj.getPrecio()))
					.append(" €)").append("<br>");
		}
		sb.append("<br><b>Valor total:</b> ").append(String.format("%.2f", oferta.calcularPrecioOferta())).append(" €");
		sb.append("</html>");

		JOptionPane.showMessageDialog(vista, new JLabel(sb.toString()), "Detalles de la oferta",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void onAceptarOferta(int indice) {
		Oferta oferta = obtenerOferta(indice);
		if (oferta == null)
			return;

		String nombreProducto = oferta.getObjetosOfertados().isEmpty() ? "producto sin nombre"
				: oferta.getObjetosOfertados().get(0).getNombre();

		indiceOfertaPendiente = indice;
		dialogConfirmar = new DialogConfirmarOferta(vista, nombreProducto);
		dialogConfirmar.setControlador(this);
		dialogConfirmar.setVisible(true);
	}

	private void onRechazarOferta(int indice) {
		Oferta oferta = obtenerOferta(indice);
		if (oferta == null)
			return;

		int respuesta = JOptionPane.showConfirmDialog(vista, "¿Seguro que deseas rechazar esta oferta?",
				"Rechazar oferta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (respuesta == JOptionPane.YES_OPTION) {
			JOptionPane.showMessageDialog(vista, "Oferta rechazada (pendiente de integración).", "Rechazar oferta",
					JOptionPane.INFORMATION_MESSAGE);
			vista.refrescarOfertas();
		}
	}

	private void onConfirmarAceptacion() {
		if (dialogConfirmar == null || indiceOfertaPendiente < 0)
			return;

		String fecha = dialogConfirmar.getFecha();
		String hora = dialogConfirmar.getHora();

		if (fecha.isEmpty() || fecha.equals("XX/XX/XXXX") || hora.isEmpty() || hora.equals("XX:XX")) {
			JOptionPane.showMessageDialog(dialogConfirmar, "Por favor, introduce una fecha y hora válidas.",
					"Campos obligatorios", JOptionPane.WARNING_MESSAGE);
			return;
		}

		Oferta oferta = obtenerOferta(indiceOfertaPendiente);
		if (oferta != null) {

			JOptionPane.showMessageDialog(dialogConfirmar,
					"Oferta aceptada. Intercambio el " + fecha + " a las " + hora + " (pendiente de integración).",
					"Oferta aceptada", JOptionPane.INFORMATION_MESSAGE);
		}

		dialogConfirmar.dispose();
		dialogConfirmar = null;
		indiceOfertaPendiente = -1;
		vista.refrescarOfertas();
	}

	private void onCancelarAceptacion() {
		if (dialogConfirmar != null) {
			dialogConfirmar.dispose();
			dialogConfirmar = null;
		}
		indiceOfertaPendiente = -1;
	}

	private int parseIndice(String cmd, String prefijo) {
		try {
			return Integer.parseInt(cmd.substring(prefijo.length()));
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	private Oferta obtenerOferta(int indice) {
		if (indice < 0)
			return null;
		List<Oferta> ofertas = vista.getIntercambio().getOfertas();
		if (indice >= ofertas.size())
			return null;
		return ofertas.get(indice);
	}
}
