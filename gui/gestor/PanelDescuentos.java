package gestor;

import descuentos.Descuento;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Panel principal de gestion de descuentos. Tiene dos vistas gestionadas con
 * CardLayout: - LISTA: muestra los descuentos activos con paginacion y el boton
 * "+ Nuevo Descuento" - FORMULARIO: muestra PanelNuevoDescuento para crear un
 * descuento nuevo
 *
 * Al eliminar o crear un descuento, la lista se refresca automaticamente.
 */
public class PanelDescuentos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String VISTA_LISTA = "LISTA";
	private static final String VISTA_FORMULARIO = "FORMULARIO";
	private static final int DESCUENTOS_POR_PAGINA = 3;
	private CardLayout cardLayout;
	private JPanel contenedor;
	private JPanel panelTarjetas;
	private JLabel lblPaginacion;
	private int paginaActual = 0;
	private PanelNuevoDescuento panelNuevoDescuento;

	/**
	 * Construye el panel de descuentos.
	 */
	public PanelDescuentos() {
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(245, 245, 245));
		cardLayout = new CardLayout();
		contenedor = new JPanel(cardLayout);
		contenedor.setOpaque(false);
		contenedor.add(construirVistaLista(), VISTA_LISTA);
		contenedor.add(construirVistaFormulario(), VISTA_FORMULARIO);
		this.add(contenedor, BorderLayout.CENTER);
		mostrarVista(VISTA_LISTA);
	}

	private JPanel construirVistaLista() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(15, 15, 10, 15));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);

		JLabel lblTitulo = new JLabel("Ofertas activas");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));

		JButton btnNuevo = new JButton("+ Nuevo Descuento");
		btnNuevo.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnNuevo.setBackground(new Color(34, 160, 70));
		btnNuevo.setForeground(Color.WHITE);
		btnNuevo.setOpaque(true);
		btnNuevo.setBorderPainted(false);
		btnNuevo.setFocusPainted(false);
		btnNuevo.setActionCommand("MOSTRAR_FORMULARIO");
		btnNuevo.addActionListener(this);

		cabecera.add(lblTitulo, BorderLayout.WEST);
		cabecera.add(btnNuevo, BorderLayout.EAST);

		panelTarjetas = new JPanel();
		panelTarjetas.setLayout(new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS));
		panelTarjetas.setOpaque(false);

		JScrollPane scroll = new JScrollPane(panelTarjetas);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(scroll, BorderLayout.CENTER);
		panel.add(construirPaginacion(), BorderLayout.SOUTH);

		refrescarLista();
		return panel;
	}

	private JPanel construirVistaFormulario() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setOpaque(false);

		panelNuevoDescuento = new PanelNuevoDescuento();
		panelNuevoDescuento.setControlador(this);

		JButton btnVolver = new JButton("← Volver a la lista");
		btnVolver.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnVolver.setBorderPainted(false);
		btnVolver.setContentAreaFilled(false);
		btnVolver.setFocusPainted(false);
		btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnVolver.setActionCommand("VOLVER_LISTA");
		btnVolver.addActionListener(this);

		panel.add(btnVolver, BorderLayout.NORTH);
		panel.add(panelNuevoDescuento, BorderLayout.CENTER);
		return panel;
	}

	private JPanel construirPaginacion() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
		panel.setOpaque(false);

		JButton btnPrimera = new JButton("<<");
		JButton btnAnterior = new JButton("<");
		lblPaginacion = new JLabel("Página 1");
		JButton btnSiguiente = new JButton(">");
		JButton btnUltima = new JButton(">>");

		for (JButton btn : new JButton[] { btnPrimera, btnAnterior, btnSiguiente, btnUltima }) {
			btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
			btn.setFocusPainted(false);
			btn.setForeground(new Color(0, 80, 180));
			btn.setBorderPainted(false);
			btn.setContentAreaFilled(false);
		}

		lblPaginacion.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblPaginacion.setForeground(new Color(0, 80, 180));

		btnPrimera.addActionListener(e -> {
			paginaActual = 0;
			refrescarLista();
		});
		btnAnterior.addActionListener(e -> {
			if (paginaActual > 0) {
				paginaActual--;
				refrescarLista();
			}
		});
		btnSiguiente.addActionListener(e -> {
			if ((paginaActual + 1) * DESCUENTOS_POR_PAGINA < contarDescuentosActivos()) {
				paginaActual++;
				refrescarLista();
			}
		});
		btnUltima.addActionListener(e -> {
			int total = contarDescuentosActivos();
			paginaActual = Math.max(0, (total - 1) / DESCUENTOS_POR_PAGINA);
			refrescarLista();
		});

		panel.add(btnPrimera);
		panel.add(btnAnterior);
		panel.add(lblPaginacion);
		panel.add(btnSiguiente);
		panel.add(btnUltima);
		return panel;
	}


	/**
	 * Refresca la lista de tarjetas con los descuentos activos de la pagina actual.
	 * Corrige la pagina actual si quedara fuera de rango tras eliminar descuentos.
	 */
	public void refrescarLista() {
		panelTarjetas.removeAll();

		List<Descuento> todos = Sistema.getInstancia().getDescuentos();
		Date ahora = new Date();
		List<Descuento> activos = new ArrayList<>();

		for (Descuento d : todos) {
			if (d.estaActivo(ahora)) {
				activos.add(d);
			}
		}

		int totalPaginas = activos.isEmpty() ? 1 : (int) Math.ceil(activos.size() / (double) DESCUENTOS_POR_PAGINA);
		if (paginaActual >= totalPaginas) {
			paginaActual = totalPaginas - 1;
		}

		if (activos.isEmpty()) {
			JLabel lblVacio = new JLabel("No hay descuentos activos en este momento.");
			lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 12));
			lblVacio.setForeground(Color.GRAY);
			lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
			panelTarjetas.add(Box.createVerticalStrut(20));
			panelTarjetas.add(lblVacio);
		} else {
			int inicio = paginaActual * DESCUENTOS_POR_PAGINA;
			int fin = Math.min(inicio + DESCUENTOS_POR_PAGINA, activos.size());

			for (int i = inicio; i < fin; i++) {
				Descuento d = activos.get(i);
				TarjetaDescuento tarjeta = new TarjetaDescuento(d);
				tarjeta.setListenerEliminar(ev -> {
					int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar este descuento?",
							"Confirmar eliminación", JOptionPane.YES_NO_OPTION);
					if (confirm == JOptionPane.YES_OPTION) {
						Sistema.getInstancia().getDescuentos().remove(d);
						refrescarLista();
					}
				});
				panelTarjetas.add(tarjeta);
				panelTarjetas.add(Box.createVerticalStrut(8));
			}
		}

		lblPaginacion.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
		panelTarjetas.revalidate();
		panelTarjetas.repaint();
	}

	private int contarDescuentosActivos() {
		Date ahora = new Date();
		int count = 0;
		for (Descuento d : Sistema.getInstancia().getDescuentos()) {
			if (d.estaActivo(ahora))
				count++;
		}
		return count;
	}

	private void mostrarVista(String vista) {
		cardLayout.show(contenedor, vista);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		switch (e.getActionCommand()) {
		case "MOSTRAR_FORMULARIO":
			mostrarVista(VISTA_FORMULARIO);
			break;
		case "VOLVER_LISTA":
			mostrarVista(VISTA_LISTA);
			break;
		case "PUBLICAR_DESCUENTO":
			boolean exito = panelNuevoDescuento.ejecutarPublicar();
			if (exito) {
				mostrarVista(VISTA_LISTA);
				refrescarLista();
				JOptionPane.showMessageDialog(this, "Descuento publicado correctamente.", "Publicado",
						JOptionPane.INFORMATION_MESSAGE);
			}
			break;
		}
	}
}
