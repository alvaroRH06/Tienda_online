package gestor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Panel de control del gestor. Dividido en dos zonas mediante BorderLayout: -
 * Izquierda: menu de navegacion con botones para cada seccion - Centro/derecha:
 * area de contenido que cambia segun la opcion seleccionada (CardLayout)
 *
 * La vista inicial muestra un mensaje de bienvenida. Cada seccion del menu se
 * implementara como un JPanel independiente.
 */
public class PanelControlGestor extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String VISTA_BIENVENIDA = "BIENVENIDA";
	public static final String VISTA_NUEVO_PRODUCTO = "NUEVO_PRODUCTO";
	public static final String VISTA_ESTADISTICAS = "ESTADISTICAS";
	public static final String VISTA_CATEGORIAS = "CATEGORIAS";
	public static final String VISTA_ALTA_EMPLEADOS = "ALTA_EMPLEADOS";
	public static final String VISTA_GESTION_EMPLEADOS = "GESTION_EMPLEADOS";
	public static final String VISTA_PRORROGA = "PRORROGA";
	public static final String VISTA_RESERVA_CARRITO = "RESERVA_CARRITO";
	public static final String VISTA_COMISION = "COMISION";
	public static final String VISTA_DESCUENTOS = "DESCUENTOS";
	public static final String VISTA_RECOMENDACIONES = "RECOMENDACIONES";
	public static final String VISTA_HISTORIAL = "HISTORIAL";
	private JPanel areaContenido;
	private CardLayout cardLayout;
	private JButton[] botonesMenu;

	/**
	 * Construye el panel de control con el menu lateral y el area de contenido.
	 */
	public PanelControlGestor() {
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(245, 245, 245));
		this.setBorder(new EmptyBorder(10, 10, 10, 10));
		this.add(construirMenuLateral(), BorderLayout.WEST);
		this.add(construirAreaContenido(), BorderLayout.CENTER);
		sistema.Sistema.getInstancia().limpiarCarritosCaducados();
		sistema.Sistema.getInstancia().revisarIntercambiosCaducados();
		javax.swing.Timer timerLimpieza = new javax.swing.Timer(300_000, e -> {
			sistema.Sistema.getInstancia().limpiarCarritosCaducados();
			sistema.Sistema.getInstancia().revisarIntercambiosCaducados();
		});
		timerLimpieza.start();
	}

	/**
	 * Construye el menu lateral con todos los botones de navegacion.
	 *
	 * @return el panel del menu lateral
	 */
	private JPanel construirMenuLateral() {
		JPanel menu = new JPanel();
		menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
		menu.setBackground(new Color(220, 220, 220));
		menu.setPreferredSize(new Dimension(170, 0));
		menu.setBorder(new EmptyBorder(10, 5, 10, 5));

		JLabel titulo = new JLabel("Panel de Control");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 13));
		titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
		titulo.setBorder(new EmptyBorder(5, 0, 15, 0));

		String[][] opciones = { { "Nuevo producto", VISTA_NUEVO_PRODUCTO },
				{ "Panel de estadísticas", VISTA_ESTADISTICAS }, { "Categorías de intercambios", VISTA_CATEGORIAS },
				{ "Alta de empleados", VISTA_ALTA_EMPLEADOS }, { "Gestión de empleados", VISTA_GESTION_EMPLEADOS },
				{ "Prórroga de intercambio", VISTA_PRORROGA }, { "Reserva carrito", VISTA_RESERVA_CARRITO },
				{ "Comisión por valoración", VISTA_COMISION }, { "Descuentos", VISTA_DESCUENTOS },
				{ "Número de recomendaciones", VISTA_RECOMENDACIONES }, { "Historial", VISTA_HISTORIAL } };

		botonesMenu = new JButton[opciones.length];

		menu.add(titulo);

		for (int i = 0; i < opciones.length; i++) {
			JButton btn = crearBotonMenu(opciones[i][0], opciones[i][1]);
			botonesMenu[i] = btn;
			menu.add(btn);
			menu.add(Box.createVerticalStrut(2));
		}

		menu.add(Box.createVerticalGlue());

		return menu;
	}

	/**
	 * Crea un boton estandar para el menu lateral.
	 *
	 * @param texto texto visible del boton
	 * @param actionCommand identificador de la accion
	 * @return el boton configurado
	 */
	private JButton crearBotonMenu(String texto, String actionCommand) {
		JButton btn = new JButton("<html><center>" + texto + "</center></html>");
		btn.setActionCommand(actionCommand);
		btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		btn.setAlignmentX(Component.CENTER_ALIGNMENT);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setBackground(new Color(220, 220, 220));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return btn;
	}

	/**
	 * Construye el area de contenido con CardLayout y añade la vista de bienvenida.
	 * El resto de vistas se añadiran cuando se implementen sus paneles.
	 *
	 * @return el panel del area de contenido con scroll
	 */
	private JPanel construirAreaContenido() {
		cardLayout = new CardLayout();
		areaContenido = new JPanel(cardLayout);
		areaContenido.setBackground(Color.WHITE);
		areaContenido.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));

		areaContenido.add(construirVistaBienvenida(), VISTA_BIENVENIDA);

		PanelNuevoProducto panelNuevo = new PanelNuevoProducto();
		panelNuevo.setControlador(new ControlNuevoProducto(panelNuevo));
		areaContenido.add(panelNuevo, VISTA_NUEVO_PRODUCTO);

		areaContenido.add(new PanelEstadisticasGestor(), VISTA_ESTADISTICAS);

		PanelCategoriasGestor panelCategorias = new PanelCategoriasGestor();
		panelCategorias.setControlador(new ControlCategoriasGestor(panelCategorias));
		areaContenido.add(panelCategorias, VISTA_CATEGORIAS);

		PanelGestionEmpleados panelGestion = new PanelGestionEmpleados();
		PanelAltaEmpleados panelAlta = new PanelAltaEmpleados();
		panelAlta.setControlador(new ControlAltaEmpleados(panelAlta, panelGestion));
		areaContenido.add(panelAlta, VISTA_ALTA_EMPLEADOS);
		areaContenido.add(panelGestion, VISTA_GESTION_EMPLEADOS);
		areaContenido.add(new PanelProrrogaIntercambio(), VISTA_PRORROGA);
		areaContenido.add(new PanelReservaCarrito(), VISTA_RESERVA_CARRITO);
		areaContenido.add(new PanelComisionValoracion(), VISTA_COMISION);
		areaContenido.add(new PanelDescuentos(), VISTA_DESCUENTOS);
		areaContenido.add(new PanelNumeroRecomendaciones(), VISTA_RECOMENDACIONES);
		areaContenido.add(new PanelHistorial(), VISTA_HISTORIAL);

		return areaContenido;
	}

	/**
	 * Construye el panel de bienvenida que se muestra al entrar al panel de
	 * control.
	 *
	 * @return el panel de bienvenida
	 */
	private JPanel construirVistaBienvenida() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(Color.WHITE);
		panel.setBorder(new EmptyBorder(30, 30, 30, 30));

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setOpaque(false);

		JLabel titulo = new JLabel("Bienvenido al Panel de Control");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel subtitulo = new JLabel("Selecciona una opción del menú de la izquierda para gestionar el sistema.");
		subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		subtitulo.setForeground(new Color(100, 100, 100));
		subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		contenido.add(titulo);
		contenido.add(Box.createVerticalStrut(10));
		contenido.add(subtitulo);

		panel.add(contenido, BorderLayout.NORTH);
		return panel;
	}

	/**
	 * Cambia la vista mostrada en el area de contenido. Marca visualmente el boton
	 * del menu correspondiente como activo.
	 *
	 * @param vistaId identificador de la vista a mostrar (usar las constantes de
	 *                esta clase)
	 */
	public void mostrarVista(String vistaId) {
		cardLayout.show(areaContenido, vistaId);
		actualizarBotonActivo(vistaId);
	}

	/**
	 * Sustituye el panel vacio de una seccion por el panel ya implementado. Llamar
	 * a este metodo al inicializar cada subpanel.
	 *
	 * @param vistaId identificador de la seccion (usar las constantes de esta
	 *                clase)
	 * @param panel   el panel a mostrar en esa seccion
	 */
	public void registrarVista(String vistaId, JPanel panel) {
		areaContenido.add(panel, vistaId);
	}

	/**
	 * Registra el controlador en todos los botones del menu lateral. El controlador
	 * recibe el actionCommand del boton pulsado, que coincide con el identificador
	 * de la vista a mostrar.
	 *
	 * @param controlador el ActionListener que gestiona la navegacion del menu
	 */
	public void setControlador(ActionListener controlador) {
		for (JButton btn : botonesMenu) {
			btn.addActionListener(controlador);
		}
	}

	/**
	 * Actualiza el estilo de los botones del menu para destacar el boton activo.
	 *
	 * @param vistaActiva identificador de la vista actualmente mostrada
	 */
	private void actualizarBotonActivo(String vistaActiva) {
		for (JButton btn : botonesMenu) {
			if (btn.getActionCommand().equals(vistaActiva)) {
				btn.setBackground(new Color(190, 190, 190));
				btn.setFont(new Font("SansSerif", Font.BOLD, 11));
			} else {
				btn.setBackground(new Color(220, 220, 220));
				btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
			}
		}
	}
}
