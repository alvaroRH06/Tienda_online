package gestor;

import recomendaciones.GestorRecomendaciones;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel del panel de control que permite al gestor consultar y modificar el
 * numero maximo de recomendaciones que se muestran a cada cliente.
 *
 * Lee el valor actual mediante GestorRecomendaciones.getInstancia() y lo
 * actualiza llamando a cambiarNumRecomendaciones(int). El valor por defecto del
 * sistema es 7.
 */
public class PanelNumeroRecomendaciones extends JPanel {

	private static final long serialVersionUID = 1L;

	private JLabel lblValorActual;
	private JTextField campoNuevoValor;

	/**
	 * Construye el panel de configuracion del numero de recomendaciones.
	 */
	public PanelNumeroRecomendaciones() {
		this.setLayout(new BorderLayout(0, 10));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel lblTitulo = new JLabel("Número de recomendaciones");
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
		JLabel lblEtiquetaActual = new JLabel("Número de recomendaciones actual");
		lblEtiquetaActual.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cuerpo.add(lblEtiquetaActual, gbc);

		lblValorActual = new JLabel("—");
		lblValorActual.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblValorActual.setPreferredSize(new Dimension(70, 26));
		lblValorActual.setHorizontalAlignment(SwingConstants.CENTER);
		lblValorActual.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)), new EmptyBorder(2, 8, 2, 8)));
		gbc.gridx = 1;
		cuerpo.add(lblValorActual, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		JLabel lblEtiquetaNuevo = new JLabel("Nuevo número de recomendaciones");
		lblEtiquetaNuevo.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cuerpo.add(lblEtiquetaNuevo, gbc);

		campoNuevoValor = new JTextField();
		campoNuevoValor.setPreferredSize(new Dimension(70, 26));
		campoNuevoValor.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.gridx = 1;
		cuerpo.add(campoNuevoValor, gbc);

		JButton btnActualizar = new JButton("Actualizar");
		btnActualizar.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnActualizar.setBackground(new Color(80, 80, 80));
		btnActualizar.setForeground(Color.WHITE);
		btnActualizar.setOpaque(true);
		btnActualizar.setBorderPainted(false);
		btnActualizar.setFocusPainted(false);
		btnActualizar.addActionListener(e -> ejecutarActualizacion());
		gbc.gridx = 2;
		cuerpo.add(btnActualizar, gbc);

		gbc.gridx = 3;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		cuerpo.add(new JLabel(), gbc);

		return cuerpo;
	}

	private void refrescarValorActual() {
		lblValorActual.setText(String.valueOf(GestorRecomendaciones.getMaxRecomendaciones()));
	}

	private void ejecutarActualizacion() {
		String texto = campoNuevoValor.getText().trim();

		if (texto.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Introduce un valor.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int nuevoValor;
		try {
			nuevoValor = Integer.parseInt(texto);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "El valor debe ser un número entero.", "Formato incorrecto",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (nuevoValor <= 0) {
			JOptionPane.showMessageDialog(this, "El valor debe ser mayor que 0.", "Valor inválido",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		GestorRecomendaciones.getInstancia().cambiarNumRecomendaciones(nuevoValor);
		refrescarValorActual();
		campoNuevoValor.setText("");
		JOptionPane.showMessageDialog(this, "Número de recomendaciones actualizado a " + nuevoValor + ".",
				"Actualizado", JOptionPane.INFORMATION_MESSAGE);
	}
}
