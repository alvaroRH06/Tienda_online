package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;
import javax.swing.*;

import catalogos.CatalogoIntercambio;
import enums.EstadoObjetoMiCartera;
import intercambios.Intercambio;
import intercambios.Oferta;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC del panel de intercambios del cliente. Gestiona la carga,
 * filtrado y acciones de las tarjetas de intercambio.
 */
public class ControladorIntercambios implements ActionListener {

	private final PanelIntercambios vista;
	private final Sistema sistema;
	private final Cliente clienteActivo;
	private Runnable irACartera;

	public ControladorIntercambios(PanelIntercambios vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
		cargarProductos();
	}

	public void setIrACartera(Runnable callback) {
		this.irACartera = callback;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (PanelIntercambios.CMD_CARTERA.equals(cmd)) {
			onCartera();
		} else if (PanelIntercambios.CMD_NUEVO_INTERCAMBIO.equals(cmd)) {
			onNuevoIntercambio();
		} else if (PanelIntercambios.CMD_BUSCAR.equals(cmd) || PanelIntercambios.CMD_FILTRAR.equals(cmd)) {
			aplicarFiltros();
		} else if (cmd.startsWith(PanelIntercambios.CMD_VER_DETALLES)) {
			onVerDetalles(cmd.substring(PanelIntercambios.CMD_VER_DETALLES.length()));
		} else if (cmd.startsWith(PanelIntercambios.CMD_REALIZAR_OFERTA)) {
			onRealizarOferta(cmd.substring(PanelIntercambios.CMD_REALIZAR_OFERTA.length()));
		}
	}

	private void cargarProductos() {
		List<ObjetoIntercambio> todos = CatalogoIntercambio.getInstancia().getProductos();
		vista.actualizarProductos(todos);
	}

	private void aplicarFiltros() {
		Stream<ObjetoIntercambio> stream = CatalogoIntercambio.getInstancia().getProductos().stream();

		String busqueda = vista.getTextoBusqueda();
		if (!busqueda.isEmpty()) {
			String q = busqueda.toLowerCase();
			stream = stream.filter(
					o -> o.getNombre().toLowerCase().contains(q) || o.getDescripcion().toLowerCase().contains(q));
		}

		List<String> categorias = vista.getCategoriasSeleccionadas();
		if (!categorias.isEmpty()) {
			stream = stream.filter(o -> o.getCategorias().stream().anyMatch(c -> categorias.contains(c.getNombre())));
		}

		List<enums.EstadoObjeto> estados = vista.getEstadosSeleccionados();
		if (!estados.isEmpty()) {
			stream = stream.filter(o -> estados.contains(o.getEstadoObjeto()));
		}

		double min = vista.getPrecioMin();
		double max = vista.getPrecioMax();
		stream = stream.filter(o -> o.getPrecio() >= min && o.getPrecio() <= max);

		String orden = vista.getOrdenSeleccionado();
		if (orden != null)
			switch (orden) {
			case "Estado (ascendente)":
				stream = stream.sorted(Comparator.comparingInt(o -> o.getEstadoObjeto().ordinal()));
				break;
			case "Estado (descendente)":
				stream = stream.sorted(
						Comparator.comparingInt((ObjetoIntercambio o) -> o.getEstadoObjeto().ordinal()).reversed());
				break;
			case "Precio (ascendente)":
				stream = stream.sorted(Comparator.comparingDouble(o -> o.getPrecio()));
				break;
			case "Precio (descendente)":
				stream = stream.sorted(Comparator.comparingDouble((ObjetoIntercambio o) -> o.getPrecio()).reversed());
				break;
			default:
				break;
			}

		vista.actualizarProductos(stream.collect(Collectors.toList()));
	}

	private void onCartera() {
		if (irACartera != null)
			irACartera.run();
	}

	private void onNuevoIntercambio() {
		JOptionPane.showMessageDialog(vista,
				"<html>Para publicar un intercambio:<br>" + "1. Ve a <b>Mi Cartera</b><br>"
						+ "2. Sube un producto y solicita su valoración<br>"
						+ "3. Una vez valorado, pulsa <b>\"Valorado (apto para solicitar intercambio)\"</b></html>",
				"¿Cómo publicar un intercambio?", JOptionPane.INFORMATION_MESSAGE);
		if (irACartera != null)
			irACartera.run();
	}

	private void onVerDetalles(String uuidStr) {
		ObjetoIntercambio obj = buscarEnCatalogo(UUID.fromString(uuidStr));
		if (obj == null)
			return;

		StringBuilder sb = new StringBuilder("<html>");
		sb.append("<b>").append(obj.getNombre()).append("</b><br><br>");
		sb.append("Descripción: <i>").append(obj.getDescripcion()).append("</i><br>");
		sb.append("Estado físico: ").append(etiquetaEstado(obj.getEstadoObjeto())).append("<br>");
		sb.append(String.format("Precio estimado: <b>%.2f €</b><br>", obj.getPrecio()));
		if (!obj.getCategorias().isEmpty()) {
			sb.append("Categoría: ").append(obj.getCategorias().get(0).getNombre()).append("<br>");
		}
		String propietario = obj.getUsuario() != null ? obj.getUsuario().getUsuario() : "?";
		sb.append("Propietario: ").append(propietario).append("<br>");

		Intercambio ic = IntercambioRegistro.buscar(obj.getID());
		if (ic != null) {
			sb.append("<br>Busca a cambio: <i>").append(ic.getDescripcion()).append("</i><br>");
			sb.append("Fin del intercambio: ").append(ic.getFechafin()).append("<br>");
			sb.append("Ofertas recibidas: ").append(ic.getOfertas().size()).append("<br>");
		}
		sb.append("</html>");

		JOptionPane.showMessageDialog(vista, new JLabel(sb.toString()), "Detalles del producto",
				JOptionPane.PLAIN_MESSAGE);
	}

	private void onRealizarOferta(String uuidStr) {
		UUID objetoId = UUID.fromString(uuidStr);

		Intercambio ic = IntercambioRegistro.buscar(objetoId);
		if (ic == null) {
			JOptionPane.showMessageDialog(vista,
					"<html>Este producto no tiene un intercambio activo registrado en esta sesión.<br>"
							+ "El propietario debe publicar el intercambio primero.</html>",
					"Sin intercambio activo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (ic.getDueño() != null && ic.getDueño().equals(clienteActivo)) {
			JOptionPane.showMessageDialog(vista, "No puedes hacer una oferta sobre tu propio producto.",
					"Acción no permitida", JOptionPane.WARNING_MESSAGE);
			return;
		}

		List<ObjetoIntercambio> disponibles = clienteActivo.getCartera().stream()
				.filter(o -> o.getEstadoEnCartera() == EstadoObjetoMiCartera.ValoradoSinIntercambio)
				.collect(Collectors.toList());

		if (disponibles.isEmpty()) {
			JOptionPane.showMessageDialog(vista,
					"<html>No tienes objetos valorados disponibles para intercambiar.<br>"
							+ "Ve a <b>Mi Cartera</b>, sube un producto y solicita su valoración.</html>",
					"Sin objetos disponibles", JOptionPane.WARNING_MESSAGE);
			return;
		}

		String[] opciones = disponibles.stream()
				.map(o -> o.getNombre()
						+ String.format("  (%.2f €  –  %s)", o.getPrecio(), etiquetaEstado(o.getEstadoObjeto())))
				.toArray(String[]::new);

		JList<String> jlista = new JList<>(opciones);
		jlista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		jlista.setVisibleRowCount(Math.min(6, opciones.length));
		jlista.setFont(new Font("SansSerif", Font.PLAIN, 13));

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		panel.add(new JLabel("<html>Selecciona los objetos que ofreces a cambio<br>"
				+ "<font color='gray'>(Ctrl+clic para seleccionar varios)</font>:</html>"), BorderLayout.NORTH);
		panel.add(new JScrollPane(jlista), BorderLayout.CENTER);

		JLabel lblInfo = new JLabel("<html>A cambio de: <b>" + ic.getObjetoPrincipal().getNombre() + "</b></html>");
		panel.add(lblInfo, BorderLayout.SOUTH);

		int res = JOptionPane.showConfirmDialog(vista, panel, "Realizar oferta", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (res != JOptionPane.OK_OPTION)
			return;

		int[] indices = jlista.getSelectedIndices();
		if (indices.length == 0) {
			JOptionPane.showMessageDialog(vista, "Selecciona al menos un objeto para ofertar.", "Sin selección",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		List<ObjetoIntercambio> seleccionados = new ArrayList<>();
		for (int idx : indices)
			seleccionados.add(disponibles.get(idx));

		Oferta oferta = clienteActivo.hacerOferta(ic, seleccionados);
		if (oferta != null) {
			JOptionPane.showMessageDialog(vista, "Oferta realizada correctamente.\nEl propietario será notificado.",
					"Oferta enviada", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(vista,
					"No se pudo realizar la oferta. Verifica que los objetos siguen disponibles.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private ObjetoIntercambio buscarEnCatalogo(UUID id) {
		return CatalogoIntercambio.getInstancia().getProductos().stream().filter(o -> o.getID().equals(id)).findFirst()
				.orElse(null);
	}

	private String etiquetaEstado(enums.EstadoObjeto e) {
		if (e == null)
			return "Desconocido";
		switch (e) {
		case Perfecto:
			return "Perfecto";
		case MuyBueno:
			return "Muy Bueno";
		case UsoLigero:
			return "Uso Ligero";
		case UsoEvidente:
			return "Uso Evidente";
		case MuyUsado:
			return "Muy Usado";
		case Dañado:
			return "Dañado";
		default:
			return e.name();
		}
	}
}
