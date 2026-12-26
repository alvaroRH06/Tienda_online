package productos;

import java.util.UUID;

import enums.TipoJuego;

/**
 * Representa un juego de mesa disponible en la tienda.
 * Incluye atributos especificos como numero de jugadores, rango de edad y tipo de juego.
 */
public class JuegoDeMesa extends ProductoTienda {
	private static final long serialVersionUID = 1L;	
	private int numeroJugadores;
    private String rangoEdad;
    private TipoJuego tipo;

    /**
     * Constructor de JuegoDeMesa.
     * 
     * @param ID identificador unico
     * @param nombre nombre del juego
     * @param descripcion descripcion del juego
     * @param foto ruta o URL de la foto
     * @param precio precio de venta
     * @param stock unidades disponibles
     * @param numeroJugadores numero maximo de jugadores
     * @param rangoEdad rango de edad recomendado
     * @param tipo tipo de juego (cartas, dados, tablero o miniaturas)
     */
    public JuegoDeMesa(UUID ID, String nombre, String descripcion, String foto, float precio, int stock, int numeroJugadores, String rangoEdad, TipoJuego tipo) {
        super(ID, nombre, descripcion, foto, precio, stock);
        this.setNumeroJugadores(numeroJugadores);
        this.setRangoEdad(rangoEdad);
        this.setTipo(tipo);
    }

    /** 
     * @return el numero de jugadores 
     */
	public int getNumeroJugadores() {
		return this.numeroJugadores;
	}

    /** 
     * @param numeroJugadores nuevo numero de jugadores 
     */
	public void setNumeroJugadores(int numeroJugadores) {
		this.numeroJugadores = numeroJugadores;
	}

    /** 
     * @return el rango de edad recomendado
     */
	public String getRangoEdad() {
		return this.rangoEdad;
	}

    /** 
     * @param rangoEdad nuevo rango de edad 
     */
	public void setRangoEdad(String rangoEdad) {
		this.rangoEdad = rangoEdad;
	}

    /** 
     * @return el tipo de juego 
     */
	public TipoJuego getTipo() {
		return this.tipo;
	}

    /** 
     * @param tipo nuevo tipo de juego 
     */
	public void setTipo(TipoJuego tipo) {
		this.tipo = tipo;
	}
}