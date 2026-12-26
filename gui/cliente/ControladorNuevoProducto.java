package cliente;

import java.awt.event.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.swing.*;

import catalogos.CatalogoIntercambio;
import enums.EstadoObjetoMiCartera;
import productos.Categoria;
import productos.ObjetoIntercambio;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC de DialogNuevoProducto. Gestiona la selección de imagen, la
 * subida del producto a la cartera y la apertura del diálogo de valoración si
 * el usuario lo solicita.
 */
public class ControladorNuevoProducto implements ActionListener {

	private final DialogNuevoProducto vista;
	private final Sistema sistema;
	private final Cliente clienteActivo;

	/**
	 * @param vista         diálogo de nuevo producto ya construido
	 * @param sistema       instancia singleton de Sistema
	 * @param clienteActivo cliente que sube el producto
	 */
	public ControladorNuevoProducto(DialogNuevoProducto vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
		inicializar();
	}

	private void inicializar() {
		List<String> nombresCats = sistema.getCategorias().stream().map(Categoria::getNombre)
				.collect(Collectors.toList());
		vista.rellenarCategorias(nombresCats);

		vista.setCostoValoracion(7f);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		switch (e.getActionCommand()) {
		case DialogNuevoProducto.CMD_SELECCIONAR_IMAGEN:
			onSeleccionarImagen();
			break;
		case DialogNuevoProducto.CMD_SUBIR:
			onSubir(false);
			break;
		case DialogNuevoProducto.CMD_SUBIR_CON_VALORACION:
			onSubir(true);
			break;
		default:
			break;
		}
	}

	private void onSeleccionarImagen() {
		JFileChooser fc = new JFileChooser();
		fc.setDialogTitle("Seleccionar imagen del producto");
		fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes (JPG, PNG, GIF)", "jpg", "jpeg",
				"png", "gif"));
		int resultado = fc.showOpenDialog(vista);
		if (resultado == JFileChooser.APPROVE_OPTION) {
			String ruta = fc.getSelectedFile().getAbsolutePath();
			vista.mostrarImagenSeleccionada(ruta);
		}
	}

	private void onSubir(boolean conValoracion) {
		String nombre = vista.getNombreProducto();
		String descripcion = vista.getDescripcion();
		String catNombre = vista.getCategoriaSeleccionada();
		String rutaImagen = vista.getRutaImagen();

		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(vista, "El nombre del producto no puede estar vacío.", "Campo obligatorio",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (descripcion.isEmpty()) {
			JOptionPane.showMessageDialog(vista, "La descripción no puede estar vacía.", "Campo obligatorio",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if ("Seleccionar categoría".equals(catNombre) || catNombre == null) {
			JOptionPane.showMessageDialog(vista, "Por favor, selecciona una categoría.", "Campo obligatorio",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		ObjetoIntercambio obj = new ObjetoIntercambio(UUID.randomUUID(), nombre, descripcion, rutaImagen,
				clienteActivo);

		Categoria categoriaObj = sistema.getCategorias().stream().filter(c -> c.getNombre().equals(catNombre))
				.findFirst().orElse(null);
		if (categoriaObj != null) {
			obj.añadeCategoria(categoriaObj);
		}

		clienteActivo.añadirProductoCartera(obj, false);
		CatalogoIntercambio.getInstancia().altaProducto(obj);

		if (!conValoracion) {
			JOptionPane.showMessageDialog(vista, "Producto \"" + nombre + "\" añadido a tu cartera correctamente.",
					"Producto subido", JOptionPane.INFORMATION_MESSAGE);
			vista.dispose();
			return;
		}

		float coste = obj.getComisionActual();
		DialogSolicitarValoracion dlgPago = new DialogSolicitarValoracion(vista, nombre, coste);
		new ControladorSolicitarValoracion(dlgPago, obj, sistema, clienteActivo);
		dlgPago.setVisible(true);

		if (obj.getEstadoEnCartera() == EstadoObjetoMiCartera.PendienteValorar) {
			vista.dispose();
		}
	}
}
