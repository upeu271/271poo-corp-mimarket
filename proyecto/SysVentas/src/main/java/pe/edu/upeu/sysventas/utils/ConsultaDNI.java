package pe.edu.upeu.sysventas.utils;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.edu.upeu.sysventas.dto.PersonaDto;

import java.io.IOException;

/**
 * Consulta los nombres asociados a un DNI en un servicio web externo.
 *
 * Tratamiento responsable (Ley 29733 de Protección de Datos Personales):
 *  - Se consulta SOLO con el consentimiento del cliente y para emitir su comprobante (finalidad).
 *  - Se guardan únicamente los datos necesarios (DNI y nombres): minimización.
 *  - No se registra el DNI en los logs.
 *  - En producción usa un proveedor autorizado (API con token y contrato),
 *    no la lectura de páginas de terceros.
 */
public class ConsultaDNI {

    private static final Logger LOG = LoggerFactory.getLogger(ConsultaDNI.class);
    private static final String URL = "https://eldni.com/pe/buscar-datos-por-dni";

    /** @return los datos de la persona o null si no se encontró o no hay conexión. */
    public PersonaDto consultarDNI(String dni) {
        try {
            // 1) GET: la página entrega un token anti-CSRF (_token) y una cookie de sesión
            Connection.Response getResponse = Jsoup.connect(URL)
                    .timeout(5000)
                    .method(Connection.Method.GET)
                    .execute();
            Document doc = getResponse.parse();
            String token = doc.select("input[name=_token]").attr("value");

            // 2) POST con el DNI, el token y la misma sesión
            Connection.Response postResponse = Jsoup.connect(URL)
                    .timeout(5000)
                    .cookies(getResponse.cookies())
                    .data("_token", token)
                    .data("dni", dni)
                    .method(Connection.Method.POST)
                    .ignoreContentType(true)
                    .execute();

            // 3) Leer la primera fila de la tabla de resultados
            Element fila = Jsoup.parse(postResponse.body()).select("table tbody tr").first();
            if (fila == null) {
                return null;
            }
            Elements celdas = fila.select("td");
            PersonaDto persona = new PersonaDto();
            persona.setDni(celdas.get(0).text());
            persona.setNombre(celdas.get(1).text());
            persona.setApellidoPaterno(celdas.get(2).text());
            persona.setApellidoMaterno(celdas.get(3).text());
            return persona;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Servicio de consulta de DNI no disponible: {}", e.getMessage());
            return null;
        }
    }
}
