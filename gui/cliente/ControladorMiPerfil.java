package cliente;

import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

import productos.Categoria;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC de PanelMiPerfil. Gestiona la navegación entre secciones y
 * las acciones de cada formulario.
 */
public class ControladorMiPerfil implements ActionListener {

	private final PanelMiPerfil vista;
	private final Sistema sistema;
	private final Cliente clienteActivo;

	/**
	 * @param vista         panel de perfil ya construido
	 * @param sistema       instancia singleton de Sistema
	 * @param clienteActivo cliente cuyo perfil se muestra
	 */
	public ControladorMiPerfil(PanelMiPerfil vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
		cargarDatosUsuario();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		switch (e.getActionCommand()) {
		case PanelMiPerfil.CMD_NAV_SEGURIDAD:
			vista.seleccionarSeccion(PanelMiPerfil.CARD_SEGURIDAD);
			break;
		case PanelMiPerfil.CMD_NAV_INFO_CUENTA:
			vista.seleccionarSeccion(PanelMiPerfil.CARD_INFO_CUENTA);
			break;
		case PanelMiPerfil.CMD_NAV_PERSONALIZACION:
			vista.seleccionarSeccion(PanelMiPerfil.CARD_PERSONALIZACION);
			break;
		case PanelMiPerfil.CMD_NAV_TARJETA:
			vista.seleccionarSeccion(PanelMiPerfil.CARD_TARJETA);
			break;
		case PanelMiPerfil.CMD_CAMBIAR_CONTRASENA:
			onCambiarContrasena();
			break;
		case PanelMiPerfil.CMD_GUARDAR_INTERESES:
			onGuardarIntereses();
			break;
		case PanelMiPerfil.CMD_GUARDAR_TARJETA:
			onGuardarTarjeta();
			break;
		default:
			break;
		}
	}

	private void cargarDatosUsuario() {
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		vista.setFechaCreacion(
				clienteActivo.getFechaCreacion() != null ? sdf.format(clienteActivo.getFechaCreacion()) : "—");
		vista.setNombreUsuario(clienteActivo.getUsuario());
		vista.setDNI(clienteActivo.getDNI());
		vista.setTarjetaActual(mascararTarjeta(clienteActivo.getNumeroTarjeta()));

		List<String> nombresCats = sistema.getCategorias().stream().map(Categoria::getNombre)
				.collect(Collectors.toList());
		vista.rellenarCategorias(nombresCats);
	}

	private void onCambiarContrasena() {
		String actual = vista.getContrasenaActual();
		String nueva = vista.getNuevaContrasena();
		String confirmar = vista.getConfirmarContrasena();

		if (actual.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
			JOptionPane.showMessageDialog(vista, "Por favor, rellena todos los campos.", "Campos vacíos",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!nueva.equals(confirmar)) {
			JOptionPane.showMessageDialog(vista, "La nueva contraseña y su confirmación no coinciden.",
					"Error de confirmación", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (nueva.length() < 6) {
			JOptionPane.showMessageDialog(vista, "La nueva contraseña debe tener al menos 6 caracteres.",
					"Contraseña demasiado corta", JOptionPane.WARNING_MESSAGE);
			return;
		}

		boolean exito = clienteActivo.cambiarContraseña(actual, nueva);
		if (exito) {
			JOptionPane.showMessageDialog(vista, "Contraseña cambiada correctamente.", "Éxito",
					JOptionPane.INFORMATION_MESSAGE);
			vista.limpiarCamposContrasena();
		} else {
			JOptionPane.showMessageDialog(vista, "La contraseña actual introducida es incorrecta.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void onGuardarTarjeta() {
		String nueva = vista.getNuevaTarjeta();
		if (nueva.isEmpty()) {
			JOptionPane.showMessageDialog(vista, "Introduce el número de tarjeta.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		String soloDigitos = nueva.replaceAll("\\s+", "");
		if (!soloDigitos.matches("\\d{16}")) {
			JOptionPane.showMessageDialog(vista, "El número de tarjeta debe tener exactamente 16 dígitos.",
					"Número inválido", JOptionPane.WARNING_MESSAGE);
			return;
		}
		clienteActivo.setNumeroTarjeta(soloDigitos);
		sistema.guardarFichero("datos.dat");
		vista.setTarjetaActual(mascararTarjeta(soloDigitos));
		vista.limpiarTarjeta();
		JOptionPane.showMessageDialog(vista, "Tarjeta guardada correctamente.", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private String mascararTarjeta(String numero) {
		if (numero == null || numero.length() < 4)
			return "Sin tarjeta registrada";
		return "**** **** **** " + numero.substring(numero.length() - 4);
	}

	private void onGuardarIntereses() {
		String tipoOfertas = vista.getTipoOfertasSeleccionado();
		String catOfertas = vista.getCategoriaOfertasSeleccionada();
		String tipoRecom = vista.getTipoRecomendacionesSeleccionado();
		String catRecom = vista.getCategoriaRecomendacionesSeleccionada();

		assert tipoOfertas != null && catOfertas != null && tipoRecom != null && catRecom != null;

		JOptionPane.showMessageDialog(vista,
				"Preferencias guardadas correctamente (pendiente de integración con backend).", "Guardado",
				JOptionPane.INFORMATION_MESSAGE);
	}
}
