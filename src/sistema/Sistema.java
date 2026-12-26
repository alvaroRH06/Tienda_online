package sistema;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;


import catalogos.CatalogoIntercambio;
import catalogos.CatalogoTienda;
import descuentos.Descuento;
import enums.ENotificaciones;
import enums.TipoEmpleado;
import estadisticas.PanelEstadisticas;
import notificaciones.Notificacion;
import notificaciones.NotificacionDescuento;
import pedidos.Pedido;
import productos.Categoria;
import productos.Producto;
import recomendaciones.GestorRecomendaciones;
import usuarios.Cliente;
import usuarios.Empleado;
import usuarios.Usuario;
import enums.EstadoPedido;
import notificaciones.NotificacionPedido;
import notificaciones.NotificacionCancelacionCarrito;
import intercambios.Intercambio;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;





public class Sistema implements Serializable{
	private static final long serialVersionUID = 1L;
	private static Sistema instancia;
	
    @SuppressWarnings("unused")
	private GestorRecomendaciones gestorRecomendaciones;
    @SuppressWarnings("unused")
	private CatalogoTienda catalogoTienda;
    @SuppressWarnings("unused")
	private CatalogoIntercambio catalogoIntercambio;
    private List<Categoria> categorias;
    private List<Producto> productos;
    private List<Notificacion> notificaciones;
    private List<Descuento> descuentos;
    private List<Pedido> pedidos;
    private List<Usuario> usuarios;
    @SuppressWarnings("unused")
	private PanelEstadisticas panelEstadisticas;
	private int contadorID; //para usuarios
	private List<Intercambio> intercambiosActivos; // Añade esto arriba con las otras listas
	
    private Sistema() {

        this.gestorRecomendaciones = GestorRecomendaciones.getInstancia();
        this.catalogoTienda = CatalogoTienda.getInstancia();
        this.catalogoIntercambio = CatalogoIntercambio.getInstancia();
        this.panelEstadisticas = PanelEstadisticas.getInstancia();
        this.categorias = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.notificaciones = new ArrayList<>();
        this.descuentos = new ArrayList<>();
        this.pedidos = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.contadorID = 1;
        this.intercambiosActivos = new ArrayList<>();
    }
    
    /**
     * Finaliza la compra del carrito de un cliente.
     * Cobra la tarjeta, genera el pedido, actualiza stock y lanza las notificaciones al empleado y al cliente.
     * * @param cliente El cliente que realiza la compra.
     * @return El pedido generado, o null si hubo un error en el pago o estaba vacío.
     */
    public Pedido finalizarCompraCliente(Cliente cliente) {
        if (cliente == null || cliente.getCarritoCliente() == null) {
            return null;
        }

        Pedido nuevoPedido = cliente.getCarritoCliente().realizarCompra(cliente, this.descuentos);

        if (nuevoPedido != null) {
            
            this.pedidos.add(nuevoPedido);
            cliente.añadirPedido(nuevoPedido);

            // Le paso false porque es para el cliente
            NotificacionPedido notiCliente = new NotificacionPedido(new Date(), nuevoPedido, false);
            cliente.crearNotificacion(notiCliente);
            
            //He creado otro metodo para subdividir todo un poco mas
            notificarEmpleadosNuevoPedido(nuevoPedido);

            return nuevoPedido;
        }

        return null; 
    }
    
    /**
     * Notifica a los empleados encargados de pedidos sobre una nueva compra.
     * @param nuevoPedido Pedido del que se les notifica a los empleados como 'nuevo'.
     */
    public void notificarEmpleadosNuevoPedido(Pedido nuevoPedido) {
        if (nuevoPedido == null) return;

        //Lo de siempre, le meto el true porque es el de empleado.
        NotificacionPedido notiEmpleado = new NotificacionPedido(new Date(), nuevoPedido, true);

        for (Usuario u : this.usuarios) {
            if (u instanceof Empleado) {
                Empleado emp = (Empleado) u;
                if (emp.getRoles() != null && emp.getRoles().contains(TipoEmpleado.Pedidos)) {
                    emp.crearNotificacion(notiEmpleado);
                }
            }
        }
    }
  
    /**
     * Recorre todos los clientes y limpia aquellos carritos cuya reserva haya expirado.
     */
    public void limpiarCarritosCaducados() {
        for (Usuario u : this.usuarios) {
            if (u instanceof Cliente) {
                Cliente c = (Cliente) u;
                
                // True significa que ha caducado, por tanto, le mando la noti de cancelacion.
                if (c.revisarYLimpiarCarrito()) {
                    NotificacionCancelacionCarrito notiCancelacion = new NotificacionCancelacionCarrito(new Date());
                    c.crearNotificacion(notiCancelacion);
                }
            }
        }
    }
    
    /**
     * Permite a un empleado autorizado actualizar el estado logístico de un pedido.
     * @param empleado Empleado que realiza la acción.
     * @param pedido Pedido a actualizar.
     * @param nuevoEstado Nuevo estado del pedido.
     * @return true si se actualizó correctamente, false en caso contrario.
     */
    public boolean actualizarEstadoPedido(Empleado empleado, Pedido pedido, EstadoPedido nuevoEstado) {
        if (empleado == null || pedido == null) {
            return false;
        }

        if (!empleado.getRoles().contains(TipoEmpleado.Pedidos)) {
            System.out.println("Error: El empleado no tiene permisos para gestionar pedidos.");
            return false;
        }

        boolean actualizado = pedido.actualizarEstadoPedido(nuevoEstado);
        if (!actualizado) {
            return false;
        }

        // Le meto un false como parametro para diferenciar la noti que le llega al empleado cuando se hace el pedido de la que le llega al cliente.
        NotificacionPedido nuevaNoti = new NotificacionPedido(new Date(), pedido, false);
        pedido.getComprador().crearNotificacion(nuevaNoti);

        return true;
    }

    /**
     * Proporciona acceso a la instancia única de Sistema.
     * @return La instancia de Sistema.
     */
    public static Sistema getInstancia() {
        if (instancia == null) {
            instancia = new Sistema();
        }
        return instancia;
    }
    
    /**
     * Crea un nuevo descuento y notifica a los clientes interesados.
     * @param nuevoDescuento El descuento a registrar.
     */
    public void crearDescuento(Descuento nuevoDescuento) {
    	if (nuevoDescuento == null || nuevoDescuento.getProductos() == null) {
    		return;
    	}
    	
    	Date inicioNuevo = nuevoDescuento.getFechaInicio();
        Date finNuevo = nuevoDescuento.getFechaFin();
        
        for (Descuento descExistente : this.descuentos) {
            Date inicioExistente = descExistente.getFechaInicio();
            Date finExistente = descExistente.getFechaFin();

            boolean fechasSolapadas = (inicioNuevo.compareTo(finExistente) <= 0) && (inicioExistente.compareTo(finNuevo) <= 0);

            if (fechasSolapadas) {
                for (Producto pNuevo : nuevoDescuento.getProductos()) {
                    if (descExistente.getProductos().contains(pNuevo)) {
                        System.out.println("Error: El producto '" + pNuevo.getNombre() + "' ya tiene otro descuento activo en esas fechas.");
                        return;
                    }
                }
            }
        }
        
        this.descuentos.add(nuevoDescuento);

        List<Categoria> categoriasAfectadas = new ArrayList<>();
        for (Producto p : nuevoDescuento.getProductos()) {
            if (p.getCategorias() != null) {
                for (Categoria cat : p.getCategorias()) {
                    if (!categoriasAfectadas.contains(cat)) {
                        categoriasAfectadas.add(cat);
                    }
                }
            }
        }

        for (Usuario u : this.usuarios) {
            if (u != null && u.getClass() == Cliente.class) {
                Cliente c = (Cliente) u;
                
                if (c.getPreferenciasNotificaciones() != null && 
                    c.getPreferenciasNotificaciones().contains(ENotificaciones.NotificacionesDescuentos)) {
                    
                    boolean clienteInteresado = false;
                    List<Categoria> interesesCliente = c.getCategoriasDeInteres();
                    
                    if (interesesCliente != null && !interesesCliente.isEmpty()) {
                        for (Categoria catAfectada : categoriasAfectadas) {
                            if (interesesCliente.contains(catAfectada)) {
                                clienteInteresado = true;
                                break; // He hecho que si le interesa una sola categoria al cliente entonces ya le vamos a notificar.
                            }
                        }
                    }
                    
                    if (clienteInteresado) {
                        NotificacionDescuento nuevaNoti = new NotificacionDescuento(new Date(), nuevoDescuento);
                        this.notificaciones.add(nuevaNoti);
                        c.crearNotificacion(nuevaNoti);
                    }
                }
            }
        }
    }
    
    public void registrarIntercambio(Intercambio i) {
        if (!this.intercambiosActivos.contains(i)) {
            this.intercambiosActivos.add(i);
        }
    }

    /**
     * Revisa todos los intercambios activos. 
     * Si llega la fecha, avisa al creador. Si pasan 7 días extra, lo cancela.
     */
    public void revisarIntercambiosCaducados() {
        java.time.LocalDate hoy = java.time.LocalDate.now();
        List<Intercambio> aBorrar = new ArrayList<>();

        for (Intercambio i : this.intercambiosActivos) {
            // Si ya se ha concretado, lo ignoramos y lo quitamos de la lista de vigilancia
            if (i.getIntercambioAceptado() != null) {
                aBorrar.add(i);
                continue;
            }

            // CASO 1: Han pasado más de 7 días de la fecha fin -> CANCELAR
            if (hoy.isAfter(i.getFechafin().plusDays(7))) {
                i.cancelarIntercambioAutomaticamente();
                
                notificaciones.NotificacionAvisoFinIntercambio noti = new notificaciones.NotificacionAvisoFinIntercambio(new Date(), i, true);
                this.notificaciones.add(noti);
                i.getDueño().crearNotificacion(noti);
                
                aBorrar.add(i); // Lo quitamos de activos
            } 
            // CASO 2: Ha llegado/pasado la fecha fin -> AVISAR (solo una vez)
            else if (hoy.isAfter(i.getFechafin()) || hoy.isEqual(i.getFechafin())) {
                if (!i.isAvisoCaducidadEnviado()) {
                    notificaciones.NotificacionAvisoFinIntercambio noti = new notificaciones.NotificacionAvisoFinIntercambio(new Date(), i, false);
                    this.notificaciones.add(noti);
                    i.getDueño().crearNotificacion(noti);
                    i.setAvisoCaducidadEnviado(true);
                }
            }
        }
        
        // Limpiamos los cancelados/aceptados
        this.intercambiosActivos.removeAll(aBorrar);
    }
    
    /**
     * Notifica a los clientes interesados cuando se publica un nuevo intercambio.
     * Filtra por preferencias de notificación y categorías de interés.
     * @param nuevoIntercambio El intercambio recién creado.
     */
    public void notificarNuevoIntercambio(Intercambio nuevoIntercambio) {
        if (nuevoIntercambio == null || nuevoIntercambio.getObjetoPrincipal() == null) return;

        List<Categoria> categoriasObjeto = nuevoIntercambio.getObjetoPrincipal().getCategorias();

        for (Usuario u : this.usuarios) {
            if (u != null && u.getClass() == Cliente.class) {
                Cliente c = (Cliente) u;

                // no avismaos al propio dueño del objeto
                if (c == nuevoIntercambio.getDueño()) continue;

                // comprobamos si tiene activadas las notificaciones de intercambios
                if (c.getPreferenciasNotificaciones() != null && 
                    c.getPreferenciasNotificaciones().contains(ENotificaciones.NotificacionesIntercambios)) {

                    boolean interesado = false;
                    List<Categoria> interesesCliente = c.getCategoriasDeInteres();

                    if (interesesCliente != null && categoriasObjeto != null) {
                        for (Categoria cat : categoriasObjeto) {
                            if (interesesCliente.contains(cat)) {
                                interesado = true;
                                break;
                            }
                        }
                    }

                    if (interesado) {
                        notificaciones.NotificacionNuevoIntercambio noti = 
                            new notificaciones.NotificacionNuevoIntercambio(new Date(), nuevoIntercambio);
                        this.notificaciones.add(noti);
                        c.crearNotificacion(noti);
                    }
                }
            }
        }
    }

    /** @return Lista global de productos en el sistema */
	public List<Producto> getProductos() {
		return productos;
	}
	
	/** @return Lista de todos los usuarios registrados */
	public List<Usuario> getUsuarios() {
		return usuarios;
	}
	
	/** @return Lista de todas las categorias */
	public List<Categoria> getCategorias() {
		return this.categorias;
	}

    /**
     * Cifra una contraseña con SHA-256.
     * 
     * @param contraseña contraseña en texto plano
     * @return la contraseña cifrada en hexadecimal
     */
    public static String cifrarContraseña(String contraseña) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(contraseña.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return contraseña;
        }
    }

    /**
     * Registra un nuevo cliente en el sistema.
     * Comprueba que el nombre de usuario sea unico y cifra la contraseña.
     * 
     * @param usuario nombre de usuario
     * @param contraseña contraseña en texto plano
     * @param DNI documento de identidad
     * @return el cliente creado, null si el nombre ya existe
     */
    public Cliente registrarCliente(String usuario, String contraseña, String DNI) {
        if (usuario == null || contraseña == null || DNI == null) {
            return null;
        }
        for (Usuario u : this.usuarios) {
            if (u.getUsuario().equals(usuario)) {
                return null;
            }
        }
        String contraseñaCifrada = cifrarContraseña(contraseña);
        Cliente nuevo = new Cliente(usuario, contraseñaCifrada, DNI, this.contadorID, new Date());
        this.contadorID++;
        this.usuarios.add(nuevo);
        return nuevo;
    }

    /**
     * Inicia sesion comprobando usuario y contraseña.
     * 
     * @param usuario nombre de usuario
     * @param contraseña contraseña en texto plano
     * @return el usuario si las credenciales son correctas, null si no
     */
    public Usuario iniciarSesion(String usuario, String contraseña) {
        if (usuario == null || contraseña == null) {
            return null;
        }
        String contraseñaCifrada = cifrarContraseña(contraseña);
        for (Usuario u : this.usuarios) {
            if (u.getUsuario().equals(usuario) && u.getContraseña().equals(contraseñaCifrada)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Da de alta un empleado en el sistema.
     * Solo puede hacerlo el gestor.
     * 
     * @param usuario nombre de usuario del empleado
     * @param contraseña contraseña asignada
     * @param DNI documento de identidad
     * @param tipo rol inicial del empleado
     * @return el empleado creado, null si el nombre ya existe
     */
    public Empleado darDeAltaEmpleado(String usuario, String contraseña, String DNI, TipoEmpleado tipo) {
        if (usuario == null || contraseña == null || DNI == null || tipo == null) {
            return null;
        }
        for (Usuario u : this.usuarios) {
            if (u.getUsuario().equals(usuario)) {
                return null;
            }
        }
        String contraseñaCifrada = cifrarContraseña(contraseña);
        Empleado nuevo = new Empleado(usuario, contraseñaCifrada, DNI, this.contadorID, new Date(), tipo);
        this.contadorID++;
        this.usuarios.add(nuevo);
        return nuevo;
    }

    /**
     * Elimina un empleado del sistema.
     * 
     * @param empleado empleado a eliminar
     * @return true si se elimino, false si no existia
     */
    public boolean eliminarEmpleado(Empleado empleado) {
        return this.usuarios.remove(empleado);
    }
    
    /**
     * Crea una nueva categoria en el sistema.
     * No la crea si ya existe una con el mismo nombre.
     * 
     * @param nombre nombre de la categoria
     * @param descripcion descripcion de la categoria
     * @return la categoria creada, null si ya existe
     */
    public Categoria crearCategoria(String nombre, String descripcion) {
        if (nombre == null || nombre.isEmpty()) {
            return null;
        }
        for (Categoria cat : this.categorias) {
            if (cat.getNombre().equals(nombre)) {
                return null;
            }
        }
        Categoria nueva = new Categoria(nombre, descripcion);
        this.categorias.add(nueva);
        return nueva;
    }

    /**
     * Elimina una categoria del sistema y la desvincula de todos sus productos.
     * 
     * @param categoria categoria a eliminar
     * @return true si se elimino, false si no existia
     */
    public boolean eliminarCategoria(Categoria categoria) {
        if (!this.categorias.contains(categoria)) {
            return false;
        }
        //desvincular la categoria de todos los productos que la tengan
        //no utilizo el for each ya que puede dar problemas, ademas, empezando desde el final tambien se evitan
        for (int i = categoria.getProductos().size() - 1; i >= 0; i--) {
            categoria.getProductos().get(i).eliminaCategoria(categoria);
        }
        this.categorias.remove(categoria);
        return true;
    }
    
    /**
     * Busca un cliente por su nombre de usuario.
     * 
     * @param nombre nombre de usuario a buscar
     * @return el cliente si existe, null si no
     */
    public Cliente buscarCliente(String nombre) {
        for (Usuario u : this.usuarios) {
            if (u instanceof Cliente && u.getUsuario().equals(nombre)) {
                return (Cliente) u;
            }
        }
        return null;
    }
    
    /**
     * Guarda el estado actual de la aplicacion en un archivo.
     * Coge el objeto Sistema (con todos sus datos) y lo escribe en el disco.
     * * @param nombre Nombre del fichero donde se guardaran los datos (ej: "datos.dat")
     */	public void guardarFichero(String nombre) {
		try {
			FileOutputStream archivo = new FileOutputStream(nombre);
			ObjectOutputStream salida = new ObjectOutputStream(archivo);
			salida.writeObject(this);
			salida.close();
			archivo.close();
			System.out.println("Sistema guardado en " + nombre);
		} catch (IOException e) {
			System.out.println("Error al guardar: " + e.getMessage());
		}
	}

	/**
     * Intenta recuperar los datos guardados desde un fichero.
     * Si el fichero existe, reconstruye el objeto Sistema con todo su contenido.
     * * @param nombre Nombre del fichero de datos a leer
     */	public static void cargarFichero(String nombre) {
		try {
			FileInputStream archivo = new FileInputStream(nombre);
			ObjectInputStream entrada = new ObjectInputStream(archivo);
			instancia = (Sistema) entrada.readObject();
			entrada.close();
			archivo.close();
			System.out.println("Datos cargados correctamente.");
		} catch (Exception e) {
			System.out.println("No se ha podido cargar el fichero, se crea un sistema nuevo.");
			instancia = getInstancia();
		}
	}
     
    public List<Descuento> getDescuentos(){
    	return this.descuentos;
    }

}
