package gestor;

import productos.Categoria;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.util.List;

/**
 * Panel del panel de control que permite al gestor gestionar las categorias del
 * sistema.
 *
 * CREAR: - Solo campo categoria relleno, crea la categoria si no existe ya. -
 * Campo categoria + campo subcategoria, crea la categoria si no existe, luego
 * crea la subcategoria dentro si tampoco existe. Si ya existen ambas, avisa.
 *
 * BORRAR: - Combo categoria seleccionado, combo subcategoria en "Ninguna",
 * borra la categoria entera con todas sus subcategorias mediante
 * Sistema.eliminarCategoria(). - Combo categoria + combo subcategoria
 * seleccionados, borra solo esa subcategoria de la categoria padre, sin tocar
 * el resto.
 *
 * Tras cada operacion exitosa se refresca la vista completa.
 */
public class PanelCategoriasGestor extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String SIN_SUBCATEGORIA = "— Ninguna (borrar categoría entera) —";
	private JTextField campoNuevoCategoria;
	private JTextField campoNuevoSubcategoria;
	private JButton btnCrear;
	private JComboBox<String> comboBorrarCategoria;
	private JComboBox<String> comboBorrarSubcategoria;
	private JButton btnBorrar;

	/**
	 * Construye el panel de gestion de categorias.
	 */
	public PanelCategoriasGestor() {
		this.setLayout(new BorderLayout(0, 15));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel titulo = new JLabel("Gestión de categorías de intercambio");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		titulo.setBorder(new EmptyBorder(0, 0, 5, 0));
		this.add(titulo, BorderLayout.NORTH);
		JPanel cuerpo = new JPanel();
		cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
		cuerpo.setOpaque(false);
		cuerpo.add(construirSeccionCrear());
		cuerpo.add(Box.createVerticalStrut(20));
		cuerpo.add(construirSeparador());
		cuerpo.add(Box.createVerticalStrut(20));
		cuerpo.add(construirSeccionBorrar());
		JScrollPane scroll = new JScrollPane(cuerpo);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		this.add(scroll, BorderLayout.CENTER);
		refrescarCombos();
	}


	/**
	 * Construye la seccion de creacion con los dos campos de texto y el boton
	 * verde.
	 */
	private JPanel construirSeccionCrear() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setOpaque(false);
		panel.setBorder(BorderFactory.createTitledBorder("Crear categoría / subcategoría"));
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Fila 1: campo categoria + boton crear
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.3;
		panel.add(new JLabel("Nombre de la categoría:"), gbc);

		campoNuevoCategoria = new JTextField();
		gbc.gridx = 1;
		gbc.weightx = 0.7;
		panel.add(campoNuevoCategoria, gbc);

		btnCrear = new JButton("Crear categoría");
		btnCrear.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnCrear.setBackground(new Color(34, 160, 70));
		btnCrear.setForeground(Color.WHITE);
		btnCrear.setOpaque(true);
		btnCrear.setBorderPainted(false);
		btnCrear.setFocusPainted(false);
		btnCrear.setActionCommand("CREAR_CATEGORIA");
		gbc.gridx = 2;
		gbc.weightx = 0.4;
		panel.add(btnCrear, gbc);

		// Fila 2: campo subcategoria (opcional)
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0.3;
		panel.add(new JLabel("Subcategoría (opcional):"), gbc);

		campoNuevoSubcategoria = new JTextField();
		gbc.gridx = 1;
		gbc.weightx = 0.7;
		panel.add(campoNuevoSubcategoria, gbc);

		JLabel nota = new JLabel("Dejar vacío para crear solo la categoría");
		nota.setFont(new Font("SansSerif", Font.ITALIC, 10));
		nota.setForeground(Color.GRAY);
		gbc.gridx = 2;
		gbc.weightx = 0.4;
		panel.add(nota, gbc);

		return panel;
	}

	/**
	 * Construye la seccion de borrado con los dos combos y el boton rojo.
	 */
	private JPanel construirSeccionBorrar() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setOpaque(false);
		panel.setBorder(BorderFactory.createTitledBorder("Borrar categoría / subcategoría"));
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Fila 1: combo de categoria padre + boton borrar
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.3;
		panel.add(new JLabel("Categoría:"), gbc);

		comboBorrarCategoria = new JComboBox<>();
		comboBorrarCategoria.setActionCommand("CAMBIO_CATEGORIA_BORRAR");
		comboBorrarCategoria.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				refrescarComboSubcategorias();
			}
		});
		gbc.gridx = 1;
		gbc.weightx = 0.7;
		panel.add(comboBorrarCategoria, gbc);

		btnBorrar = new JButton("Borrar Categoría");
		btnBorrar.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnBorrar.setBackground(new Color(200, 40, 40));
		btnBorrar.setForeground(Color.WHITE);
		btnBorrar.setOpaque(true);
		btnBorrar.setBorderPainted(false);
		btnBorrar.setFocusPainted(false);
		btnBorrar.setActionCommand("BORRAR_CATEGORIA");
		gbc.gridx = 2;
		gbc.weightx = 0.4;
		panel.add(btnBorrar, gbc);

		// Fila 2: combo de subcategoria
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0.3;
		panel.add(new JLabel("Subcategoría (opcional):"), gbc);

		comboBorrarSubcategoria = new JComboBox<>();
		gbc.gridx = 1;
		gbc.weightx = 0.7;
		panel.add(comboBorrarSubcategoria, gbc);

		JLabel nota = new JLabel("Sin subcategoría seleccionada → borra la categoría entera");
		nota.setFont(new Font("SansSerif", Font.ITALIC, 10));
		nota.setForeground(Color.GRAY);
		gbc.gridx = 2;
		gbc.weightx = 0.4;
		panel.add(nota, gbc);

		return panel;
	}

	/**
	 * Construye una linea separadora entre las dos secciones.
	 */
	private JSeparator construirSeparador() {
		JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
		sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
		sep.setAlignmentX(Component.LEFT_ALIGNMENT);
		return sep;
	}

	/**
	 * Ejecuta la logica de creacion segun los campos rellenos: - Solo categoria,
	 * crea la categoria si no existe. - Categoria + subcategoria, crea lo que
	 * falte y las vincula.
	 *
	 * Muestra un texto informando del resultado.
	 */
	public void ejecutarCrear() {
		String nombreCat = campoNuevoCategoria.getText().trim();
		String nombreSub = campoNuevoSubcategoria.getText().trim();

		if (nombreCat.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Debes introducir al menos el nombre de la categoría.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Sistema sis = Sistema.getInstancia();

		// Buscar o crear la categoria padre
		Categoria catPadre = buscarCategoria(nombreCat);
		if (catPadre == null) {
			catPadre = sis.crearCategoria(nombreCat, "");
			if (catPadre == null) {
				JOptionPane.showMessageDialog(this, "Error al crear la categoría.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}

		if (nombreSub.isEmpty()) {
			// Solo categoria, ya creada o ya existia
			JOptionPane.showMessageDialog(this, "Categoría \"" + nombreCat + "\" lista.", "Operación completada",
					JOptionPane.INFORMATION_MESSAGE);
		} else {
			// Crear subcategoria si no existe dentro de la categoria padre
			boolean yaExiste = catPadre.getSubcategorias().stream()
					.anyMatch(s -> s.getNombre().equalsIgnoreCase(nombreSub));

			if (yaExiste) {
				JOptionPane.showMessageDialog(this,
						"La subcategoría \"" + nombreSub + "\" ya existe dentro de \"" + nombreCat + "\".", "Ya existe",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// La subcategoria es una Categoria nueva que se vincula como hija
			Categoria subcat = buscarCategoria(nombreSub);
			if (subcat == null) {
				subcat = sis.crearCategoria(nombreSub, "");
			}
			catPadre.añadeSubcategoria(subcat);

			JOptionPane.showMessageDialog(this,
					"Subcategoría \"" + nombreSub + "\" creada dentro de \"" + nombreCat + "\".",
					"Operación completada", JOptionPane.INFORMATION_MESSAGE);
		}

		campoNuevoCategoria.setText("");
		campoNuevoSubcategoria.setText("");
		refrescarCombos();
	}

	/**
	 * Ejecuta la logica de borrado segun la seleccion de los combos: - Sin
	 * subcategoria seleccionada, borra la categoria entera (y sus subcategorias).
	 * - Con subcategoria, borra solo esa subcategoria de la categoria padre.
	 *
	 * Pide confirmacion antes de borrar.
	 */
	public void ejecutarBorrar() {
		String nombreCat = (String) comboBorrarCategoria.getSelectedItem();
		String nombreSub = (String) comboBorrarSubcategoria.getSelectedItem();

		if (nombreCat == null || nombreCat.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecciona una categoría para borrar.", "Nada seleccionado",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Categoria catPadre = buscarCategoria(nombreCat);
		if (catPadre == null) {
			JOptionPane.showMessageDialog(this, "No se encontró la categoría.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		boolean borrarEntera = (nombreSub == null || SIN_SUBCATEGORIA.equals(nombreSub));

		if (borrarEntera) {
			int confirm = JOptionPane.showConfirmDialog(this,
					"¿Seguro que quieres borrar la categoría \"" + nombreCat + "\" y todas sus subcategorías?\n"
							+ "Los productos que la tenian asignada perderán esta categoría.",
					"Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (confirm != JOptionPane.YES_OPTION)
				return;

			Sistema.getInstancia().eliminarCategoria(catPadre);
			JOptionPane.showMessageDialog(this, "Categoría \"" + nombreCat + "\" eliminada.", "Operación completada",
					JOptionPane.INFORMATION_MESSAGE);
		} else {
			Categoria subcatABorrar = catPadre.getSubcategorias().stream().filter(s -> s.getNombre().equals(nombreSub))
					.findFirst().orElse(null);

			if (subcatABorrar == null) {
				JOptionPane.showMessageDialog(this, "No se encontró la subcategoría.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this,
					"¿Seguro que quieres borrar la subcategoría \"" + nombreSub + "\" de \"" + nombreCat + "\"?",
					"Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (confirm != JOptionPane.YES_OPTION)
				return;

			catPadre.eliminaSubcategoria(subcatABorrar);
			JOptionPane.showMessageDialog(this,
					"Subcategoría \"" + nombreSub + "\" eliminada de \"" + nombreCat + "\".", "Operación completada",
					JOptionPane.INFORMATION_MESSAGE);
		}

		refrescarCombos();
	}

	/**
	 * Busca una categoria en el sistema por nombre exacto.
	 *
	 * @param nombre nombre a buscar
	 * @return la categoria si existe, null si no
	 */
	private Categoria buscarCategoria(String nombre) {
		for (Categoria c : Sistema.getInstancia().getCategorias()) {
			if (c.getNombre().equalsIgnoreCase(nombre)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * Refresca el combo de categorias padre con la lista actual del sistema, y
	 * luego actualiza el combo de subcategorias acorde a la seleccion.
	 */
	public void refrescarCombos() {
		String seleccionActual = (String) comboBorrarCategoria.getSelectedItem();

		comboBorrarCategoria.removeAllItems();
		for (Categoria c : Sistema.getInstancia().getCategorias()) {
			comboBorrarCategoria.addItem(c.getNombre());
		}

		// Restaurar seleccion si sigue existiendo
		if (seleccionActual != null) {
			comboBorrarCategoria.setSelectedItem(seleccionActual);
		}

		refrescarComboSubcategorias();
	}

	/**
	 * Refresca el combo de subcategorias segun la categoria padre seleccionada en
	 * el combo de borrado. Añade siempre la opcion "Ninguna" al principio para
	 * permitir borrar la categoria entera.
	 */
	private void refrescarComboSubcategorias() {
		comboBorrarSubcategoria.removeAllItems();
		comboBorrarSubcategoria.addItem(SIN_SUBCATEGORIA);

		String nombreCat = (String) comboBorrarCategoria.getSelectedItem();
		if (nombreCat == null)
			return;

		Categoria cat = buscarCategoria(nombreCat);
		if (cat == null)
			return;

		List<Categoria> subs = cat.getSubcategorias();
		for (Categoria sub : subs) {
			comboBorrarSubcategoria.addItem(sub.getNombre());
		}
	}

	/**
	 * Registra el controlador en los botones de este panel. El controlador
	 * distingue las acciones "CREAR_CATEGORIA" y "BORRAR_CATEGORIA". La logica real
	 * de crear y borrar esta en ejecutarCrear() y ejecutarBorrar(), que el
	 * controlador debe invocar segun el actionCommand recibido.
	 *
	 * @param controlador el ActionListener que gestionara las acciones
	 */
	public void setControlador(ActionListener controlador) {
		btnCrear.addActionListener(controlador);
		btnBorrar.addActionListener(controlador);
	}
}
