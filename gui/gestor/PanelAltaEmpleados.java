package gestor;

import enums.TipoEmpleado;
import sistema.Sistema;
import usuarios.Empleado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel del panel de control que permite al gestor dar de alta un nuevo
 * empleado.
 *
 * Campos del formulario (los unicos que existen en la clase Empleado): -
 * Usuario (nombre de usuario) - Contraseña - DNI - Permisos: uno o mas roles de
 * TipoEmpleado (Ventas, Valoracion, Pedidos) seleccionados mediante checkboxes
 *
 * Al pulsar "Guardar Perfil" se validan los campos, se llama a
 * Sistema.darDeAltaEmpleado() con el primer rol seleccionado y si hay mas
 * roles, se llama a modificarPermisos() con la lista completa.
 */
public class PanelAltaEmpleados extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTextField campoUsuario;
	private JPasswordField campoContrasena;
	private JTextField campoDNI;
	private JCheckBox chkVentas;
	private JCheckBox chkValoracion;
	private JCheckBox chkPedidos;
	private JButton btnGuardar;

	/**
	 * Construye el panel de alta de empleados.
	 */
	public PanelAltaEmpleados() {
		this.setLayout(new BorderLayout(0, 15));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel titulo = new JLabel("Alta de empleado");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		titulo.setBorder(new EmptyBorder(0, 0, 5, 0));
		this.add(titulo, BorderLayout.NORTH);
		JPanel cuerpo = new JPanel(new BorderLayout(15, 0));
		cuerpo.setOpaque(false);
		cuerpo.add(construirAvatar(), BorderLayout.WEST);
		cuerpo.add(construirFormulario(), BorderLayout.CENTER);
		this.add(cuerpo, BorderLayout.CENTER);
		btnGuardar = new JButton("Guardar Perfil");
		btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnGuardar.setBackground(new Color(34, 160, 70));
		btnGuardar.setForeground(Color.WHITE);
		btnGuardar.setOpaque(true);
		btnGuardar.setBorderPainted(false);
		btnGuardar.setFocusPainted(false);
		btnGuardar.setPreferredSize(new Dimension(0, 38));
		btnGuardar.setActionCommand("GUARDAR_EMPLEADO");
		this.add(btnGuardar, BorderLayout.SOUTH);
	}

	/**
	 * Construye el panel izquierdo con el icono de avatar de empleado.
	 */
	private JPanel construirAvatar() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setPreferredSize(new Dimension(150, 0));
		panel.setBackground(new Color(235, 235, 235));
		panel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

		JLabel lblAvatar = new JLabel("👤", SwingConstants.CENTER);
		lblAvatar.setFont(new Font("SansSerif", Font.PLAIN, 56));
		lblAvatar.setForeground(new Color(140, 140, 140));
		panel.add(lblAvatar, BorderLayout.CENTER);

		return panel;
	}

	/**
	 * Construye el formulario derecho con los campos de datos y los checkboxes de
	 * permisos.
	 */
	private JPanel construirFormulario() {
		JPanel formulario = new JPanel();
		formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
		formulario.setOpaque(false);

		campoUsuario = crearCampo("Usuario");
		campoContrasena = new JPasswordField();
		estilizarCampo(campoContrasena, "Contraseña");
		campoDNI = crearCampo("DNI");

		formulario.add(campoUsuario);
		formulario.add(Box.createVerticalStrut(8));
		formulario.add(campoContrasena);
		formulario.add(Box.createVerticalStrut(8));
		formulario.add(campoDNI);
		formulario.add(Box.createVerticalStrut(15));
		formulario.add(construirPanelPermisos());

		return formulario;
	}

	/**
	 * Construye el panel de seleccion de permisos con un checkbox por cada
	 * TipoEmpleado.
	 */
	private JPanel construirPanelPermisos() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Permisos (selecciona uno o más)"));
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

		chkVentas = new JCheckBox("Ventas");
		chkValoracion = new JCheckBox("Valoración");
		chkPedidos = new JCheckBox("Pedidos");

		chkVentas.setOpaque(false);
		chkValoracion.setOpaque(false);
		chkPedidos.setOpaque(false);

		chkVentas.setFont(new Font("SansSerif", Font.PLAIN, 12));
		chkValoracion.setFont(new Font("SansSerif", Font.PLAIN, 12));
		chkPedidos.setFont(new Font("SansSerif", Font.PLAIN, 12));

		panel.add(chkVentas);
		panel.add(chkValoracion);
		panel.add(chkPedidos);

		return panel;
	}

	/**
	 * Crea un JTextField con placeholder en gris.
	 */
	private JTextField crearCampo(String placeholder) {
		JTextField campo = new JTextField();
		estilizarCampo(campo, placeholder);
		return campo;
	}

	/**
	 * Aplica el estilo y comportamiento de placeholder a cualquier JTextField o
	 * JPasswordField.
	 */
	private void estilizarCampo(JTextField campo, String placeholder) {
		campo.setText(placeholder);
		campo.setForeground(Color.GRAY);
		campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		campo.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (campo.getForeground().equals(Color.GRAY)) {
					campo.setText("");
					campo.setForeground(Color.BLACK);
					// Para el campo de contraseña, restaurar el echo char
					if (campo instanceof JPasswordField) {
						((JPasswordField) campo).setEchoChar('•');
					}
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (campo.getText().isEmpty()) {
					campo.setText(placeholder);
					campo.setForeground(Color.GRAY);
					if (campo instanceof JPasswordField) {
						((JPasswordField) campo).setEchoChar((char) 0);
					}
				}
			}
		});
		if (campo instanceof JPasswordField) {
			((JPasswordField) campo).setEchoChar((char) 0);
		}
	}

	/**
	 * Valida el formulario y da de alta el empleado en el sistema si todo es
	 * correcto.
	 *
	 * Estrategia con los roles: - Sistema.darDeAltaEmpleado() acepta un solo
	 * TipoEmpleado inicial. - Si hay mas de un rol seleccionado, se llama a
	 * modificarPermisos() con la lista completa una vez creado el empleado.
	 *
	 * Muestra un JOptionPane informando del resultado.
	 */
	public void ejecutarAlta() {
		String usuario = getUsuario();
		String contrasena = getContrasena();
		String dni = getDNI();
		List<TipoEmpleado> roles = getRolesSeleccionados();

		if (usuario.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El campo Usuario es obligatorio.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (contrasena.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El campo Contraseña es obligatorio.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (dni.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El campo DNI es obligatorio.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (roles.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Debes seleccionar al menos un permiso.", "Sin permisos",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Empleado nuevo = Sistema.getInstancia().darDeAltaEmpleado(usuario, contrasena, dni, roles.get(0));

		if (nuevo == null) {
			JOptionPane.showMessageDialog(this, "Ya existe un usuario con ese nombre de usuario.", "Usuario duplicado",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (roles.size() > 1) {
			nuevo.modificarPermisos(nuevo, roles);
		}

		JOptionPane.showMessageDialog(this,
				"Empleado \"" + usuario + "\" dado de alta correctamente con roles: " + roles, "Alta completada",
				JOptionPane.INFORMATION_MESSAGE);

		limpiarFormulario();
	}

	/**
	 * Limpia todos los campos del formulario, volviendo al estado inicial.
	 */
	public void limpiarFormulario() {
		campoUsuario.setText("Usuario");
		campoUsuario.setForeground(Color.GRAY);

		campoContrasena.setText("Contraseña");
		campoContrasena.setForeground(Color.GRAY);
		campoContrasena.setEchoChar((char) 0);

		campoDNI.setText("DNI");
		campoDNI.setForeground(Color.GRAY);

		chkVentas.setSelected(false);
		chkValoracion.setSelected(false);
		chkPedidos.setSelected(false);
	}

	/** @return el usuario introducido, o cadena vacia si es el placeholder */
	public String getUsuario() {
		return campoUsuario.getForeground().equals(Color.GRAY) ? "" : campoUsuario.getText().trim();
	}

	/** @return la contraseña introducida, o cadena vacia si es el placeholder */
	public String getContrasena() {
		if (campoContrasena.getForeground().equals(Color.GRAY))
			return "";
		return new String(campoContrasena.getPassword()).trim();
	}

	/** @return el DNI introducido, o cadena vacia si es el placeholder */
	public String getDNI() {
		return campoDNI.getForeground().equals(Color.GRAY) ? "" : campoDNI.getText().trim();
	}

	/**
	 * @return lista con los TipoEmpleado seleccionados mediante checkboxes, en el
	 *         orden Ventas → Valoracion → Pedidos
	 */
	public List<TipoEmpleado> getRolesSeleccionados() {
		List<TipoEmpleado> roles = new ArrayList<>();
		if (chkVentas.isSelected())
			roles.add(TipoEmpleado.Ventas);
		if (chkValoracion.isSelected())
			roles.add(TipoEmpleado.Valoracion);
		if (chkPedidos.isSelected())
			roles.add(TipoEmpleado.Pedidos);
		return roles;
	}

	/**
	 * Registra el controlador en el boton "Guardar Perfil". La accion enviada es
	 * "GUARDAR_EMPLEADO".
	 *
	 * @param controlador el ActionListener que gestionara el alta
	 */
	public void setControlador(ActionListener controlador) {
		btnGuardar.addActionListener(controlador);
	}
}
