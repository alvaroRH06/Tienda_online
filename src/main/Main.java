package main;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import catalogos.CatalogoIntercambio;
import catalogos.CatalogoTienda;
import descuentos.Descuento;
import descuentos.DescuentoFijoPorcentaje;
import enums.ENotificaciones;
import enums.EstadoObjeto;
import enums.EstadoPedido;
import enums.TipoEmpleado;
import enums.TipoJuego;
import estadisticas.PanelEstadisticas;
import intercambios.Intercambio;
import intercambios.Oferta;
import pedidos.Pedido;
import pedidos.ProductoCarrito;
import productos.Categoria;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.ObjetoIntercambio;
import productos.Pack;
import productos.Producto;
import productos.ProductoTienda;
import recomendaciones.GestorRecomendaciones;
import recomendaciones.RecomendacionAfinidad;
import recomendaciones.RecomendacionSimilitud;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Gestor;
import usuarios.Usuario;

public class Main {

	private static final String FICHERO_DATOS = "datos.dat";

	public static void main(String[] args) {

		Sistema.cargarFichero(FICHERO_DATOS);
		Sistema sistema = Sistema.getInstancia();

		boolean esPrimeraEjecucion = sistema.getUsuarios().isEmpty();

		if (!esPrimeraEjecucion) {
			restaurarSingletonCatalogo(sistema, "catalogoTienda", CatalogoTienda.class);
			restaurarSingletonCatalogo(sistema, "catalogoIntercambio", CatalogoIntercambio.class);
		}

		CatalogoTienda catalogoTienda = CatalogoTienda.getInstancia();
		CatalogoIntercambio catalogoIntercambio = CatalogoIntercambio.getInstancia();
		PanelEstadisticas estadisticas = PanelEstadisticas.getInstancia();
		GestorRecomendaciones recomendaciones = GestorRecomendaciones.getInstancia();

		System.out.println("[OK] Modulos Singleton inicializados.");

		if (esPrimeraEjecucion) {
			System.out.println("[INFO] Primera ejecucion: inicializando datos de prueba.");

			Categoria catJuegos = sistema.crearCategoria("Juegos de Mesa", "Juegos de tablero y cartas.");
			Categoria catComics = sistema.crearCategoria("Comics", "Novelas graficas y manga.");
			Categoria catFiguras = sistema.crearCategoria("Figuras", "Coleccionables y miniaturas.");

			Gestor gestor = new Gestor("admin", Sistema.cifrarContraseña("admin123"), "00000000A", 0, new Date());
			sistema.getUsuarios().add(gestor);

			@SuppressWarnings("unused")
			Empleado empVentas = sistema.darDeAltaEmpleado("juan_ventas", "pass", "11111111B", TipoEmpleado.Ventas);
			@SuppressWarnings("unused")
			Empleado empTasador = sistema.darDeAltaEmpleado("ana_tasadora", "pass", "22222222C",
					TipoEmpleado.Valoracion);
			Empleado empPedidos = sistema.darDeAltaEmpleado("luis_logistica", "pass", "33333333D",
					TipoEmpleado.Pedidos);

			Cliente cliente1 = sistema.registrarCliente("carlos_gamer", "clave1", "44444444E");
			cliente1.setNumeroTarjeta("1234567890123456");
			cliente1.añadirCategoriaInteres(catJuegos);
			cliente1.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesDescuentos);
			cliente1.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesIntercambios);

			Cliente cliente2 = sistema.registrarCliente("maria_comic", "clave2", "55555555F");
			cliente2.setNumeroTarjeta("6543210987654321");
			cliente2.añadirCategoriaInteres(catComics);
			cliente2.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesIntercambios);

			Cliente cliente3 = sistema.registrarCliente("pedro_figuras", "clave3", "66666666G");
			cliente3.setNumeroTarjeta("1111222233334444");

			Cliente cliente4 = sistema.registrarCliente("ana_pruebas", "clave4", "77777777H");
			cliente4.setNumeroTarjeta("9999888877776666");
			cliente4.añadirCategoriaInteres(catJuegos);
			cliente4.añadirCategoriaInteres(catFiguras);
			cliente4.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesIntercambios);
			cliente4.getPreferenciasNotificaciones().add(ENotificaciones.NotificacionesDescuentos);

			System.out.println("[OK] Usuarios registrados correctamente.");

			JuegoDeMesa catan = new JuegoDeMesa(UUID.randomUUID(), "Catan", "Juego de gestion.", "catan.png", 45.0f, 20,
					4, "+10", TipoJuego.tablero);
			catan.añadeCategoria(catJuegos);
			Comic batman = new Comic(UUID.randomUUID(), "Batman: Año Uno", "Clasico de DC.", "batman.png", 20.0f, 15,
					144, "Frank Miller", "DC Comics", 1987);
			batman.añadeCategoria(catComics);
			Figura funko = new Figura(UUID.randomUUID(), "Funko Pop Iron Man", "Figura vinilo.", "funko.png", 15.0f, 50,
					"Funko", "Vinilo", "10x5x5");
			funko.añadeCategoria(catFiguras);

			Pack packFrikismo = new Pack(UUID.randomUUID(), "Pack Iniciacion", "Juego + Comic", "pack.png", 0.0f, 10);
			packFrikismo.añadeProducto(catan);
			packFrikismo.añadeProducto(batman);
			packFrikismo.setPrecio(70.0f);
			packFrikismo.setPrecio(55.0f);

			catalogoTienda.altaProducto(packFrikismo);
			catalogoTienda.altaProducto(catan);
			catalogoTienda.altaProducto(batman);
			catalogoTienda.altaProducto(funko);

			System.out.println("[OK] Catalogo de tienda poblado con productos y packs.");

			Descuento dtoCatan = new DescuentoFijoPorcentaje(1L, new Date(),
					new Date(System.currentTimeMillis() + 86400000L), "10% Descuento en Catan", Arrays.asList(catan),
					10, false);
			sistema.crearDescuento(dtoCatan);
			ProductoCarrito pc1 = new ProductoCarrito(catan, 2);
			ProductoCarrito pc2 = new ProductoCarrito(funko, 1);
			if (cliente1.getCarritoCliente().añadirProducto(pc1) && cliente1.getCarritoCliente().añadirProducto(pc2)) {
				Pedido ped = sistema.finalizarCompraCliente(cliente1);
				if (ped != null) {
					sistema.actualizarEstadoPedido(empPedidos, ped, EstadoPedido.enPreparacion);
					sistema.actualizarEstadoPedido(empPedidos, ped, EstadoPedido.listo);
				}
			}

			ObjetoIntercambio objC2 = new ObjetoIntercambio(UUID.randomUUID(), "Catan Antiguo", "Edicion 1995",
					"catan_old.png", cliente2);
			objC2.añadeCategoria(catJuegos);
			cliente2.añadirProductoCartera(objC2, true);
			objC2.solicitarTasacion();
			objC2.realizarTasacion(30, EstadoObjeto.UsoLigero);
			catalogoIntercambio.altaProducto(objC2);

			Intercambio intercambioC2 = cliente2.publicarIntercambio(objC2, "Busco comics de Batman",
					LocalDate.now().plusDays(7));

			ObjetoIntercambio objC3 = new ObjetoIntercambio(UUID.randomUUID(), "Batman: The Killing Joke",
					"Primera edicion", "joke.png", cliente3);
			cliente3.añadirProductoCartera(objC3, true);
			objC3.solicitarTasacion();
			objC3.realizarTasacion(35, EstadoObjeto.Perfecto);
			catalogoIntercambio.altaProducto(objC3);

			Oferta ofertaC3 = new Oferta(cliente3, intercambioC2);
			ofertaC3.añadeObjeto(objC3);
			intercambioC2.añadeOferta(ofertaC3);
			cliente3.getOfertasRealizadas().add(ofertaC3);
			intercambioC2.aceptarOferta(ofertaC3);
			if (intercambioC2.getIntercambioAceptado() != null) {
				intercambioC2.getIntercambioAceptado().concretarFechaIntercambio(LocalDateTime.now().plusDays(2));
				intercambioC2.getIntercambioAceptado().añadirObservaciones("Todo correcto.");
				intercambioC2.getIntercambioAceptado().intercambioCompletado();
			}
			System.out.println("[OK] Flujos demo completados.");

		} else {
			System.out.println(
					"[INFO] Datos cargados desde " + FICHERO_DATOS + " — usuarios: " + sistema.getUsuarios().size()
							+ ", productos en catalogo: " + catalogoTienda.getProductos().size());
		}

		String rutaBase = System.getProperty("user.dir");
		String rutaArchivo = rutaBase + java.io.File.separator + "productos_prueba.txt";
		catalogoTienda.cargarStockDesdeFichero(rutaArchivo);
		System.out.println("[OK] CatalogoTienda: " + catalogoTienda.getProductos().size() + " productos.");

		List<Cliente> listaClientes = new ArrayList<>();
		List<Categoria> listaCategorias = sistema.getCategorias();
		for (Usuario u : sistema.getUsuarios()) {
			if (u instanceof Cliente)
				listaClientes.add((Cliente) u);
		}
		recomendaciones.añadirEstrategia(new RecomendacionAfinidad(listaCategorias));
		recomendaciones.añadirEstrategia(new RecomendacionSimilitud(listaClientes));
		System.out.println("[OK] Motor de recomendaciones configurado.");

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			System.out.println("[INFO] Guardando datos en " + FICHERO_DATOS + "...");
			Sistema.getInstancia().guardarFichero(FICHERO_DATOS);
			System.out.println("[OK] Datos guardados.");
		}, "shutdown-save"));

		final Sistema sistemaUI = sistema;
		javax.swing.SwingUtilities.invokeLater(() -> new navigation.MainWindow(sistemaUI).setVisible(true));
	}

	/**
	 * Restaura el campo estático 'instancia' del singleton de catálogo apuntándolo
	 * al objeto deserializado que está dentro del Sistema cargado. Esto es
	 * necesario porque los campos 'static' no se serializan: sin este paso,
	 * getInstancia() devolvería un catálogo vacío diferente al guardado.
	 */
	@SuppressWarnings("unchecked")
	private static <T> void restaurarSingletonCatalogo(Sistema sistema, String campoEnSistema,
			Class<T> claseSingleton) {
		try {
			Field fSistema = Sistema.class.getDeclaredField(campoEnSistema);
			fSistema.setAccessible(true);
			T catalogoCargado = (T) fSistema.get(sistema);

			if (catalogoCargado == null)
				return;

			Field fInstancia = claseSingleton.getDeclaredField("instancia");
			fInstancia.setAccessible(true);
			fInstancia.set(null, catalogoCargado);

			System.out.println("[OK] Singleton restaurado: " + claseSingleton.getSimpleName());

		} catch (Exception e) {
			System.err.println(
					"[WARN] No se pudo restaurar singleton " + claseSingleton.getSimpleName() + ": " + e.getMessage());
		}
	}
}
