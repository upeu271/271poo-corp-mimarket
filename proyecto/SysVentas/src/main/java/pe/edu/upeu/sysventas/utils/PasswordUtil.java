package pe.edu.upeu.sysventas.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Contraseñas protegidas con hash SHA-256 + "sal" aleatoria.
 * En la base se guarda "sal$hash" (ambos en Base64), nunca la clave en texto plano.
 * Nota: en producción se prefieren algoritmos lentos (bcrypt, Argon2); SHA-256 con sal
 * basta para entender la idea sin agregar dependencias.
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Genera el valor a guardar en la columna "clave". */
    public static String hashear(String clave) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        String salB64 = Base64.getEncoder().encodeToString(sal);
        return salB64 + "$" + sha256(salB64 + clave);
    }

    /** Compara la clave escrita con el valor guardado, sin "deshacer" el hash. */
    public static boolean verificar(String claveEscrita, String guardado) {
        if (claveEscrita == null || guardado == null || !guardado.contains("$")) {
            return false;
        }
        int corte = guardado.indexOf('$');
        String sal = guardado.substring(0, corte);
        String hashGuardado = guardado.substring(corte + 1);
        String esperado = sha256(sal + claveEscrita);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                hashGuardado.getBytes(StandardCharsets.UTF_8));   // comparación en tiempo constante
    }

    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /** Utilidad para generar el hash de un usuario semilla: java PasswordUtil admin123 */
    public static void main(String[] args) {
        System.out.println(hashear(args.length > 0 ? args[0] : "admin123"));
    }
}
