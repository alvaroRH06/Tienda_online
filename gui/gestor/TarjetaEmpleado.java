package gestor;

import util.FotoUtil;
import enums.TipoEmpleado;
import usuarios.Empleado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente visual que representa a un empleado en el panel de gestion.
 * Muestra el avatar, usuario, DNI y roles actuales del empleado, junto a los
 * botones "Actualizar Información" y "Dar de Baja".
 *
 * Al pulsar "Actualizar Información" se abre un dialogo que permite cambiar la
 * contraseña y/o los roles del empleado. Al pulsar "Dar de Baja" se pide
 * confirmacion y se notifica al panel padre mediante el actionCommand
 * "BAJA_EMPLEADO" para que refresque la lista.
 */
public class TarjetaEmpleado extends JPanel {

	private static final long serialVersionUID = 1L;

	private Empleado empleado;

	/** Listener externo al que notificar cuando se da de baja al empleado */
	private ActionListener listenerBaja;

	/**
	 * Construye la tarjeta visual para el empleado dado.
	 *
	 * @param empleado el empleado a representar
	 */
	public TarjetaEmpleado(Empleado empleado) {
		this.empleado = empleado;

		this.setLayout(new BorderLayout(10, 0));
		this.setBackground(Color.WHITE);
		this.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)),
				new EmptyBorder(10, 10, 10, 10)));
		this.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
		this.setAlignmentX(Component.LEFT_ALIGNMENT);

		this.add(construirAvatar(), BorderLayout.WEST);
		this.add(construirInfo(), BorderLayout.CENTER);
		this.add(construirBotones(), BorderLayout.EAST);
	}

	private JLabel construirAvatar() {
		JLabel avatar = new JLabel();
		avatar.setHorizontalAlignment(SwingConstants.CENTER);
		ImageIcon icon = FotoUtil.cargar(empleado.getFoto(), 60, 60);
		if (icon != null) {
			avatar.setIcon(icon);
		} else {
			avatar.setText("👤");
			avatar.setFont(new Font("SansSerif", Font.PLAIN, 36));
			avatar.setForeground(new Color(140, 140, 140));
		}
		avatar.setPreferredSize(new Dimension(70, 70));
		avatar.setBackground(new Color(220, 220, 220));
		avatar.setOpaque(true);
		avatar.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		return avatar;
	}

	/**
	 * Construye el panel central con usuario, DNI y roles del empleado.
	 */
	private JPanel construirInfo() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);

		JLabel lblUsuario = new JLabel(empleado.getUsuario());
		lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 13));

		JLabel lblDNI = new JLabel("DNI: " + empleado.getDNI());
		lblDNI.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblDNI.setForeground(new Color(80, 80, 80));

		JLabel lblRoles = new JLabel("Roles: " + formatearRoles());
		lblRoles.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblRoles.setForeground(new Color(80, 80, 80));

		panel.add(lblUsuario);
		panel.add(Box.createVerticalStrut(4));
		panel.add(lblDNI);
		panel.add(Box.createVerticalStrut(4));
		panel.add(lblRoles);

		return panel;
	}

	/**
	 * Construye el panel de botones: "Actualizar Información" y "Dar de Baja".
	 */
	private JPanel construirBotones() {
		JPanel panel = new JPanel(new GridLayout(2, 1, 0, 8));
		panel.setOpaque(false);
		panel.setPreferredSize(new Dimension(180, 0));

		JButton btnActualizar = new JButton("Actualizar Información");
		btnActualizar.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnActualizar.setFocusPainted(false);
		btnActualizar.addActionListener(e -> abrirDialogoActualizacion());

		JButton btnBaja = new JButton("Dar de Baja");
		btnBaja.setFont(new Font("SansSerif", Font.BOLD, 11));
		btnBaja.setBackground(new Color(200, 40, 40));
		btnBaja.setForeground(Color.WHITE);
		btnBaja.setOpaque(true);
		btnBaja.setBorderPainted(false);
		btnBaja.setFocusPainted(false);
		btnBaja.addActionListener(e -> ejecutarBaja());

		panel.add(btnActualizar);
		panel.add(btnBaja);

		return panel;
	}

	/**
	 * Abre un JDialog modal con campos para cambiar la contraseña y los roles del
	 * empleado. Si el gestor deja la contraseña vacia, no se cambia. Los roles se
	 * actualizan siempre con la seleccion del dialogo.
	 */
	private void abrirDialogoActualizacion() {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this),
				"Actualizar empleado: " + empleado.getUsuario(), java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(380, 320);
		dialogo.setLocationRelativeTo(this);
		dialogo.setLayout(new BorderLayout(10, 10));

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBorder(new EmptyBorder(15, 15, 5, 15));

		// Foto del empleado
		final String[] nuevaRutaFoto = { empleado.getFoto() };
		JPanel panelFotoEmpl = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		panelFotoEmpl.setOpaque(false);
		panelFotoEmpl.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel miniAvatar = new JLabel();
		miniAvatar.setPreferredSize(new Dimension(50, 50));
		miniAvatar.setBackground(new Color(220, 220, 220));
		miniAvatar.setOpaque(true);
		miniAvatar.setHorizontalAlignment(SwingConstants.CENTER);
		miniAvatar.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		Runnable actualizarMini = () -> {
			ImageIcon ic = FotoUtil.cargar(nuevaRutaFoto[0], 50, 50);
			if (ic != null) {
				miniAvatar.setIcon(ic);
				miniAvatar.setText(null);
			} else {
				miniAvatar.setIcon(null);
				miniAvatar.setText("👤");
			}
		};
		actualizarMini.run();
		JButton btnFoto = new JButton("Cambiar foto");
		JButton btnQFoto = new JButton("Quitar");
		btnFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnQFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnFoto.setFocusPainted(false);
		btnQFoto.setFocusPainted(false);
		btnFoto.addActionListener(e -> {
			String r = FotoUtil.seleccionar(dialogo);
			if (r != null) {
				nuevaRutaFoto[0] = r;
				actualizarMini.run();
			}
		});
		btnQFoto.addActionListener(e -> {
			nuevaRutaFoto[0] = "";
			actualizarMini.run();
		});
		panelFotoEmpl.add(miniAvatar);
		panelFotoEmpl.add(btnFoto);
		panelFotoEmpl.add(btnQFoto);

		JLabel lblPass = new JLabel("Nueva contraseña (dejar vacío para no cambiar):");
		lblPass.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPasswordField campoPass = new JPasswordField();
		campoPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		campoPass.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblRoles = new JLabel("Permisos:");
		lblRoles.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblRoles.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel panelChecks = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		panelChecks.setOpaque(false);
		panelChecks.setAlignmentX(Component.LEFT_ALIGNMENT);

		JCheckBox chkVentas = new JCheckBox("Ventas");
		JCheckBox chkValoracion = new JCheckBox("Valoración");
		JCheckBox chkPedidos = new JCheckBox("Pedidos");

		chkVentas.setSelected(empleado.getRoles().contains(TipoEmpleado.Ventas));
		chkValoracion.setSelected(empleado.getRoles().contains(TipoEmpleado.Valoracion));
		chkPedidos.setSelected(empleado.getRoles().contains(TipoEmpleado.Pedidos));

		panelChecks.add(chkVentas);
		panelChecks.add(chkValoracion);
		panelChecks.add(chkPedidos);

		contenido.add(panelFotoEmpl);
		contenido.add(Box.createVerticalStrut(10));
		contenido.add(lblPass);
		contenido.add(Box.createVerticalStrut(4));
		contenido.add(campoPass);
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(lblRoles);
		contenido.add(Box.createVerticalStrut(4));
		contenido.add(panelChecks);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnCancelar = new JButton("Cancelar");
		JButton btnConfirmar = new JButton("Confirmar");
		btnConfirmar.setBackground(new Color(34, 160, 70));
		btnConfirmar.setForeground(Color.WHITE);
		btnConfirmar.setOpaque(true);
		btnConfirmar.setBorderPainted(false);

		btnCancelar.addActionListener(e -> dialogo.dispose());

		btnConfirmar.addActionListener(e -> {
			List<TipoEmpleado> nuevosRoles = new ArrayList<>();
			if (chkVentas.isSelected())
				nuevosRoles.add(TipoEmpleado.Ventas);
			if (chkValoracion.isSelected())
				nuevosRoles.add(TipoEmpleado.Valoracion);
			if (chkPedidos.isSelected())
				nuevosRoles.add(TipoEmpleado.Pedidos);

			if (nuevosRoles.isEmpty()) {
				JOptionPane.showMessageDialog(dialogo, "Debes seleccionar al menos un permiso.", "Sin permisos",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			String nuevaPass = new String(campoPass.getPassword()).trim();
			if (!nuevaPass.isEmpty()) {
				usuarios.Gestor gestor = obtenerGestor();
				if (gestor != null) {
					gestor.cambiarContraseñaEmpl(empleado, nuevaPass);
				}
			}

			empleado.setRoles(nuevosRoles);
			empleado.setFoto(nuevaRutaFoto[0]);

			dialogo.dispose();
			
			if (listenerBaja != null) {
				listenerBaja.actionPerformed(new java.awt.event.ActionEvent(this,
						java.awt.event.ActionEvent.ACTION_PERFORMED, "ACTUALIZAR_EMPLEADO"));
			}

			JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(TarjetaEmpleado.this),
					"Empleado \"" + empleado.getUsuario() + "\" actualizado correctamente.", "Actualización completada",
					JOptionPane.INFORMATION_MESSAGE);
		});

		panelBotones.add(btnCancelar);
		panelBotones.add(btnConfirmar);

		dialogo.add(contenido, BorderLayout.CENTER);
		dialogo.add(panelBotones, BorderLayout.SOUTH);
		dialogo.setVisible(true);
	}

	/**
	 * Pide confirmacion y elimina el empleado del sistema. Si el usuario confirma,
	 * notifica al panel padre mediante el listenerBaja con actionCommand
	 * "BAJA_EMPLEADO" para que refresque la lista.
	 */
	private void ejecutarBaja() {
		int confirm = JOptionPane.showConfirmDialog(this,
				"¿Seguro que quieres dar de baja al empleado \"" + empleado.getUsuario() + "\"?", "Confirmar baja",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (confirm != JOptionPane.YES_OPTION)
			return;

		sistema.Sistema.getInstancia().eliminarEmpleado(empleado);

		if (listenerBaja != null) {
			listenerBaja.actionPerformed(
					new java.awt.event.ActionEvent(this, java.awt.event.ActionEvent.ACTION_PERFORMED, "BAJA_EMPLEADO"));
		}
	}

	/**
	 * Formatea la lista de roles del empleado como cadena legible.
	 */
	private String formatearRoles() {
		if (empleado.getRoles() == null || empleado.getRoles().isEmpty()) {
			return "Sin roles";
		}
		StringBuilder sb = new StringBuilder();
		for (TipoEmpleado rol : empleado.getRoles()) {
			if (sb.length() > 0)
				sb.append(", ");
			sb.append(rol.name());
		}
		return sb.toString();
	}

	/**
	 * Obtiene el Gestor del sistema buscando en la lista de usuarios. Necesario
	 * para llamar a cambiarContraseñaEmpl.
	 *
	 * @return el Gestor si existe, null si no
	 */
	private usuarios.Gestor obtenerGestor() {
		for (usuarios.Usuario u : sistema.Sistema.getInstancia().getUsuarios()) {
			if (u instanceof usuarios.Gestor) {
				return (usuarios.Gestor) u;
			}
		}
		return null;
	}

	/**
	 * Registra el listener que sera notificado cuando se dé de baja a este
	 * empleado. El panel padre debe usarlo para refrescar la lista de tarjetas.
	 *
	 * @param listener el ActionListener que recibira el evento "BAJA_EMPLEADO"
	 */
	public void setListenerBaja(ActionListener listener) {
		this.listenerBaja = listener;
	}

	/** @return el empleado asociado a esta tarjeta */
	public Empleado getEmpleado() {
		return empleado;
	}
}
