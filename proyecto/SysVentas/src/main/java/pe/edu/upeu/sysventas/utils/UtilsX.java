package pe.edu.upeu.sysventas.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Utilidades generales: carga de textos por idioma (internacionalización). */
public class UtilsX {

    /**
     * Lee /i18n/idiomas-XX.properties desde el classpath (funciona también dentro del instalador).
     * Si el idioma no existe, usa español.
     */
    public Properties detectLanguage(String idioma) {
        Properties textos = new Properties();
        String ruta = "/i18n/idiomas-" + idioma + ".properties";
        InputStream in = getClass().getResourceAsStream(ruta);
        if (in == null) {
            in = getClass().getResourceAsStream("/i18n/idiomas-es.properties");
        }
        try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            textos.load(reader);           // Reader UTF-8: tildes y ñ se leen bien
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ruta, e);
        }
        return textos;
    }
}
