package navigation;

import sistema.Sistema;
import usuarios.Usuario;

/**
 * Esta interfaz sirve para avisar cuando el login sale bien.
 * Así se puede cambiar de pantalla desde fuera del panel de login.
 */
public interface LoginCallback {
    /**
     * Se llama justo después de un inicio de sesión correcto.
     */
    void onLoginSuccess(Usuario usuario, Sistema sistema);
}