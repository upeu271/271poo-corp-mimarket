package pe.edu.upeu.sysventas.dto;

import lombok.Data;

/**
 * Sesión activa (patrón Singleton): existe un único objeto con los datos del usuario
 * que inició sesión, accesible desde cualquier parte con SessionManager.getInstance().
 */
@Data
public class SessionManager {
    private static SessionManager instance;

    private Long userId;
    private String userName;
    private String userPerfil;

    private SessionManager() {          // nadie puede hacer "new SessionManager()"
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public boolean haySesion() {
        return userId != null;
    }

    /** Cierra la sesión: borra los datos del usuario. */
    public void cerrarSesion() {
        userId = null;
        userName = null;
        userPerfil = null;
    }
}
