package cliente;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import intercambios.Intercambio;

/**
 * Registro en memoria que vincula el UUID de un ObjetoIntercambio con el
 * Intercambio publicado sobre él en la sesión actual. Se consulta desde
 * ControladorCartera y ControladorIntercambios.
 */
public class IntercambioRegistro {

	private static final Map<UUID, Intercambio> REGISTRO = new HashMap<>();

	private IntercambioRegistro() {
	}

	public static void registrar(UUID objetoId, Intercambio intercambio) {
		REGISTRO.put(objetoId, intercambio);
	}

	public static Intercambio buscar(UUID objetoId) {
		return REGISTRO.get(objetoId);
	}

	public static void eliminar(UUID objetoId) {
		REGISTRO.remove(objetoId);
	}
}
