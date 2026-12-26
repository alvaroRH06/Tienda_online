package gestor;

import util.FotoUtil;
import productos.ProductoTienda;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Componente visual que representa una tarjeta de producto en el catalogo del
 * gestor. Muestra la imagen placeholder, nombre, descripcion, categorias,
 * precio, valoracion en estrellas y los botones "Ver Detalles" y "Actualizar".
 */
public class TarjetaProducto extends JPanel {

	private static final long serialVersionUID = 1L;

	private ProductoTienda producto;
	private JButton btnVerDetalles;
	private JButton btnActualizar;
	private JButton btnRetirar;

	/**
	 * Construye la tarjeta visual para el producto dado.
	 *
	 * @param producto el producto a mostrar
	 */
	public TarjetaProducto(ProductoTienda producto) {
		this.producto = producto;
		this.setLayout(new BorderLayout(0, 5));
		this.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)),
				new EmptyBorder(8, 8, 8, 8)));
		this.setBackground(Color.WHITE);
		this.setPreferredSize(new Dimension(170, 310));
		JLabel lblImagen = new JLabel();
		lblImagen.setPreferredSize(new Dimension(140, 90));
		lblImagen.setBackground(new Color(210, 210, 210));
		lblImagen.setOpaque(true);
		lblImagen.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
		ImageIcon iconProducto = FotoUtil.cargar(producto.getFoto(), 140, 90);
		if (iconProducto != null) {
			lblImagen.setIcon(iconProducto);
			lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
		} else {
			lblImagen.setText("╲  ╱");
			lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
			lblImagen.setFont(new Font("SansSerif", Font.PLAIN, 18));
			lblImagen.setForeground(Color.GRAY);
		}
		JPanel panelInfo = new JPanel();
		panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
		panelInfo.setOpaque(false);
		JLabel lblNombre = new JLabel("<html><b>" + producto.getNombre() + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
		String desc = producto.getDescripcion();
		if (desc != null && desc.length() > 80) {
			desc = desc.substring(0, 77) + "...";
		}
		JLabel lblDesc = new JLabel("<html><p style='width:140px'>" + desc + "</p></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblDesc.setForeground(new Color(80, 80, 80));
		lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
		String cats = producto.getCategorias().isEmpty() ? "Sin categoría"
				: producto.getCategorias().get(0).getNombre();
		JLabel lblCategoria = new JLabel(cats);
		lblCategoria.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblCategoria.setForeground(Color.DARK_GRAY);
		lblCategoria.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				new EmptyBorder(1, 4, 1, 4)));
		lblCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel lblPrecio = new JLabel(String.format("$%.2f", producto.getPrecio()));
		lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel lblEstrellas = new JLabel(construirEstrellas(producto.getValoracionMedia()));
		lblEstrellas.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblEstrellas.setForeground(new Color(255, 180, 0));
		lblEstrellas.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelInfo.add(lblNombre);
		panelInfo.add(Box.createVerticalStrut(3));
		panelInfo.add(lblDesc);
		panelInfo.add(Box.createVerticalStrut(4));
		panelInfo.add(lblCategoria);
		panelInfo.add(Box.createVerticalStrut(4));
		panelInfo.add(lblPrecio);
		panelInfo.add(Box.createVerticalStrut(2));
		panelInfo.add(lblEstrellas);
		btnVerDetalles = new JButton("Ver Detalles");
		btnVerDetalles.setFont(new Font("SansSerif", Font.PLAIN, 10));
		btnVerDetalles.setActionCommand("VER_DETALLES_" + producto.getID().toString());
		btnVerDetalles.setFocusPainted(false);
		btnActualizar = new JButton("Actualizar");
		btnActualizar.setFont(new Font("SansSerif", Font.PLAIN, 10));
		btnActualizar.setBackground(new Color(40, 40, 40));
		btnActualizar.setForeground(Color.WHITE);
		btnActualizar.setOpaque(true);
		btnActualizar.setBorderPainted(false);
		btnActualizar.setActionCommand("ACTUALIZAR_" + producto.getID().toString());
		btnActualizar.setFocusPainted(false);
		btnRetirar = new JButton("Retirar de la Tienda");
		btnRetirar.setFont(new Font("SansSerif", Font.BOLD, 10));
		btnRetirar.setBackground(new Color(0xC0392B));
		btnRetirar.setForeground(Color.WHITE);
		btnRetirar.setOpaque(true);
		btnRetirar.setBorderPainted(false);
		btnRetirar.setFocusPainted(false);
		btnRetirar.setActionCommand("RETIRAR_" + producto.getID().toString());
		JPanel filaAriba = new JPanel(new GridLayout(1, 2, 5, 0));
		filaAriba.setOpaque(false);
		filaAriba.add(btnVerDetalles);
		filaAriba.add(btnActualizar);
		JPanel panelBotones = new JPanel();
		panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.Y_AXIS));
		panelBotones.setOpaque(false);
		panelBotones.add(filaAriba);
		panelBotones.add(Box.createVerticalStrut(3));
		panelBotones.add(btnRetirar);
		this.add(lblImagen, BorderLayout.NORTH);
		this.add(panelInfo, BorderLayout.CENTER);
		this.add(panelBotones, BorderLayout.SOUTH);
	}

	/**
	 * Genera una cadena de estrellas segun la valoracion media. Usa estrella llena
	 * para puntuacion completa y vacia para el resto.
	 *
	 * @param valoracion valoracion media entre 0 y 5
	 * @return cadena con 5 estrellas rellenas o vacias
	 */
	private String construirEstrellas(float valoracion) {
		StringBuilder sb = new StringBuilder();
		int llenas = Math.round(valoracion);
		for (int i = 0; i < 5; i++) {
			sb.append(i < llenas ? "★" : "☆");
		}
		return sb.toString();
	}

	/**
	 * Registra el controlador de acciones de esta tarjeta. El controlador puede
	 * distinguir "VER_DETALLES" y "ACTUALIZAR". Para saber a que producto
	 * corresponde la accion, usar getProducto().
	 *
	 * @param controlador el ActionListener que gestiona las acciones de la tarjeta
	 */
	public void setControlador(ActionListener controlador) {
		btnVerDetalles.addActionListener(controlador);
		btnActualizar.addActionListener(controlador);
		btnRetirar.addActionListener(controlador);
	}

	/**
	 * @return el producto asociado a esta tarjeta
	 */
	public ProductoTienda getProducto() {
		return producto;
	}
}
