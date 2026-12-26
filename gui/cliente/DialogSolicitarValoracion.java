package cliente;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Diálogo simplificado para solicitar la tasación de un objeto. Solo pide el
 * número de tarjeta (sin CVV ni caducidad).
 */
public class DialogSolicitarValoracion extends JDialog {

	private static final long serialVersionUID = 1L;

	public static final String CMD_PROCEDER_PAGO = "PROCEDER_PAGO_VALORACION";
	public static final String CMD_CERRAR = "CERRAR_VALORACION";

	private static final Color COLOR_FONDO = new Color(0xF5F5F5);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);
	private static final Color COLOR_VERDE = new Color(0x33AA33);

	private JTextField txtNumeroTarjeta;
	private JButton btnProceder;
	private JButton btnCerrar;

	public DialogSolicitarValoracion(Window parent, String nombreProducto, float costoTasacion) {
		super(parent, ModalityType.APPLICATION_MODAL);
		setUndecorated(true);
		setSize(460, 260);
		setLocationRelativeTo(parent);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(Color.WHITE);
		root.setBorder(new LineBorder(COLOR_VERDE, 2));

		root.add(crearCabecera(nombreProducto), BorderLayout.NORTH);
		root.add(crearFormulario(costoTasacion), BorderLayout.CENTER);

		setContentPane(root);
	}

	private JPanel crearCabecera(String nombreProducto) {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(14, 18, 10, 14));

		String titulo = "Solicitar Valoración — "
				+ (nombreProducto.length() > 30 ? nombreProducto.substring(0, 30) + "…" : nombreProducto);
		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

		btnCerrar = new JButton("✕");
		btnCerrar.setActionCommand(CMD_CERRAR);
		btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnCerrar.setBackground(new Color(0xDDDDDD));
		btnCerrar.setFocusPainted(false);
		btnCerrar.setBorderPainted(false);
		btnCerrar.setOpaque(true);
		btnCerrar.setPreferredSize(new Dimension(30, 30));
		btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCerrar.addActionListener(e -> dispose());

		p.add(lblTitulo, BorderLayout.CENTER);
		p.add(btnCerrar, BorderLayout.EAST);

		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(Color.WHITE);
		wrapper.add(p, BorderLayout.CENTER);
		wrapper.add(new JSeparator(), BorderLayout.SOUTH);
		return wrapper;
	}

	private JPanel crearFormulario(float costoTasacion) {
		JPanel p = new JPanel(new GridBagLayout());
		p.setBackground(COLOR_FONDO);
		p.setBorder(new EmptyBorder(20, 25, 20, 25));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblInfo = new JLabel("<html>Para solicitar la valoración introduce el número de tarjeta.<br>"
				+ "El coste de tasación es de <b>" + String.format("%.0f€", costoTasacion) + "</b>." + "</html>");
		lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 14, 0);
		p.add(lblInfo, gbc);

		JLabel lblNum = new JLabel("Número de tarjeta");
		lblNum.setFont(new Font("SansSerif", Font.PLAIN, 13));
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 5, 0);
		p.add(lblNum, gbc);

		txtNumeroTarjeta = new JTextField("XXXX XXXX XXXX XXXX");
		txtNumeroTarjeta.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtNumeroTarjeta.setForeground(new Color(0x9C9C9C));
		txtNumeroTarjeta.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(7, 10, 7, 10)));
		txtNumeroTarjeta.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				if (txtNumeroTarjeta.getText().equals("XXXX XXXX XXXX XXXX")) {
					txtNumeroTarjeta.setText("");
					txtNumeroTarjeta.setForeground(Color.BLACK);
				}
			}

			public void focusLost(FocusEvent e) {
				if (txtNumeroTarjeta.getText().isEmpty()) {
					txtNumeroTarjeta.setText("XXXX XXXX XXXX XXXX");
					txtNumeroTarjeta.setForeground(new Color(0x9C9C9C));
				}
			}
		});
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 20, 0);
		p.add(txtNumeroTarjeta, gbc);

		btnProceder = new JButton(String.format("Confirmar solicitud (%.0f€)", costoTasacion));
		btnProceder.setActionCommand(CMD_PROCEDER_PAGO);
		btnProceder.setBackground(COLOR_OSCURO);
		btnProceder.setForeground(Color.WHITE);
		btnProceder.setFont(new Font("SansSerif", Font.BOLD, 14));
		btnProceder.setFocusPainted(false);
		btnProceder.setOpaque(true);
		btnProceder.setBorderPainted(false);
		btnProceder.setBorder(new EmptyBorder(12, 16, 12, 16));
		btnProceder.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		gbc.gridy = 3;
		gbc.insets = new Insets(0, 0, 0, 0);
		p.add(btnProceder, gbc);

		return p;
	}

	public void preRellenarTarjeta(String numero) {
		if (numero != null && !numero.isEmpty()) {
			txtNumeroTarjeta.setText(numero);
			txtNumeroTarjeta.setForeground(Color.BLACK);
		}
	}

	public String getNumeroTarjeta() {
		String t = txtNumeroTarjeta.getText().trim();
		return t.equals("XXXX XXXX XXXX XXXX") ? "" : t;
	}

	public void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Error de pago", JOptionPane.ERROR_MESSAGE);
	}

	public void setControlador(ActionListener c) {
		btnProceder.addActionListener(c);
	}
}
