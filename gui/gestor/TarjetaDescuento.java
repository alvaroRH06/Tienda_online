package gestor;

import descuentos.Descuento;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Componente visual que representa un descuento activo en la lista del panel de
 * descuentos. Muestra el nombre del primer producto afectado, la descripcion
 * del descuento, la fecha de fin y los botones "Detalles" y "Extender". Un
 * icono de papelera en la esquina superior derecha permite eliminar el
 * descuento.
 */
public class TarjetaDescuento extends JPanel {

	private static final long serialVersionUID = 1L;

	private Descuento descuento;
	private ActionListener listenerEliminar;

	/**
	 * Construye la tarjeta visual para el descuento dado.
	 *
	 * @param descuento el descuento a representar
	 */
	public TarjetaDescuento(Descuento descuento) {
		this.descuento = descuento;

		this.setLayout(new BorderLayout(8, 0));
		this.setBackground(Color.WHITE);
		this.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)),
				new EmptyBorder(10, 12, 10, 12)));
		this.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
		this.setAlignmentX(Component.LEFT_ALIGNMENT);

		this.add(construirContenido(), BorderLayout.CENTER);
		this.add(construirBotones(), BorderLayout.EAST);
	}

	private JPanel construirContenido() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);

		JPanel filaTop = new JPanel(new BorderLayout());
		filaTop.setOpaque(false);

		String nombreProducto = descuento.getProductos().isEmpty() ? "(Sin producto)"
				: descuento.getProductos().get(0).getNombre();
		JLabel lblNombre = new JLabel(nombreProducto);
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));

		JButton btnEliminar = new JButton("🗑");
		btnEliminar.setFont(new Font("SansSerif", Font.PLAIN, 13));
		btnEliminar.setBorderPainted(false);
		btnEliminar.setContentAreaFilled(false);
		btnEliminar.setFocusPainted(false);
		btnEliminar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnEliminar.addActionListener(e -> {
			if (listenerEliminar != null) {
				listenerEliminar.actionPerformed(new java.awt.event.ActionEvent(TarjetaDescuento.this,
						java.awt.event.ActionEvent.ACTION_PERFORMED, "ELIMINAR_DESCUENTO"));
			}
		});

		filaTop.add(lblNombre, BorderLayout.WEST);
		filaTop.add(btnEliminar, BorderLayout.EAST);

		JLabel lblDescripcion = new JLabel(descuento.getDescripcion());
		lblDescripcion.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblDescripcion.setForeground(new Color(200, 30, 30));

		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		JLabel lblFecha = new JLabel("Termina el: " + sdf.format(descuento.getFechaFin()));
		lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblFecha.setForeground(Color.GRAY);

		panel.add(filaTop);
		panel.add(Box.createVerticalStrut(3));
		panel.add(lblDescripcion);
		panel.add(Box.createVerticalStrut(3));
		panel.add(lblFecha);

		return panel;
	}

	private JPanel construirBotones() {
		JPanel panel = new JPanel(new GridLayout(1, 2, 6, 0));
		panel.setOpaque(false);
		panel.setPreferredSize(new Dimension(160, 0));

		JButton btnDetalles = new JButton("Detalles");
		btnDetalles.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnDetalles.setBackground(new Color(50, 50, 50));
		btnDetalles.setForeground(Color.WHITE);
		btnDetalles.setOpaque(true);
		btnDetalles.setBorderPainted(false);
		btnDetalles.setFocusPainted(false);
		btnDetalles.addActionListener(e -> mostrarDetalles());

		JButton btnExtender = new JButton("Extender");
		btnExtender.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnExtender.setBackground(new Color(34, 160, 70));
		btnExtender.setForeground(Color.WHITE);
		btnExtender.setOpaque(true);
		btnExtender.setBorderPainted(false);
		btnExtender.setFocusPainted(false);
		btnExtender.addActionListener(e -> mostrarDialogoExtender());

		panel.add(btnDetalles);
		panel.add(btnExtender);
		return panel;
	}

	/**
	 * Muestra un JOptionPane con los detalles completos del descuento.
	 */
	private void mostrarDetalles() {
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		StringBuilder sb = new StringBuilder();
		sb.append("Descripción: ").append(descuento.getDescripcion()).append("\n");
		sb.append("Inicio: ").append(sdf.format(descuento.getFechaInicio())).append("\n");
		sb.append("Fin: ").append(sdf.format(descuento.getFechaFin())).append("\n");
		sb.append("Productos: ");
		descuento.getProductos().forEach(p -> sb.append(p.getNombre()).append(", "));

		JOptionPane.showMessageDialog(this, sb.toString(), "Detalles del descuento", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Abre un dialogo para extender la fecha de fin del descuento un numero de
	 * dias.
	 */
	private void mostrarDialogoExtender() {
		String input = JOptionPane.showInputDialog(this, "¿Cuántos días quieres extender el descuento?",
				"Extender descuento", JOptionPane.QUESTION_MESSAGE);
		if (input == null || input.trim().isEmpty())
			return;

		int dias;
		try {
			dias = Integer.parseInt(input.trim());
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Introduce un número entero de días.", "Error",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (dias <= 0) {
			JOptionPane.showMessageDialog(this, "El número de días debe ser mayor que 0.", "Error",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		long msExtra = (long) dias * 24 * 60 * 60 * 1000;
		descuento.getFechaFin().setTime(descuento.getFechaFin().getTime() + msExtra);

		JOptionPane.showMessageDialog(this, "Descuento extendido " + dias + " días.", "Extendido",
				JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Registra el listener que sera notificado cuando se pulse el icono de
	 * eliminar. El actionCommand sera "ELIMINAR_DESCUENTO".
	 */
	public void setListenerEliminar(ActionListener listener) {
		this.listenerEliminar = listener;
	}

	/** @return el descuento asociado a esta tarjeta */
	public Descuento getDescuento() {
		return descuento;
	}
}
