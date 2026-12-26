package cliente;

import java.awt.event.*;
import java.util.List;
import java.util.UUID;
import javax.swing.*;

import pedidos.Carrito;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC del panel de carrito. Gestiona la actualización de
 * cantidades, eliminación de productos y pago.
 */
public class ControladorCarrito implements ActionListener {

	private final PanelCarrito vista;
	private final Sistema sistema;
	private final Cliente cliente;

	public ControladorCarrito(PanelCarrito vista, Sistema sistema, Cliente cliente) {
		this.vista = vista;
		this.sistema = sistema;
		this.cliente = cliente;
		vista.setControlador(this);
	}

	public void recargar() {
		vista.actualizarVista(cliente.getCarritoCliente().getProductos());
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (PanelCarrito.CMD_PAGAR.equals(cmd)) {
			pagar();
		} else if (cmd.startsWith(PanelCarrito.CMD_ELIMINAR)) {
			eliminar(cmd.substring(PanelCarrito.CMD_ELIMINAR.length()));
		} else if (cmd.startsWith(PanelCarrito.CMD_AUMENTAR)) {
			cambiarCantidad(cmd.substring(PanelCarrito.CMD_AUMENTAR.length()), +1);
		} else if (cmd.startsWith(PanelCarrito.CMD_DISMINUIR)) {
			cambiarCantidad(cmd.substring(PanelCarrito.CMD_DISMINUIR.length()), -1);
		}
	}

	private void eliminar(String uuidStr) {
		ProductoCarrito pc = buscarEnCarrito(uuidStr);
		if (pc != null) {
			cliente.getCarritoCliente().eliminarProductoCarrito(pc);
		}
		recargar();
	}

	private void cambiarCantidad(String uuidStr, int delta) {
		Carrito carrito = cliente.getCarritoCliente();
		ProductoCarrito pc = buscarEnCarrito(uuidStr);
		if (pc == null)
			return;

		int nuevaCantidad = pc.getCantidad() + delta;
		if (nuevaCantidad <= 0) {
			carrito.eliminarProductoCarrito(pc);
			recargar();
			return;
		}

		ProductoTienda prod = pc.getProducto();

		carrito.eliminarProductoCarrito(pc);

		if (prod.getStock() < nuevaCantidad) {
			carrito.añadirProducto(new ProductoCarrito(prod, pc.getCantidad()));
			JOptionPane.showMessageDialog(
					vista, "<html>No hay suficiente stock disponible.<br>" + "Máximo que puedes pedir: <b>"
							+ prod.getStock() + " unidades</b>.</html>",
					"Stock insuficiente", JOptionPane.WARNING_MESSAGE);
			recargar();
			return;
		}

		carrito.añadirProducto(new ProductoCarrito(prod, nuevaCantidad));
		recargar();
	}

	private void pagar() {
		if (cliente.getCarritoCliente().getProductos().isEmpty()) {
			JOptionPane.showMessageDialog(vista, "El carrito esta vacio.", "Carrito vacio",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (cliente.getNumeroTarjeta() == null || cliente.getNumeroTarjeta().isEmpty()) {
			JOptionPane.showMessageDialog(vista, "No tienes una tarjeta registrada. Añadela desde tu perfil.",
					"Tarjeta requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(vista,
				"¿Confirmas el pago? El pedido quedara listo para recoger en tienda.", "Confirmar compra",
				JOptionPane.YES_NO_OPTION);
		if (confirm != JOptionPane.YES_OPTION)
			return;

		Pedido pedido = sistema.finalizarCompraCliente(cliente);
		if (pedido != null) {
			JOptionPane.showMessageDialog(vista,
					"<html><b>Compra realizada correctamente.</b><br>" + "Codigo de recogida: <b>"
							+ pedido.getCodigoRecogida() + "</b><br>"
							+ "Acude a la tienda con tu DNI para recoger el pedido.</html>",
					"Compra completada", JOptionPane.INFORMATION_MESSAGE);
			recargar();
		} else {
			JOptionPane.showMessageDialog(vista,
					"Error al procesar el pago. Comprueba tu tarjeta e intentalo de nuevo.", "Error de pago",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private ProductoCarrito buscarEnCarrito(String uuidStr) {
		try {
			UUID id = UUID.fromString(uuidStr);
			List<ProductoCarrito> items = cliente.getCarritoCliente().getProductos();
			for (ProductoCarrito pc : items) {
				if (pc.getProducto().getID().equals(id))
					return pc;
			}
		} catch (IllegalArgumentException ignored) {
		}
		return null;
	}
}
