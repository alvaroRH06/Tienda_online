package gestor;

import pedidos.Carrito;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel del panel de control que permite al gestor consultar y modificar el
 * tiempo de reserva de stock del carrito de los clientes.
 *
 * Muestra el valor actual (Carrito.getTiempoReserva) como etiqueta de solo
 * lectura y un campo editable para introducir el nuevo valor en horas.
 */
public class PanelReservaCarrito extends JPanel {

	private static final long serialVersionUID = 1L;

	private JLabel lblValorActual;
	private JTextField campoNuevoValor;

	/**
	 * Construye el panel de configuracion de reserva de carrito.
	 */
	public PanelReservaCarrito() {
		this.setLayout(new BorderLayout(0, 10));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel lblTitulo = new JLabel("Reserva de carrito");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblTitulo.setBorder(new EmptyBorder(0, 0, 5, 0));
		this.add(lblTitulo, BorderLayout.NORTH);
		this.add(construirCuerpo(), BorderLayout.CENTER);
		refrescarValorActual();
	}

	private JPanel construirCuerpo() {
		JPanel cuerpo = new JPanel(new GridBagLayout());
		cuerpo.setBackground(Color.WHITE);
		cuerpo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)),
				new EmptyBorder(15, 15, 15, 15)));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.anchor = GridBagConstraints.WEST;

		gbc.gridx = 0;
		gbc.gridy = 0;
		cuerpo.add(new JLabel("Reserva actual"), gbc);

		lblValorActual = new JLabel("—");
		lblValorActual.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblValorActual.setPreferredSize(new Dimension(70, 26));
		lblValorActual.setHorizontalAlignment(SwingConstants.CENTER);
		lblValorActual.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)), new EmptyBorder(2, 8, 2, 8)));
		gbc.gridx = 1;
		cuerpo.add(lblValorActual, gbc);

		gbc.gridx = 2;
		cuerpo.add(new JLabel("Horas"), gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		cuerpo.add(new JLabel("Nueva reserva"), gbc);

		campoNuevoValor = new JTextField();
		campoNuevoValor.setPreferredSize(new Dimension(70, 26));
		campoNuevoValor.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.gridx = 1;
		cuerpo.add(campoNuevoValor, gbc);

		gbc.gridx = 2;
		cuerpo.add(new JLabel("Horas"), gbc);

		JButton btnActualizar = new JButton("Actualizar");
		btnActualizar.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnActualizar.setBackground(new Color(80, 80, 80));
		btnActualizar.setForeground(Color.WHITE);
		btnActualizar.setOpaque(true);
		btnActualizar.setBorderPainted(false);
		btnActualizar.setFocusPainted(false);
		btnActualizar.addActionListener(e -> ejecutarActualizacion());
		gbc.gridx = 3;
		cuerpo.add(btnActualizar, gbc);

		gbc.gridx = 4;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		cuerpo.add(new JLabel(), gbc);

		return cuerpo;
	}

	private void refrescarValorActual() {
		lblValorActual.setText(String.valueOf(Carrito.getTiempoReserva()));
	}

	private void ejecutarActualizacion() {
		String texto = campoNuevoValor.getText().trim();

		if (texto.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Introduce un valor.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int nuevasHoras;
		try {
			nuevasHoras = Integer.parseInt(texto);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "El valor debe ser un número entero.", "Formato incorrecto",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (nuevasHoras <= 0) {
			JOptionPane.showMessageDialog(this, "El valor debe ser mayor que 0.", "Valor inválido",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		boolean exito = Carrito.cambiarTiempoReservaCarrito(nuevasHoras);

		if (exito) {
			refrescarValorActual();
			campoNuevoValor.setText("");
			JOptionPane.showMessageDialog(this, "Reserva de carrito actualizada a " + nuevasHoras + " horas.",
					"Actualizado", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "No se pudo actualizar el valor.", "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
