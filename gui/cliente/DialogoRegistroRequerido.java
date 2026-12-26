package cliente;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Diálogo que aparece cuando un invitado intenta realizar una acción que
 * requiere estar registrado (añadir al carrito, acceder a intercambios, etc.).
 */
class DialogoRegistroRequerido extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color C_BG = Color.WHITE;
	private static final Color C_VERDE = new Color(0x2E7D32);
	private static final Color C_TEXTO = new Color(0x2B2B2B);
	private static final Color C_MUTED = new Color(0x666666);

	DialogoRegistroRequerido(Window owner, Runnable irALogin) {
		super(owner, "Acceso restringido", ModalityType.APPLICATION_MODAL);
		setLayout(new BorderLayout());
		setBackground(C_BG);
		setResizable(false);

		add(crearCuerpo(irALogin), BorderLayout.CENTER);

		pack();
		setMinimumSize(new Dimension(420, 220));
		setLocationRelativeTo(owner);
	}

	private JPanel crearCuerpo(Runnable irALogin) {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(C_BG);

		JButton btnX = new JButton("✕");
		btnX.setFont(new Font("SansSerif", Font.BOLD, 14));
		btnX.setContentAreaFilled(false);
		btnX.setBorderPainted(false);
		btnX.setFocusPainted(false);
		btnX.setForeground(new Color(0x888888));
		btnX.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnX.addActionListener(e -> dispose());
		JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
		topBar.setBackground(C_BG);
		topBar.add(btnX);
		p.add(topBar, BorderLayout.NORTH);

		JPanel centro = new JPanel();
		centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
		centro.setBackground(C_BG);
		centro.setBorder(new EmptyBorder(0, 36, 28, 36));

		JLabel lblTexto = new JLabel(
				"<html><div style='text-align:center;'>" + "Inicia sesión en tu cuenta para comprar productos<br>"
						+ "y para acceder a la plataforma de intercambios." + "</div></html>",
				SwingConstants.CENTER);
		lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 14));
		lblTexto.setForeground(C_TEXTO);
		lblTexto.setAlignmentX(CENTER_ALIGNMENT);

		JButton btnLogin = new JButton("Iniciar sesión");
		btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnLogin.setBackground(C_VERDE);
		btnLogin.setForeground(Color.WHITE);
		btnLogin.setOpaque(true);
		btnLogin.setBorderPainted(false);
		btnLogin.setFocusPainted(false);
		btnLogin.setPreferredSize(new Dimension(320, 44));
		btnLogin.setMaximumSize(new Dimension(320, 44));
		btnLogin.setAlignmentX(CENTER_ALIGNMENT);
		btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnLogin.addActionListener(e -> {
			dispose();
			if (irALogin != null)
				irALogin.run();
		});

		JLabel lblInvitado = new JLabel("Seguir explorando el catálogo");
		lblInvitado.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblInvitado.setForeground(C_MUTED);
		lblInvitado.setAlignmentX(CENTER_ALIGNMENT);
		lblInvitado.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		lblInvitado.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent e) {
				dispose();
			}
		});

		centro.add(lblTexto);
		centro.add(Box.createVerticalStrut(24));
		centro.add(btnLogin);
		centro.add(Box.createVerticalStrut(12));
		centro.add(lblInvitado);

		p.add(centro, BorderLayout.CENTER);
		return p;
	}
}
