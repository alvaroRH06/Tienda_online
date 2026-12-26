package empleado;

import util.FotoUtil;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import catalogos.CatalogoTienda;
import enums.TipoJuego;
import productos.Categoria;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.Pack;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Empleado;

/**
 * Controla la creación de productos y packs desde la vista de empleado.
 * Gestiona validaciones, categorías y carga de foto.
 */
public class ControladorNuevoProducto implements ActionListener {

    private final PanelNuevoProducto vista;
    private final Sistema sistema;
    private final CatalogoTienda catalogo;

    /**
     * Inicializa el controlador y prepara búsqueda dinámica para packs.
     */
    public ControladorNuevoProducto(PanelNuevoProducto vista, Sistema sistema,
            @SuppressWarnings("unused") Empleado empleado) {
        this.vista = vista;
        this.sistema = sistema;
        this.catalogo = CatalogoTienda.getInstancia();

        vista.setControlador(this);
        vista.cargarCategorias(sistema.getCategorias());

        //Cargar productos inicialmente en el buscador del pack
        vista.cargarProductosIniciales(catalogo.getProductos());

        //Registrar DocumentListener para filtrado dinámico
        vista.setDocumentListenerBuscador(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarProductosPack();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarProductosPack();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarProductosPack();
            }
        });
    }

    /**
     * Gestiona las acciones principales del formulario de nuevo producto.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
        case PanelNuevoProducto.CMD_TIPO_CAMBIO:
            vista.mostrarCamposTipo(vista.getTipoSeleccionado());
            break;
        case PanelNuevoProducto.CMD_BUSCAR_PACK:
            buscarProductosPack();
            break;
        case PanelNuevoProducto.CMD_AÑADIR_PACK:
            añadirProductoAlPack();
            break;
        case PanelNuevoProducto.CMD_QUITAR_PACK:
            quitarProductoDelPack();
            break;
        case PanelNuevoProducto.CMD_SUBIR:
            subirProducto();
            break;
        default:
            break;
        }
    }

    //Búsqueda y filtrado de productos para los packs

    /**
     * Filtra productos del catálogo para mostrarlos en el buscador de packs.
     */
    private void filtrarProductosPack() {
        String texto = vista.getTextoBuscadorPack().toLowerCase();
        List<ProductoTienda> todos = catalogo.getProductos();
        List<ProductoTienda> filtrados = new ArrayList<>();

        if (texto.isEmpty()) {
            // Si el buscador está vacío, mostrar todos
            filtrados.addAll(todos);
        } else {
            // Filtrar por coincidencia
            for (ProductoTienda p : todos) {
                if (p.getNombre().toLowerCase().contains(texto)) {
                    filtrados.add(p);
                }
            }
        }

        vista.actualizarResultadosBusqueda(filtrados);
    }

    /**
     * Ejecuta la búsqueda manual de productos para packs.
     */
    private void buscarProductosPack() {
        String texto = vista.getTextoBuscadorPack();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(vista,
                    "Escribe un nombre para buscar productos. Si dejas vacío, verás todos.", "Búsqueda",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        filtrarProductosPack();
    }

    /**
     * Añade al pack el producto seleccionado en los resultados.
     */
    private void añadirProductoAlPack() {
        ProductoTienda p = vista.getProductoSeleccionadoResultado();
        if (p == null) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto de los resultados.",
                    "Producto no seleccionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        vista.añadirProductoAlPack(p);
    }

    /**
     * Quita del pack el producto seleccionado de la lista.
     */
    private void quitarProductoDelPack() {
        int idx = vista.getSelectedIndexPack();
        if (idx < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto de la lista para eliminar.",
                    "Nada seleccionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        vista.quitarProductoDelPackPorIndice(idx);
    }

    /**
     * Valida datos generales y decide si subir un pack o un producto normal.
     */
    private void subirProducto() {
        String nombre = vista.getNombre();
        String desc = vista.getDescripcion();
        String uStr = vista.getUnidades();
        String pStr = vista.getPrecio();

        if (nombre.isEmpty() || uStr.isEmpty() || pStr.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Rellena los campos obligatorios: nombre, unidades y precio.",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int stock;
        float precio;
        try {
            stock = Integer.parseInt(uStr);
            precio = Float.parseFloat(pStr.replace(",", "."));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Unidades debe ser un entero y precio un número decimal.",
                    "Formato incorrecto", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (vista.esPack()) {
            subirPack(nombre, desc, precio, stock);
        } else {
            subirProductoNormal(nombre, desc, precio, stock);
        }
    }

    /**
     * Crea y guarda un pack validando su composición y precio.
     */
    private void subirPack(String nombre, String desc, float precio, int stock) {
        List<ProductoTienda> productosEnPack = vista.getProductosEnPack();
        if (productosEnPack.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Añade al menos un producto al pack antes de guardar.", "Pack vacío",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar que el precio sea menor que la suma de los prod. del pack
        float sumaComponentes = 0f;
        for (ProductoTienda p : productosEnPack) {
            sumaComponentes += p.getPrecio();
        }

        if (precio >= sumaComponentes) {
            JOptionPane.showMessageDialog(vista,
                    "El precio del pack (€" + String.format("%.2f", precio) + ")"
                            + " debe ser menor que la suma de sus componentes (€"
                            + String.format("%.2f", sumaComponentes) + ").",
                    "Precio inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UUID id = UUID.randomUUID();
        Pack pack = new Pack(id, nombre, desc, resolverFoto(id), precio, stock);
        for (ProductoTienda p : productosEnPack) {
            pack.añadeProducto(p);
        }

        // Asignamos categorías
        List<String> cats = vista.getCategoriasSeleccionadas();
        for (String nombreCat : cats) {
            for (Categoria c : sistema.getCategorias()) {
                if (c.getNombre().equals(nombreCat)) {
                    pack.añadeCategoria(c);
                    break;
                }
            }
        }

        catalogo.altaProducto(pack);
        JOptionPane.showMessageDialog(vista, "Pack «" + nombre + "» subido al catálogo correctamente.", "Pack creado",
                JOptionPane.INFORMATION_MESSAGE);

        vista.limpiarFormulario();
        vista.cargarCategorias(sistema.getCategorias());
    }

    /**
     * Crea y guarda un producto normal del tipo seleccionado.
     */
    private void subirProductoNormal(String nombre, String desc, float precio, int stock) {
        String tipo = vista.getTipoSeleccionado();
        ProductoTienda nuevo = construirProducto(tipo, nombre, desc, precio, stock);
        if (nuevo == null)
            return;

        List<String> nombresCats = vista.getCategoriasSeleccionadas();
        for (String nombreCat : nombresCats) {
            for (Categoria c : sistema.getCategorias()) {
                if (c.getNombre().equals(nombreCat)) {
                    nuevo.añadeCategoria(c);
                    break;
                }
            }
        }

        catalogo.altaProducto(nuevo);
        JOptionPane.showMessageDialog(vista, "Producto «" + nombre + "» subido al catálogo correctamente.",
                "Producto creado", JOptionPane.INFORMATION_MESSAGE);

        vista.limpiarFormulario();
        vista.cargarCategorias(sistema.getCategorias());
    }

    /**
     * Construye el producto concreto según el tipo indicado en la vista.
     */
    private ProductoTienda construirProducto(String tipo, String nombre, String desc, float precio, int stock) {
        UUID id = UUID.randomUUID();
        // Copiar la foto a foto/PROD_<uuid>.<ext> antes de construir el producto
        String foto = resolverFoto(id);
        try {
            switch (tipo) {
            case "Comic": {
                String pags = vista.getPaginas();
                String anyo = vista.getAño();
                if (pags.isEmpty() || vista.getAutor().isEmpty() || vista.getEditorial().isEmpty() || anyo.isEmpty()) {
                    JOptionPane.showMessageDialog(vista,
                            "Completa los campos del cómic: páginas, autor, editorial y año.", "Campos incompletos",
                            JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                return new Comic(id, nombre, desc, foto, precio, stock, Integer.parseInt(pags), vista.getAutor(),
                        vista.getEditorial(), Integer.parseInt(anyo));
            }
            case "Figura": {
                if (vista.getMarca().isEmpty() || vista.getMaterial().isEmpty() || vista.getDimensiones().isEmpty()) {
                    JOptionPane.showMessageDialog(vista,
                            "Completa los campos de la figura: marca, material y dimensiones.", "Campos incompletos",
                            JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                return new Figura(id, nombre, desc, foto, precio, stock, vista.getMarca(), vista.getMaterial(),
                        vista.getDimensiones());
            }
            case "Juego de Mesa": {
                if (vista.getJugadores().isEmpty() || vista.getRangoEdad().isEmpty()) {
                    JOptionPane.showMessageDialog(vista, "Completa los campos del juego: jugadores y rango de edad.",
                            "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                TipoJuego tj = TipoJuego.valueOf(vista.getTipoJuego());
                return new JuegoDeMesa(id, nombre, desc, foto, precio, stock, Integer.parseInt(vista.getJugadores()),
                        vista.getRangoEdad(), tj);
            }
            default:
                return null;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Revisa los campos numéricos del tipo de producto.",
                    "Formato incorrecto", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Resuelve la ruta de foto del producto, guardándola en almacenamiento local.
     */
    private String resolverFoto(UUID id) {
        String ruta = vista.getRutaFoto();
        if (ruta.isEmpty())
            return "";
        String guardada = FotoUtil.guardarFoto(new File(ruta), "PROD_", id.toString());
        return guardada != null ? guardada : ruta;
    }
}