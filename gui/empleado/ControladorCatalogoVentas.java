package empleado;

import util.FotoUtil;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import catalogos.CatalogoTienda;
import enums.EstadoPedido;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.Categoria;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Usuario;

/**
 * Controla las acciones del panel de catálogo de ventas para empleados.
 * Gestiona búsqueda, filtrado, detalle y operaciones sobre productos.
 */
public class ControladorCatalogoVentas implements ActionListener {

	private final PanelCatalogoVentas vista;
	private final Sistema sistema;
	private final CatalogoTienda catalogo;

	/**
	 * Inicializa el controlador y carga el catálogo en la vista.
	 */
	public ControladorCatalogoVentas(PanelCatalogoVentas vista, Sistema sistema,
			@SuppressWarnings("unused") Empleado empleado) {
		this.vista = vista;
		this.sistema = sistema;
		this.catalogo = CatalogoTienda.getInstancia();
		vista.setControlador(this);
		vista.recargarCategorias(sistema.getCategorias());
		mostrarTodos();
	}

	/**
	 * Llamar desde el controlador de navegación cada vez que se muestre el
	 * catálogo.
	 */
	public void recargar() {
		mostrarTodos();
	}

	/**
	 * Muestra todos los productos del catálogo en la vista.
	 */
	private void mostrarTodos() {
		vista.actualizarProductos(catalogo.getProductos());
	}

	/**
	 * Gestiona los comandos de la interfaz del catálogo de ventas.
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (PanelCatalogoVentas.CMD_BUSCAR.equals(cmd)) {
			buscar();
		} else if (PanelCatalogoVentas.CMD_FILTRAR.equals(cmd)) {
			filtrar();
		} else if (cmd.startsWith(PanelCatalogoVentas.CMD_VER_DETALLES)) {
			String uid = cmd.substring(PanelCatalogoVentas.CMD_VER_DETALLES.length());
			ProductoTienda p = buscarProducto(uid);
			if (p != null)
				mostrarDetalles(p);
		} else if (cmd.startsWith(PanelCatalogoVentas.CMD_ACTUALIZAR)) {
			String uid = cmd.substring(PanelCatalogoVentas.CMD_ACTUALIZAR.length());
			ProductoTienda p = buscarProducto(uid);
			if (p != null)
				actualizarStock(p);
		} else if (cmd.startsWith(PanelCatalogoVentas.CMD_RETIRAR)) {
			String uid = cmd.substring(PanelCatalogoVentas.CMD_RETIRAR.length());
			ProductoTienda p = buscarProducto(uid);
			if (p != null)
				retirarProducto(p);
		}
	}

	/**
	 * Busca productos por texto y categorías seleccionadas.
	 */
	private void buscar() {
		String texto = vista.getTextoBusqueda();
		List<ProductoTienda> res = texto.isEmpty() ? catalogo.getProductos() : catalogo.filtrarPorTexto(texto);
		List<String> cats = vista.getCategoriasSeleccionadas();
		if (!cats.isEmpty())
			res = filtrarPorCategorias(res, cats);
		vista.actualizarProductos(res);
	}

	/**
	 * Filtra productos combinando categorías y texto de búsqueda.
	 */
	private void filtrar() {
		List<String> cats = vista.getCategoriasSeleccionadas();
		String texto = vista.getTextoBusqueda();
		List<ProductoTienda> res = texto.isEmpty() ? new ArrayList<>(catalogo.getProductos())
				: catalogo.filtrarPorTexto(texto);
		if (!cats.isEmpty())
			res = filtrarPorCategorias(res, cats);
		vista.actualizarProductos(res);
	}

	/**
	 * Devuelve los productos que pertenecen a alguna categoría seleccionada.
	 */
	private List<ProductoTienda> filtrarPorCategorias(List<ProductoTienda> lista, List<String> nombres) {
		List<ProductoTienda> r = new ArrayList<>();
		for (ProductoTienda p : lista) {
			for (Categoria c : p.getCategorias()) {
				if (nombres.contains(c.getNombre())) {
					r.add(p);
					break;
				}
			}
		}
		return r;
	}

	/**
	 * Muestra un diálogo con la información detallada del producto.
	 */
	private void mostrarDetalles(ProductoTienda p) {
		StringBuilder sb = new StringBuilder("<html>");
		sb.append("<b>").append(p.getNombre()).append("</b><br><br>");
		sb.append("Descripcion: ").append(p.getDescripcion()).append("<br>");
		sb.append("Precio: ").append(String.format("%.2f", p.getPrecio())).append(" EUR<br>");
		sb.append("Stock: ").append(p.getStock()).append("<br>");
		sb.append("Stock reservado: ").append(p.getStockReservado()).append("<br>");
		sb.append("Valoracion media: ").append(String.format("%.1f", p.getValoracionMedia())).append("/5<br>");
		sb.append("Reseñas: ").append(p.getReseñas().size()).append("<br>");
		sb.append("Ventas: ").append(p.getVentas()).append("<br>");
		if (!p.getCategorias().isEmpty()) {
			sb.append("Categorias: ");
			for (int i = 0; i < p.getCategorias().size(); i++) {
				if (i > 0)
					sb.append(", ");
				sb.append(p.getCategorias().get(i).getNombre());
			}
			sb.append("<br>");
		}
		sb.append("ID: ").append(p.getID()).append("</html>");
		JOptionPane.showMessageDialog(vista, new JLabel(sb.toString()), "Detalles del producto",
				JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Abre el diálogo para actualizar stock y foto del producto.
	 */
	// Diálogo de actualización copiao del de
	// gestor.PanelCatalogoGestor.mostrarActualizar()
	private void actualizarStock(ProductoTienda p) {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(vista), "Actualizar: " + p.getNombre(),
				java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(470, 360);
		dialogo.setLocationRelativeTo(vista);
		dialogo.setResizable(false);
		dialogo.setLayout(new BorderLayout());

		JPanel contenido = new JPanel(new GridBagLayout());
		contenido.setBackground(Color.WHITE);
		contenido.setBorder(new EmptyBorder(15, 20, 10, 20));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 5, 6, 5);
		gbc.anchor = GridBagConstraints.WEST;

		// foto igual al del panel catalogo gestor
		final String fotoAnterior = p.getFoto() != null ? p.getFoto() : "";
		final String[] nuevaRutaFoto = { fotoAnterior };

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Foto:"), gbc);

		JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		panelFoto.setOpaque(false);
		JLabel lblMiniatura = new JLabel();
		lblMiniatura.setPreferredSize(new Dimension(60, 60));
		lblMiniatura.setBackground(new Color(220, 220, 220));
		lblMiniatura.setOpaque(true);
		lblMiniatura.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		lblMiniatura.setHorizontalAlignment(SwingConstants.CENTER);

		Runnable actualizarMiniatura = () -> {
			ImageIcon ic = FotoUtil.cargar(nuevaRutaFoto[0], 60, 60);
			if (ic != null) {
				lblMiniatura.setIcon(ic);
				lblMiniatura.setText(null);
			} else {
				lblMiniatura.setIcon(null);
				lblMiniatura.setText("🖼");
			}
		};
		actualizarMiniatura.run();

		JButton btnCambiarFoto = new JButton("Cambiar foto");
		btnCambiarFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnCambiarFoto.setFocusPainted(false);
		btnCambiarFoto.addActionListener(e -> {
			String ruta = FotoUtil.seleccionar(dialogo);
			if (ruta != null) {
				nuevaRutaFoto[0] = ruta;
				actualizarMiniatura.run();
			}
		});

		JButton btnQuitarFoto = new JButton("Quitar");
		btnQuitarFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnQuitarFoto.setFocusPainted(false);
		btnQuitarFoto.addActionListener(e -> {
			nuevaRutaFoto[0] = "";
			actualizarMiniatura.run();
		});

		panelFoto.add(lblMiniatura);
		panelFoto.add(btnCambiarFoto);
		panelFoto.add(btnQuitarFoto);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		contenido.add(panelFoto, gbc);

		//Stock
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Stock actual:"), gbc);
		gbc.gridx = 1;
		contenido.add(new JLabel(String.valueOf(p.getStock())), gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		contenido.add(new JLabel("Unidades a añadir:"), gbc);
		JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, -p.getStock(), 99999, 1));
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.NONE;
		contenido.add(spinner, gbc);

		//Botones pie
		JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
		pie.setBackground(Color.WHITE);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.addActionListener(e -> dialogo.dispose());

		JButton btnGuardar = new JButton("Guardar cambios");
		btnGuardar.setBackground(new Color(0x2B2B2B));
		btnGuardar.setForeground(Color.WHITE);
		btnGuardar.setOpaque(true);
		btnGuardar.setBorderPainted(false);
		btnGuardar.addActionListener(e -> {
			int delta = (Integer) spinner.getValue();
			if (delta > 0)
				p.añadirStock(delta);
			else if (delta < 0)
				p.retirarStock(-delta);

			// Solo copiar si el usuario cambió la foto
			String fotoFinal = nuevaRutaFoto[0];
			if (!fotoFinal.equals(fotoAnterior) && !fotoFinal.isEmpty()) {
				File f = new File(fotoFinal);
				if (f.exists()) {
					String stored = FotoUtil.guardarFoto(f, "PROD_", p.getID().toString());
					if (stored != null)
						fotoFinal = stored;
				}
			}
			p.setFoto(fotoFinal);
			sistema.guardarFichero("datos.dat");
			dialogo.dispose();
			mostrarTodos();
		});

		pie.add(btnCancelar);
		pie.add(btnGuardar);

		dialogo.add(new JScrollPane(contenido), BorderLayout.CENTER);
		dialogo.add(pie, BorderLayout.SOUTH);
		dialogo.setVisible(true);
	}

	/**
	 * Retira un producto del catálogo tras confirmar con el empleado.
	 */
	private void retirarProducto(ProductoTienda producto) {
		boolean enUso = productoEnCarritosOPedidos(producto);
		String mensaje = enUso
				? "<html>Este producto está en el carrito o pedido activo de algún cliente.<br>"
						+ "Si lo retiras, desaparecerá del catálogo público, pero se mantendrá<br>"
						+ "para esos clientes. ¿Deseas continuar?</html>"
				: "¿Retirar «" + producto.getNombre() + "» del catálogo? Esta acción no se puede deshacer.";
		String titulo = enUso ? "Advertencia: producto en uso" : "Confirmar retirada";
		int tipo = enUso ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE;

		int resp = JOptionPane.showConfirmDialog(vista, mensaje, titulo, JOptionPane.YES_NO_OPTION, tipo);
		if (resp != JOptionPane.YES_OPTION)
			return;

		catalogo.bajaProducto(producto);
		sistema.guardarFichero("datos.dat");
		recargar();
	}

	/**
	 * Comprueba si el producto aparece en carritos o pedidos activos.
	 */
	private boolean productoEnCarritosOPedidos(ProductoTienda producto) {
		for (Usuario u : sistema.getUsuarios()) {
			if (!(u instanceof Cliente))
				continue;
			Cliente c = (Cliente) u;
			for (ProductoCarrito pc : c.getCarritoCliente().getProductos()) {
				if (pc.getProducto().getID().equals(producto.getID()))
					return true;
			}
			for (Pedido p : c.getPedidosCliente()) {
				if (p.getEstado() == EstadoPedido.recogido)
					continue;
				for (ProductoCarrito pc : p.getProductosComprados()) {
					if (pc.getProducto().getID().equals(producto.getID()))
						return true;
				}
			}
		}
		return false;
	}

	/**
	 * Busca un producto por su UUID recibido como texto.
	 */
	private ProductoTienda buscarProducto(String uid) {
		try {
			java.util.UUID id = java.util.UUID.fromString(uid);
			return catalogo.buscarPorID(id);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}