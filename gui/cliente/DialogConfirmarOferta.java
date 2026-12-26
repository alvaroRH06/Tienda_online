package cliente;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Vista MVC del sub-diálogo de confirmación de oferta Aparece cuando el cliente
 * pulsa "Aceptar" en DialogVerOfertas. Recoge la fecha y hora propuestas para
 * realizar el intercambio físico. PROHIBIDO: no contiene lógica de negocio ni
 * ActionListeners propios.
 */
public class DialogConfirmarOferta extends JDialog {

	private static final long serialVersionUID = 1L;

	public static final String CMD_CONFIRMAR = "CONFIRMAR_ACEPTAR_OFERTA";
	public static final String CMD_CANCELAR = "CANCELAR_ACEPTAR_OFERTA";

	private static final Color COLOR_FONDO = new Color(0xF5F5F5);
	private static final Color COLOR_AZUL = new Color(0x3A7BD5);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);

	private JTextField txtFecha;
	private JTextField txtHora;
	private JButton btnConfirmar;
	private JButton btnCancelar;

	/**
	 * @param parent         diálogo padre (DialogVerOfertas)
	 * @param nombreProducto nombre del producto sobre el que se acepta la oferta
	 */
	public DialogConfirmarOferta(Dialog parent, String nombreProducto) {
		super(parent, true); // modal sobre el DialogVerOfertas
		setTitle("Confirmar aceptación");
		setUndecorated(true);
		setSize(430, 310);
		setLocationRelativeTo(parent);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(Color.WHITE);
		root.setBorder(new LineBorder(COLOR_BORDE, 1));
		root.add(crearContenido(nombreProducto), BorderLayout.CENTER);

		setContentPane(root);
	}

	private JPanel crearContenido(String nombreProducto) {
		JPanel p = new JPanel(new GridBagLayout());
		p.setBackground(COLOR_FONDO);
		p.setBorder(new EmptyBorder(20, 25, 20, 25));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;
		gbc.gridwidth = 2;

		String htmlTexto = "<html>" + "¿Estás seguro que deseas aceptar la oferta del producto <b>\"" + nombreProducto
				+ "\"</b>?<br><br>" + "En caso de aceptarla, introduce la fecha y hora a la que deseas "
				+ "realizar el intercambio." + "</html>";
		JLabel lblTexto = new JLabel(htmlTexto);
		lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 18, 0);
		p.add(lblTexto, gbc);

		gbc.gridwidth = 1;
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 6, 8);
		p.add(etiqueta("Fecha (XX/XX/XXXX)"), gbc);

		gbc.gridx = 1;
		gbc.insets = new Insets(0, 0, 6, 0);
		p.add(etiqueta("Hora (XX:XX)"), gbc);

		txtFecha = crearCampo("XX/XX/XXXX");
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 20, 8);
		p.add(txtFecha, gbc);

		txtHora = crearCampo("XX:XX");
		gbc.gridx = 1;
		gbc.insets = new Insets(0, 0, 20, 0);
		p.add(txtHora, gbc);

		btnCancelar = new JButton("Cancelar");
		btnCancelar.setActionCommand(CMD_CANCELAR);
		estilizarBoton(btnCancelar, new Color(0xDDDDDD), Color.BLACK);

		btnConfirmar = new JButton("Confirmar");
		btnConfirmar.setActionCommand(CMD_CONFIRMAR);
		estilizarBoton(btnConfirmar, COLOR_AZUL, Color.WHITE);

		JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
		panelBotones.setOpaque(false);
		panelBotones.add(btnCancelar);
		panelBotones.add(btnConfirmar);

		gbc.gridx = 0;
		gbc.gridwidth = 2;
		gbc.gridy = 3;
		gbc.insets = new Insets(0, 0, 0, 0);
		p.add(panelBotones, gbc);

		return p;
	}

	private JLabel etiqueta(String texto) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 12));
		return l;
	}

	private JTextField crearCampo(String placeholder) {
		JTextField tf = new JTextField(placeholder);
		tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
		tf.setForeground(new Color(0x9C9C9C));
		tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(6, 8, 6, 8)));
		tf.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				if (tf.getText().equals(placeholder)) {
					tf.setText("");
					tf.setForeground(Color.BLACK);
				}
			}

			public void focusLost(FocusEvent e) {
				if (tf.getText().isEmpty()) {
					tf.setText(placeholder);
					tf.setForeground(new Color(0x9C9C9C));
				}
			}
		});
		return tf;
	}

	private void estilizarBoton(JButton b, Color fondo, Color letra) {
		b.setBackground(fondo);
		b.setForeground(letra);
		b.setFont(new Font("SansSerif", Font.BOLD, 13));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(9, 16, 9, 16));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	public String getFecha() {
		return txtFecha.getText().trim();
	}

	public String getHora() {
		return txtHora.getText().trim();
	}

	/**
	 * Enlaza el controlador con los dos botones.
	 */
	public void setControlador(ActionListener c) {
		btnCancelar.addActionListener(c);
		btnConfirmar.addActionListener(c);
	}
}
