package cliente;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.stream.*;
import javax.swing.*;

import enums.EstadoObjeto;
import enums.EstadoObjetoMiCartera;
import intercambios.Intercambio;
import intercambios.Oferta;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Usuario;

/**
 * Controlador MVC del panel de cartera del cliente. Gestiona la visualización
 * de objetos propios, filtros y operaciones de oferta.
 */
public class ControladorCartera implements ActionListener {

	private final PanelCartera vista;
	private final Sistema sistema;
	private final Cliente clienteActivo;

	public ControladorCartera(PanelCartera vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
		repoblarIntercambioRegistro();
		cargarCartera();
	}

	/**
	 * Tras cargar datos de fichero, el IntercambioRegistro (memoria de sesión) está
	 * vacío. Lo reconstruimos iterando las ofertas de todos los clientes para
	 * recuperar los Intercambio activos y poder mostrar las ofertas en "Ver
	 * Ofertas".
	 */
	private void repoblarIntercambioRegistro() {
		for (Usuario u : sistema.getUsuarios()) {
			if (u instanceof Cliente) {
				for (Oferta o : ((Cliente) u).getOfertasRealizadas()) {
					Intercambio ic = o.getIntercambio();
					if (ic != null && ic.getObjetoPrincipal() != null) {
						IntercambioRegistro.registrar(ic.getObjetoPrincipal().getID(), ic);
					}
				}
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (PanelCartera.CMD_SUBIR_PRODUCTO.equals(cmd)) {
			onSubirProducto();
		} else if (PanelCartera.CMD_BUSCAR.equals(cmd) || PanelCartera.CMD_FILTRAR.equals(cmd)) {
			aplicarFiltros();
		} else if (cmd.startsWith(PanelCartera.CMD_VER_DETALLES)) {
			onVerDetalles(cmd.substring(PanelCartera.CMD_VER_DETALLES.length()));
		} else if (cmd.startsWith(PanelCartera.CMD_VER_OFERTAS)) {
			onVerOfertas(cmd.substring(PanelCartera.CMD_VER_OFERTAS.length()));
		} else if (cmd.startsWith(PanelCartera.CMD_PUBLICAR_INTERCAMBIO)) {
			onPublicarIntercambio(cmd.substring(PanelCartera.CMD_PUBLICAR_INTERCAMBIO.length()));
		} else if (cmd.startsWith(PanelCartera.CMD_SOLICITAR_TASACION)) {
			onSolicitarTasacion(cmd.substring(PanelCartera.CMD_SOLICITAR_TASACION.length()));
		}
	}

	private void cargarCartera() {
		vista.actualizarCartera(clienteActivo.getCartera());
	}

	private void aplicarFiltros() {
		Stream<ObjetoIntercambio> stream = clienteActivo.getCartera().stream();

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

		List<EstadoObjeto> estados = vista.getEstadosSeleccionados();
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

		vista.actualizarCartera(stream.collect(Collectors.toList()));
	}

	private void onSubirProducto() {
		Frame parent = getParentFrame();
		DialogNuevoProducto dlg = new DialogNuevoProducto(parent);
		new ControladorNuevoProducto(dlg, sistema, clienteActivo);
		dlg.setVisible(true);
		cargarCartera();
	}

	private void onSolicitarTasacion(String uuidStr) {
		ObjetoIntercambio obj = buscarEnCartera(UUID.fromString(uuidStr));
		if (obj == null)
			return;

		Frame parent = getParentFrame();
		DialogSolicitarValoracion dlg = new DialogSolicitarValoracion(parent, obj.getNombre(), obj.getComisionActual());
		new ControladorSolicitarValoracion(dlg, obj, sistema, clienteActivo);
		dlg.setVisible(true);
		cargarCartera();
	}

	private void onVerDetalles(String uuidStr) {
		ObjetoIntercambio obj = buscarEnCartera(UUID.fromString(uuidStr));
		if (obj == null)
			return;

		Intercambio ic = IntercambioRegistro.buscar(obj.getID());
		Frame parent = getParentFrame();
		DialogDetallesCartera dlg = new DialogDetallesCartera(parent, obj, ic);
		new ControladorDetallesCartera(dlg, obj, ic, sistema, clienteActivo);
		dlg.setVisible(true);
		cargarCartera();
	}

	private void onPublicarIntercambio(String uuidStr) {
		ObjetoIntercambio obj = buscarEnCartera(UUID.fromString(uuidStr));
		if (obj == null)
			return;
		if (obj.getEstadoEnCartera() != EstadoObjetoMiCartera.ValoradoSinIntercambio) {
			JOptionPane.showMessageDialog(vista, "El objeto debe estar valorado para publicarlo en intercambio.",
					"Estado incorrecto", JOptionPane.WARNING_MESSAGE);
			return;
		}

		JTextField txtDesc = new JTextField(30);
		JSpinner spnDias = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));
		spnDias.setPreferredSize(new Dimension(80, spnDias.getPreferredSize().height));

		JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
		form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		form.add(new JLabel("¿Qué quieres a cambio? (descripción):"));
		form.add(txtDesc);
		form.add(new JLabel("Días de duración del intercambio:"));
		form.add(spnDias);

		int res = JOptionPane.showConfirmDialog(vista, form, "Publicar intercambio: " + obj.getNombre(),
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (res != JOptionPane.OK_OPTION)
			return;

		String desc = txtDesc.getText().trim();
		if (desc.isEmpty()) {
			JOptionPane.showMessageDialog(vista, "La descripción no puede estar vacía.", "Campo obligatorio",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		LocalDate fechaFin = LocalDate.now().plusDays((Integer) spnDias.getValue());
		Intercambio ic = clienteActivo.publicarIntercambio(obj, desc, fechaFin);

		if (ic != null) {
			IntercambioRegistro.registrar(obj.getID(), ic);
			JOptionPane.showMessageDialog(vista, "Intercambio de \"" + obj.getNombre() + "\" publicado correctamente.\n"
					+ "Fecha de fin: " + fechaFin, "Intercambio publicado", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(vista, "No se pudo publicar el intercambio. Comprueba el estado del objeto.",
					"Error", JOptionPane.ERROR_MESSAGE);
		}
		cargarCartera();
	}

	private void onVerOfertas(String uuidStr) {
		ObjetoIntercambio obj = buscarEnCartera(UUID.fromString(uuidStr));
		if (obj == null)
			return;

		Intercambio ic = IntercambioRegistro.buscar(obj.getID());
		if (ic == null) {
			JOptionPane.showMessageDialog(vista,
					"No hay un intercambio activo registrado para este objeto.\n"
							+ "Publica primero el intercambio desde el botón verde.",
					"Sin intercambio activo", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		Frame parent = getParentFrame();
		DialogVerOfertas dlg = new DialogVerOfertas(parent, ic);
		new ControladorVerOfertas(dlg, sistema, clienteActivo);
		dlg.setVisible(true);
		cargarCartera();
	}

	private ObjetoIntercambio buscarEnCartera(UUID id) {
		return clienteActivo.getCartera().stream().filter(o -> o.getID().equals(id)).findFirst().orElse(null);
	}

	private Frame getParentFrame() {
		Window w = SwingUtilities.getWindowAncestor(vista);
		return (w instanceof Frame) ? (Frame) w : null;
	}
}
