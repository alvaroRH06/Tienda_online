package gestor;

import catalogos.CatalogoIntercambio;
import productos.ObjetoIntercambio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Panel del panel de control que permite al gestor consultar y modificar la
 * comision cobrada a los clientes por solicitar la tasacion de un objeto.
 *
 * La comision es un campo estatico de ObjetoIntercambio accesible mediante
 * getComisionActual() y setComisionActual(). Al ser estatico, cualquier
 * instancia existente en el catalogo sirve para modificarlo globalmente.
 */
public class PanelComisionValoracion extends JPanel {

	private static final long serialVersionUID = 1L;

	private JLabel lblValorActual;
	private JTextField campoNuevoValor;

	/**
	 * Construye el panel de configuracion de comision por valoracion.
	 */
	public PanelComisionValoracion() {
		this.setLayout(new BorderLayout(0, 10));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel lblTitulo = new JLabel("Comisión por valoración");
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

		// Fila 1: valor actual
		gbc.gridx = 0;
		gbc.gridy = 0;
		cuerpo.add(new JLabel("Comisión actual"), gbc);

		lblValorActual = new JLabel("—");
		lblValorActual.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblValorActual.setPreferredSize(new Dimension(70, 26));
		lblValorActual.setHorizontalAlignment(SwingConstants.CENTER);
		lblValorActual.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)), new EmptyBorder(2, 8, 2, 8)));
		gbc.gridx = 1;
		cuerpo.add(lblValorActual, gbc);

		gbc.gridx = 2;
		cuerpo.add(new JLabel("€"), gbc);

		// Fila 2: nueva comision + boton
		gbc.gridx = 0;
		gbc.gridy = 1;
		cuerpo.add(new JLabel("Nueva comisión"), gbc);

		campoNuevoValor = new JTextField();
		campoNuevoValor.setPreferredSize(new Dimension(70, 26));
		campoNuevoValor.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.gridx = 1;
		cuerpo.add(campoNuevoValor, gbc);

		gbc.gridx = 2;
		cuerpo.add(new JLabel("€"), gbc);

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

	/**
	 * Lee la comision actual de la primera instancia disponible en el catalogo. Si
	 * el catalogo esta vacio, muestra el valor por defecto (7.00).
	 */
	private void refrescarValorActual() {
		List<ObjetoIntercambio> objetos = CatalogoIntercambio.getInstancia().getProductos();
		float comision = objetos.isEmpty() ? 7f : objetos.get(0).getComisionActual();
		lblValorActual.setText(String.format("%.2f", comision));
	}

	/**
	 * Valida el campo, actualiza la comision en el campo estatico de
	 * ObjetoIntercambio y refresca la etiqueta. Acepta coma o punto como separador
	 * decimal.
	 */
	private void ejecutarActualizacion() {
		String texto = campoNuevoValor.getText().trim().replace(",", ".");

		if (texto.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Introduce un valor.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
			return;
		}

		float nuevaComision;
		try {
			nuevaComision = Float.parseFloat(texto);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "El valor debe ser un número (puede tener decimales).",
					"Formato incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (nuevaComision <= 0) {
			JOptionPane.showMessageDialog(this, "La comisión debe ser mayor que 0.", "Valor inválido",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		List<ObjetoIntercambio> objetos = CatalogoIntercambio.getInstancia().getProductos();
		if (objetos.isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"No hay objetos de intercambio en el sistema aún.\n"
							+ "La comisión se aplicará en cuanto se registre el primero.",
					"Sin objetos", JOptionPane.INFORMATION_MESSAGE);
			lblValorActual.setText(String.format("%.2f", nuevaComision));
			campoNuevoValor.setText("");
			return;
		}

		objetos.get(0).setComisionActual(nuevaComision);
		refrescarValorActual();
		campoNuevoValor.setText("");
		JOptionPane.showMessageDialog(this, String.format("Comisión actualizada a %.2f €.", nuevaComision),
				"Actualizado", JOptionPane.INFORMATION_MESSAGE);
	}
}
