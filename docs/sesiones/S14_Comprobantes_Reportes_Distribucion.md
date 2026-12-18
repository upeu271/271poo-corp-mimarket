# S14 - Comprobantes, reportes y distribución

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Y todo lo que hacéis, sea de palabra o de hecho, hacedlo todo en el nombre del Señor Jesús» (Colosenses 3:17, RVR1960).

[🧩 Abrir la explicación interactiva de S14](../interactivo/s14/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Una venta sin comprobante no está terminada, y un dueño de negocio sin reportes no sabe cómo le va. En esta última sesión de contenido, `SysVentas` genera el **comprobante en PDF** con vista previa al terminar cada venta (y lo imprime si hay una ticketera), ofrece **reportes con filtros** (ventas por periodo, inventario valorizado) y se **empaqueta** como una aplicación que doña Rosa puede abrir con doble clic, sin instalar Java ni IntelliJ.

### 1.2 Índice

1. Generación de documentos PDF con OpenPDF (tablas, fuentes, alineación).
2. Visualización de PDF dentro de JavaFX con PDFBox.
3. Concurrencia en JavaFX: `Task`, hilos de fondo y `Platform.runLater`.
4. Reportes declarativos: patrón Builder y consultas de agregación.
5. Impresión térmica ESC/POS (opcional, sin romper la venta si no hay impresora).
6. Distribución: `mvn package`, `jpackage` y datos en la carpeta del usuario.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Construir** consultas y filtros sobre el flujo principal y **presentar** resultados consistentes.
- **Distribuir** el sistema como aplicación ejecutable para el usuario final.

### 1.4 Producto de sesión

`SysVentas` final: tras cada venta se muestra el comprobante PDF (boleta o factura) con sus totales; menú **Reporte** con *Reporte de Ventas* (por fechas, tipo y cliente; solo ventas registradas) e *Inventario de Productos* (agrupado por categoría); y la aplicación empaquetada en `MiMarket/MiMarket.exe`.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva: simulador "hilo de la interfaz vs. hilo de fondo". | Explicación interactiva de S14. |
| Clase presencial | Integración de componentes ya construidos + empaquetado en vivo. | Pasos 3.1 a 3.8 de esta guía. |
| Evaluación formativa | Prueba en una computadora sin IntelliJ: ¿abre tu aplicación? | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la ventana congelada

Un sistema generaba su reporte mensual **en el mismo hilo** que dibuja la interfaz. Durante 20 segundos la ventana quedaba en blanco con el mensaje *"No responde"*; los usuarios, impacientes, la cerraban a la fuerza y perdían lo que estaban haciendo. El reporte funcionaba; la experiencia, no.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S11, ¿qué datos de la venta debería mostrar el comprobante?
2. En S13, ¿qué perfil debería ver los reportes?

**Comprensión**

1. ¿Por qué una operación lenta no debería ejecutarse en el hilo de la interfaz?
2. Si el programa se instala en `C:\Program Files`, ¿dónde debería guardar su base de datos?

### 1.7 Ubicación en el curso

- Unidad: U3 - Proyecto Integrador de Aplicación de Escritorio.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: sistema funcional orientado a objetos integrado para un proceso de negocio.
- Avance del producto en esta sesión: **sistema completo y distribuible**.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S13 · Acceso, sesión y personalización"] --> B["S14 · Comprobantes, reportes y distribución<br/>(PDF, reportes, jpackage)"]
    B --> C["S15 · Evaluación U3"]
    C --> D["S16 · Continuación de la evaluación"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Componentes nuevos**

```mermaid
flowchart LR
    subgraph Venta
      VC[VentaController] --> VS["VentaServiceImp.generarComprobante"]
      VS --> CB["dto/comprobante<br/>Comprobante, ItemComprobante"]
      CB --> MCC[MainComprobanteController] --> CV["comprob/ComprobanteView<br/>+ ComprobantePdfService"]
      CB --> PR["print() ESC/POS<br/>(opcional)"]
    end
    subgraph Reportes
      RC[ReporteController] --> RP["reporte/ReportePanel<br/>(filtros + visor)"]
      RS[ReporteServiceImp] -- "Reporte (Builder)" --> RP
      RS --> RR[ReporteRepository]
      RP --> RPDF["ReportePdf (OpenPDF)"] --> PV["PdfVisorPane (PDFBox)"]
    end
```

### 2.2 Del objeto al documento

El comprobante es un **DTO** (`Comprobante`) armado por el servicio a partir de la `Venta`: emisor, tipo (boleta/factura), serie–número, cliente, ítems y totales en `BigDecimal`. Separar el **dato** (DTO) del **formato** (PDF, ticket) permite imprimir el mismo comprobante en dos medios sin duplicar cálculos.

!!! warning "Datos del emisor"
    Los datos del emisor (RUC `20123456789`, *MiMarket E.I.R.L.*) son **ficticios**. Un comprobante electrónico válido ante SUNAT requiere firma digital y envío a un OSE/SUNAT: está fuera del alcance del curso.

### 2.3 Concurrencia en JavaFX

```java
Task<byte[]> tarea = new Task<>() {
    @Override protected byte[] call() {          // hilo de FONDO: trabajo pesado
        return ReportePdf.generar(reporte, filtros);
    }
};
tarea.setOnSucceeded(e -> visor.mostrar(tarea.getValue()));   // hilo de la INTERFAZ
new Thread(tarea, "reporte-gen").start();
```

Regla de oro: **solo el hilo de JavaFX toca los controles**. El trabajo pesado va en un `Task`; el resultado vuelve en `setOnSucceeded` (o con `Platform.runLater`).

### 2.4 Reportes declarativos

Un reporte se **describe** con un Builder (título, filtros, columnas, totales, agrupación, origen de datos) y un componente genérico (`ReportePanel`) hace el resto: arma el formulario de filtros, ejecuta la consulta, genera el PDF y lo muestra. Agregar un reporte nuevo = describirlo, no programar otra pantalla.

```java
Reporte.nuevo("Reporte de Ventas")
    .rangoFechas(hoy.withDayOfMonth(1), hoy)
    .parametro(ParametroReporte.lista("tipo", "Tipo de documento", List.of("Todos", "Factura", "Boleta")))
    .columna(ColumnaReporte.moneda("Total", 1.5f).sumar())
    .datos(p -> reporteRepository.ventasPorFecha(...))
    .build();
```

Consistencia: el reporte de ventas **solo** suma ventas `REGISTRADA`; una venta anulada (S11) no infla los totales.

### 2.5 Distribución

```mermaid
flowchart LR
    A["mvn clean package"] --> B["target/dist/<br/>SysVentas-1.0-SNAPSHOT.jar<br/>+ 26 librerías"]
    B --> C["jpackage --type app-image"]
    C --> D["MiMarket/<br/>MiMarket.exe + runtime Java"]
    D --> E["(opcional) --type msi/exe<br/>requiere WiX en Windows"]
```

`jpackage` (incluido en el JDK) empaqueta la aplicación **con su propio runtime de Java**: el usuario no necesita instalar nada. Y como un programa instalado no puede escribir en su carpeta de instalación, la base de datos pasa a la carpeta del usuario: `~/mimarket/sysventas.mv.db`.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** agregar comprobantes y reportes, y empaquetar `SysVentas` (Producto de la sesión en 1.4).

**Propósito de la actividad:** cerrar el ciclo de negocio y entregar un producto usable por el cliente.

**Orientaciones metodológicas:** los componentes de PDF y reportes son grandes y genéricos: **cópialos** (están completos en la guía), lee sus comentarios y concéntrate en cómo se **usan** desde el servicio y el controlador.

**Actividades para realizar:**

- **3.1** Agregar las dependencias y actualizar el módulo.
- **3.2** Crear el comprobante (DTO) y generarlo en el servicio de venta.
- **3.3** Crear el componente de comprobante y su visor.
- **3.4** Mostrar (e imprimir) el comprobante al registrar la venta.
- **3.5** Crear el componente de reportes.
- **3.6** Crear el repositorio, el servicio y la pantalla de reportes.
- **3.7** Registrar en el contenedor y el menú; probar.
- **3.8** Empaquetar la aplicación.

### 3.1 Agregar las dependencias y actualizar el módulo

- [ ] Crea la rama `s14-comprobantes-reportes`.
- [ ] Agrega al `pom.xml`, después de `jsoup`:

```xml title="pom.xml (fragmento)"
        <!-- S14 · Comprobantes y reportes: PDF (OpenPDF), visor (PDFBox) e impresora térmica (ESC/POS) -->
        <dependency>
            <groupId>com.github.librepdf</groupId>
            <artifactId>openpdf</artifactId>
            <version>2.0.3</version>
        </dependency>
        <dependency>
            <groupId>org.apache.pdfbox</groupId>
            <artifactId>pdfbox</artifactId>
            <version>3.0.4</version>
        </dependency>
        <dependency>
            <groupId>com.github.anastaciocintra</groupId>
            <artifactId>escpos-coffee</artifactId>
            <version>4.1.0</version>
        </dependency>
```

??? example "`pom.xml` completo de S14 (ya incluye los plugins de distribución del paso 3.8; puedes reemplazar el tuyo por este)"
    ```xml title="pom.xml"
    <?xml version="1.0" encoding="UTF-8"?>
    <project xmlns="http://maven.apache.org/POM/4.0.0"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
        <modelVersion>4.0.0</modelVersion>

        <groupId>pe.edu.upeu</groupId>
        <artifactId>SysVentas</artifactId>
        <version>1.0-SNAPSHOT</version>
        <name>SysVentas</name>

        <properties>
            <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
            <maven.compiler.release>21</maven.compiler.release>
            <javafx.version>21.0.6</javafx.version>
            <lombok.version>1.18.46</lombok.version>
        </properties>

        <dependencies>
            <!-- Interfaz gráfica -->
            <dependency>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-controls</artifactId>
                <version>${javafx.version}</version>
            </dependency>
            <dependency>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-fxml</artifactId>
                <version>${javafx.version}</version>
            </dependency>
            <!-- Menos código repetitivo: getters, setters, builder... -->
            <dependency>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>${lombok.version}</version>
                <scope>provided</scope>
            </dependency>
            <!-- S9 · Persistencia: base de datos H2, pool de conexiones y logging -->
            <dependency>
                <groupId>com.h2database</groupId>
                <artifactId>h2</artifactId>
                <version>2.4.240</version>
            </dependency>
            <dependency>
                <groupId>com.zaxxer</groupId>
                <artifactId>HikariCP</artifactId>
                <version>6.3.0</version>
            </dependency>
            <!-- S10 · Validación declarativa (Bean Validation) -->
            <dependency>
                <groupId>org.hibernate.validator</groupId>
                <artifactId>hibernate-validator</artifactId>
                <version>8.0.3.Final</version>
            </dependency>
            <dependency>
                <groupId>org.glassfish.expressly</groupId>
                <artifactId>expressly</artifactId>
                <version>5.0.0</version>
            </dependency>
            <!-- S11 · Consumo de un servicio web (consulta de DNI) -->
            <dependency>
                <groupId>org.jsoup</groupId>
                <artifactId>jsoup</artifactId>
                <version>1.18.1</version>
            </dependency>
            <!-- S14 · Comprobantes y reportes: PDF (OpenPDF), visor (PDFBox) e impresora térmica (ESC/POS) -->
            <dependency>
                <groupId>com.github.librepdf</groupId>
                <artifactId>openpdf</artifactId>
                <version>2.0.3</version>
            </dependency>
            <dependency>
                <groupId>org.apache.pdfbox</groupId>
                <artifactId>pdfbox</artifactId>
                <version>3.0.4</version>
            </dependency>
            <dependency>
                <groupId>com.github.anastaciocintra</groupId>
                <artifactId>escpos-coffee</artifactId>
                <version>4.1.0</version>
            </dependency>
            <!-- HikariCP trae slf4j 1.7; logback necesita slf4j 2.x: fijamos la versión -->
            <dependency>
                <groupId>org.slf4j</groupId>
                <artifactId>slf4j-api</artifactId>
                <version>2.0.17</version>
            </dependency>
            <dependency>
                <groupId>ch.qos.logback</groupId>
                <artifactId>logback-classic</artifactId>
                <version>1.5.18</version>
            </dependency>
        </dependencies>

        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.13.0</version>
                    <configuration>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
                <!-- S14 · Distribución: "mvn clean package" deja en target/dist el JAR de la app
                     y todas sus librerías, listo para jpackage -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-jar-plugin</artifactId>
                    <version>3.4.2</version>
                    <configuration>
                        <outputDirectory>${project.build.directory}/dist</outputDirectory>
                    </configuration>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-dependency-plugin</artifactId>
                    <version>3.8.1</version>
                    <executions>
                        <execution>
                            <id>copiar-librerias</id>
                            <phase>package</phase>
                            <goals>
                                <goal>copy-dependencies</goal>
                            </goals>
                            <configuration>
                                <outputDirectory>${project.build.directory}/dist</outputDirectory>
                                <includeScope>runtime</includeScope>
                            </configuration>
                        </execution>
                    </executions>
                </plugin>
                <plugin>
                    <groupId>org.openjfx</groupId>
                    <artifactId>javafx-maven-plugin</artifactId>
                    <version>0.0.8</version>
                    <configuration>
                        <!-- mvn clean javafx:run -->
                        <mainClass>pe.edu.upeu.sysventas/pe.edu.upeu.sysventas.SysVentas</mainClass>
                    </configuration>
                </plugin>
            </plugins>
        </build>
    </project>
    ```

```java title="src/main/java/module-info.java" hl_lines="21-25"
module pe.edu.upeu.sysventas {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    // S9 · JDBC + pool + logging
    requires java.sql;
    requires java.naming;        // HikariCP lo usa internamente
    requires com.zaxxer.hikari;
    requires org.slf4j;

    // S10 · Validación con anotaciones
    requires jakarta.validation;

    // S11 · Consulta de DNI (HTML) con jsoup
    requires org.jsoup;

    // S13 · Preferencias del usuario (idioma y tema)
    requires java.prefs;

    // S14 · PDF, visor, impresión y apertura de archivos
    requires com.github.librepdf.openpdf;
    requires org.apache.pdfbox;
    requires escpos.coffee;
    requires java.desktop;

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // El modelo se abre a todos: TableView (javafx.base) y Hibernate Validator lo leen por reflexión
    opens pe.edu.upeu.sysventas.model;

    exports pe.edu.upeu.sysventas;
}
```

**Producto del paso:** *Maven → Reload project* sin errores.

### 3.2 Crear el comprobante (DTO) y generarlo en el servicio de venta

- [ ] En el paquete `model`, crea `Emisor`: los datos de la empresa que emite el comprobante (RUC, nombre comercial, domicilio fiscal):

```java title="src/main/java/pe/edu/upeu/sysventas/model/Emisor.java"
package pe.edu.upeu.sysventas.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Emisor {
    Long idEmisor;
    String ruc;
    String nombreComercial;
    String ubigeo;
    String domicilioFiscal;
    String urbanizacion;
    String departamento;
    String provincia;
    String distrito;
}
```

- [ ] Crea el paquete `pe.edu.upeu.sysventas.dto.comprobante`:

```java title="src/main/java/pe/edu/upeu/sysventas/dto/comprobante/ItemComprobante.java"
package pe.edu.upeu.sysventas.dto.comprobante;

import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
@Data
public class ItemComprobante {

    private String      descripcion;
    private Double         cantidad;
    private BigDecimal  precioUnitario;   // precio con IGV incluido
    private BigDecimal  subtotal;         // cantidad * precioUnitario


    public ItemComprobante(String descripcion, Double cantidad, BigDecimal precioUnitario) {
        this.descripcion     = descripcion;
        this.cantidad        = cantidad;
        this.precioUnitario  = precioUnitario.setScale(2, RoundingMode.HALF_UP);
        this.subtotal        = precioUnitario
                                   .multiply(new BigDecimal(cantidad))
                                   .setScale(2, RoundingMode.HALF_UP);
    }


}
```

```java title="src/main/java/pe/edu/upeu/sysventas/dto/comprobante/Comprobante.java"
package pe.edu.upeu.sysventas.dto.comprobante;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
public class Comprobante {

    // Emisor
    private String rucEmisor;
    private String razonSocial;
    private String direccion;
    private String ubigeo;          // ej: "Lima, Lima, Lima"
    private String telefono;

    // Documento
    private String tipoDocumento;   // "BOLETA DE VENTA" o "FACTURA"
    private String serie;           // B001
    private String numero;          // 00000123
    private String fechaEmision;    // dd/MM/yyyy
    private String moneda = "PEN";  // PEN = Soles

    // Cliente
    private String tipoDocCliente;  // DNI, RUC, CE
    private String nroDocCliente;
    private String nombreCliente;
    private String direccionCliente;

    // Items
    private List<ItemComprobante> items;

    // Totales
    private BigDecimal opGravadas;   // base imponible
    private BigDecimal igv;          // 18%
    private BigDecimal total;

    // QR (opcional)
    private String qrBase64;         // imagen QR en base64 para incrustar en HTML




}
```

- [ ] Agrega `generarComprobante` a la interfaz y a la implementación del servicio de venta:

```java title="src/main/java/pe/edu/upeu/sysventas/service/IVentaService.java" hl_lines="14"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.model.Venta;


public interface IVentaService extends ICrudGenericoService<Venta, Long> {
    /** Guarda cabecera + detalle y descuenta stock en UNA transacción (todo o nada). */
    Venta registrarVenta(Venta venta);

    /** Marca la venta como ANULADA y devuelve el stock, también en una transacción. */
    void anularVenta(Long idVenta);

    Comprobante generarComprobante(Venta venta);
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/VentaServiceImp.java" hl_lines="107-142"
package pe.edu.upeu.sysventas.service.impl;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.model.VentaDetalle;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.repository.VentaDetalleRepository;
import pe.edu.upeu.sysventas.repository.VentaRepository;
import pe.edu.upeu.sysventas.enums.EstadoVenta;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.service.IVentaService;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class VentaServiceImp extends CrudGenericoServiceImp<Venta, Long>
        implements IVentaService {

    private static final Logger logger = LoggerFactory.getLogger(VentaServiceImp.class);

    private final VentaRepository ventaRepository;
    private final VentaDetalleRepository ventaDetalleRepository;
    private final ProductoRepository productoRepository;
    private final DataSource dataSource;

    public VentaServiceImp(VentaRepository ventaRepository, VentaDetalleRepository ventaDetalleRepository,
                           ProductoRepository productoRepository, DataSource dataSource) {
        this.ventaRepository = ventaRepository;
        this.ventaDetalleRepository = ventaDetalleRepository;
        this.productoRepository = productoRepository;
        this.dataSource = dataSource;
    }

    @Override
    public Venta registrarVenta(Venta venta) {
        if (venta.getDetalleVenta() == null || venta.getDetalleVenta().isEmpty()) {
            throw new IllegalArgumentException("La venta no tiene productos");
        }
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);                       // 1) abrimos la transacción
            try {
                ventaRepository.saveWith(conn, venta);       // 2) cabecera -> genera id_venta
                for (VentaDetalle d : venta.getDetalleVenta()) {
                    d.setIdVenta(venta);
                    ventaDetalleRepository.saveWith(conn, d); // 3) cada línea del detalle
                    if (d.getIdProducto().getTipoProducto() == TipoProducto.PRODUCTO) {
                        int filas = productoRepository.descontarStock(conn,
                                d.getIdProducto().getIdProducto(), d.getCantidad());
                        if (filas == 0) {                     // 4) regla de negocio violada
                            throw new IllegalStateException(
                                    "Stock insuficiente de " + d.getIdProducto().getNombre());
                        }
                    }
                }
                conn.commit();                                // 5) todo bien: se confirma
                logger.info("Venta {} registrada con {} ítems", venta.getId(), venta.getDetalleVenta().size());
                return venta;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();                              // algo falló: se deshace TODO
                logger.warn("Venta revertida: {}", e.getMessage());
                throw e instanceof RuntimeException re ? re : new IllegalStateException(e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void anularVenta(Long idVenta) {
        Venta venta = findById(idVenta);
        if (!venta.getEstado().puedeAnularse()) {
            throw new IllegalStateException("La venta ya está " + venta.getEstado().getDescripcion());
        }
        List<VentaDetalle> detalle = venta.getDetalleVenta();   // findById ya trae el detalle
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ventaRepository.cambiarEstado(conn, idVenta, EstadoVenta.ANULADA.name());
                for (VentaDetalle d : detalle) {
                    productoRepository.reponerStock(conn, d.getIdProducto().getIdProducto(), d.getCantidad());
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e instanceof RuntimeException re ? re : new IllegalStateException(e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    protected ICrudGenericoRepository<Venta, Long> getRepo() {
        return ventaRepository;
    }

    @Override
    public Comprobante generarComprobante(Venta venta){
        Comprobante b = new Comprobante();
        b.setRucEmisor("20123456789");                 // datos ficticios del emisor
        b.setRazonSocial("MiMarket E.I.R.L.");
        b.setDireccion("Av. Principal 123");
        b.setUbigeo("Lima, Lima, Cercado");
        b.setTelefono("(01) 000-0000");

        b.setTipoDocumento("Factura".equals(venta.getTipoDoc()) ? "FACTURA ELECTRÓNICA" : "BOLETA DE VENTA ELECTRÓNICA");
        b.setSerie(venta.getSerie());
        b.setNumero(venta.getNumDoc());
        b.setFechaEmision(venta.getFechaGener().toString());
        b.setMoneda("PEN");

        b.setTipoDocCliente(venta.getDniruc().getTipoDocumento().name());
        b.setNroDocCliente(venta.getDniruc().getDniruc());
        b.setNombreCliente(venta.getDniruc().getNombres());
        b.setDireccionCliente(venta.getDniruc().getDireccion());

        List<ItemComprobante> items = new ArrayList<>();

        for (VentaDetalle vd : venta.getDetalleVenta()) {
            items.add(new ItemComprobante(vd.getIdProducto().getNombre(), vd.getCantidad(), BigDecimal.valueOf(vd.getPu())));
        }
        b.setItems(items);
        // Calcular totales
        BigDecimal total = items.stream()
                .map(ItemComprobante::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        b.setOpGravadas(total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP));
        b.setIgv(total.subtract(b.getOpGravadas()).setScale(2, RoundingMode.HALF_UP));
        b.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        return b;
    }


}
```

El tipo de comprobante sale de la venta (`Factura` si el cliente tiene RUC; `Boleta` si tiene DNI) y los totales se recalculan con `BigDecimal` desde los ítems.

**Producto del paso:** compila.

### 3.3 Crear el componente de comprobante y su visor

- [ ] Crea el paquete `pe.edu.upeu.sysventas.components.comprob`:

??? example "Código completo de `ComprobantePdfService.java` (185 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/comprob/ComprobantePdfService.java"
    package pe.edu.upeu.sysventas.components.comprob;

    import com.lowagie.text.*;
    import com.lowagie.text.Font;
    import com.lowagie.text.Rectangle;
    import com.lowagie.text.pdf.PdfPCell;
    import com.lowagie.text.pdf.PdfPTable;
    import com.lowagie.text.pdf.PdfWriter;
    import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
    import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;

    import java.awt.*;
    import java.io.OutputStream;
    import java.nio.file.Files;
    import java.nio.file.Path;

    public class ComprobantePdfService {
        private static final Color C_PRIMARIO = new Color(0x2c, 0x3e, 0x50); // Headers y textos
        private static final Color C_ACENTO   = new Color(0xc0, 0x39, 0x2b); // Resaltes (Total, Tipo)
        private static final Color C_CLARO    = new Color(0xf4, 0xf6, 0xf7); // Fondos alternos y bordes

        private static final Font F_NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10, C_PRIMARIO);
        private static final Font F_BOLD   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, C_PRIMARIO);
        private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, C_PRIMARIO);
        private static final Font F_ACENTO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, C_ACENTO);
        private static final Font F_BLANCO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

        public void exportar(Comprobante boleta, Path destino) throws Exception {
            try (OutputStream os = Files.newOutputStream(destino)) {
                exportar(boleta, os);
            }
        }

        public void exportar(Comprobante boleta, OutputStream os) throws Exception {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, os);
            doc.open();

            doc.add(tablaCabecera(boleta));
            doc.add(new Paragraph(" "));
            doc.add(tablaCliente(boleta));
            doc.add(Chunk.NEWLINE);
            doc.add(tablaItems(boleta));
            doc.add(Chunk.NEWLINE);
            doc.add(tablaTotales(boleta));
            doc.add(Chunk.NEWLINE);
            doc.add(pie(boleta));

            doc.close();
        }

        private PdfPTable tablaCabecera(Comprobante b) {
            PdfPTable tabla = new PdfPTable(new float[]{60, 40});
            tabla.setWidthPercentage(100);

            PdfPCell emisor = new PdfPCell();
            emisor.setBorder(Rectangle.NO_BORDER);
            emisor.addElement(new Paragraph(b.getRazonSocial(), F_TITULO));
            emisor.addElement(new Paragraph("RUC: " + b.getRucEmisor(), F_BOLD));
            emisor.addElement(new Paragraph(b.getDireccion() + " - " + b.getUbigeo(), F_NORMAL));
            emisor.addElement(new Paragraph("Tel: " + b.getTelefono(), F_NORMAL));

            PdfPCell docCelda = new PdfPCell();
            docCelda.setBorderColor(C_ACENTO); docCelda.setBorderWidth(2);
            docCelda.setPadding(10); docCelda.setHorizontalAlignment(Element.ALIGN_CENTER);

            agregarCentrado(docCelda, b.getTipoDocumento(), F_ACENTO);
            agregarCentrado(docCelda, "R.U.C. " + b.getRucEmisor(), F_TITULO);
            agregarCentrado(docCelda, b.getSerie() + " - " + b.getNumero(), F_ACENTO);
            agregarCentrado(docCelda, "Fecha: " + b.getFechaEmision() + " | Moneda: " + b.getMoneda(), F_NORMAL);

            tabla.addCell(emisor); tabla.addCell(docCelda);
            return tabla;
        }

        private PdfPTable tablaCliente(Comprobante b) {
            PdfPTable tabla = new PdfPTable(new float[]{25, 75});
            tabla.setWidthPercentage(100);
            tabla.addCell(celdaBanda("DATOS DEL CLIENTE", 2));
            agregarFila(tabla, b.getTipoDocCliente(), b.getNroDocCliente());
            agregarFila(tabla, "Cliente", b.getNombreCliente());
            agregarFila(tabla, "Dirección", b.getDireccionCliente());
            return tabla;
        }

        private PdfPTable tablaItems(Comprobante b) {
            PdfPTable tabla = new PdfPTable(new float[]{10, 52, 19, 19});
            tabla.setWidthPercentage(100);
            tabla.addCell(celdaBanda("DETALLE", 4));
            tabla.addCell(celdaHeader("CANT.", Element.ALIGN_CENTER));
            tabla.addCell(celdaHeader("DESCRIPCIÓN", Element.ALIGN_LEFT));
            tabla.addCell(celdaHeader("P. UNIT", Element.ALIGN_RIGHT));
            tabla.addCell(celdaHeader("SUBTOTAL", Element.ALIGN_RIGHT));

            for (int i = 0; i < b.getItems().size(); i++) {
                ItemComprobante item = b.getItems().get(i);
                Color bg = (i % 2 == 0) ? Color.WHITE : C_CLARO;
                tabla.addCell(celdaDato("" + item.getCantidad(), Element.ALIGN_CENTER, bg));
                tabla.addCell(celdaDato(item.getDescripcion(), Element.ALIGN_LEFT, bg));
                tabla.addCell(celdaDato("S/ " + item.getPrecioUnitario(), Element.ALIGN_RIGHT, bg));
                tabla.addCell(celdaDato("S/ " + item.getSubtotal(), Element.ALIGN_RIGHT, bg));
            }
            return tabla;
        }

        private PdfPTable tablaTotales(Comprobante b) {
            PdfPTable tabla = new PdfPTable(new float[]{55, 45});
            tabla.setWidthPercentage(100);

            PdfPCell izq = new PdfPCell();
            izq.setBorder(Rectangle.NO_BORDER); izq.setPaddingRight(10);
            PdfPTable letrasBox = new PdfPTable(1); letrasBox.setWidthPercentage(100);
            letrasBox.addCell(celdaBanda("SON:", 1));
            PdfPCell letrasCell = new PdfPCell(new Phrase("TOTAL: S/ " + b.getTotal(), F_BOLD));
            letrasCell.setBackgroundColor(Color.WHITE); letrasCell.setPadding(8); letrasCell.setBorderColor(C_CLARO);
            letrasBox.addCell(letrasCell);
            izq.addElement(letrasBox);

            PdfPCell der = new PdfPCell(); der.setBorder(Rectangle.NO_BORDER);
            PdfPTable montos = new PdfPTable(new float[]{60, 40}); montos.setWidthPercentage(100);
            agregarMonto(montos, "Op. Gravadas", "S/ " + b.getOpGravadas(), false);
            agregarMonto(montos, "IGV (18%)", "S/ " + b.getIgv(), false);
            agregarMonto(montos, "TOTAL", "S/ " + b.getTotal(), true);
            der.addElement(montos);

            tabla.addCell(izq); tabla.addCell(der);
            return tabla;
        }

        private Paragraph pie(Comprobante b) {
            Paragraph p = new Paragraph();
            p.setAlignment(Element.ALIGN_CENTER);
            p.add(new Chunk("Representación impresa de la " + b.getTipoDocumento() + "\n", F_NORMAL));
            p.add(new Chunk("Generado el " + b.getFechaEmision(), F_NORMAL));
            return p;
        }

        // -- Helpers Genéricos --

        private void agregarCentrado(PdfPCell celda, String texto, Font font) {
            Paragraph p = new Paragraph(texto, font);
            p.setAlignment(Element.ALIGN_CENTER);
            celda.addElement(p);
        }

        private PdfPCell celdaBanda(String texto, int colspan) {
            PdfPCell c = new PdfPCell(new Phrase(texto, F_BLANCO));
            c.setColspan(colspan); c.setBackgroundColor(C_PRIMARIO);
            c.setPadding(4); c.setBorder(Rectangle.NO_BORDER);
            return c;
        }

        private PdfPCell celdaHeader(String texto, int align) {
            PdfPCell c = new PdfPCell(new Phrase(texto, F_BLANCO));
            c.setBackgroundColor(C_PRIMARIO); c.setPadding(5);
            c.setHorizontalAlignment(align); c.setBorderColor(C_CLARO);
            return c;
        }

        private PdfPCell celdaDato(String texto, int align, Color bg) {
            PdfPCell c = new PdfPCell(new Phrase(texto, F_NORMAL));
            c.setBackgroundColor(bg); c.setPadding(4);
            c.setHorizontalAlignment(align); c.setBorderColor(C_CLARO);
            return c;
        }

        private void agregarFila(PdfPTable tabla, String etiqueta, String valor) {
            tabla.addCell(celdaDato(etiqueta, Element.ALIGN_LEFT, C_CLARO));
            tabla.addCell(celdaDato(valor, Element.ALIGN_LEFT, Color.WHITE));
        }

        private void agregarMonto(PdfPTable tabla, String etiqueta, String valor, boolean esTotal) {
            Font f = esTotal ? F_BLANCO : F_BOLD;
            Color bg = esTotal ? C_ACENTO : C_CLARO;
            
            PdfPCell lEtiq = new PdfPCell(new Phrase(etiqueta, f));
            lEtiq.setBackgroundColor(bg); lEtiq.setPadding(4); lEtiq.setBorderColor(C_CLARO);
            
            PdfPCell lVal = new PdfPCell(new Phrase(valor, f));
            lVal.setBackgroundColor(bg); lVal.setPadding(4); lVal.setBorderColor(C_CLARO);
            lVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            tabla.addCell(lEtiq); tabla.addCell(lVal);
        }
    }
    ```

??? example "Código completo de `ComprobanteView.java` (179 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/comprob/ComprobanteView.java"
    package pe.edu.upeu.sysventas.components.comprob;


    import javafx.geometry.Insets;
    import javafx.geometry.Pos;
    import javafx.scene.control.Label;
    import javafx.scene.layout.*;
    import javafx.scene.paint.Color;
    import javafx.scene.text.Font;
    import javafx.scene.text.FontWeight;
    import javafx.scene.text.TextAlignment;
    import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
    import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;

    public class ComprobanteView {
        // Solo 3 colores principales para hacerlo adaptable a cualquier proyecto
        private static final Color COLOR_PRIMARIO = Color.web("#2c3e50"); // Headers y texto principal
        private static final Color COLOR_ACENTO   = Color.web("#c0392b"); // Detalles importantes (Totales, Tipo Doc)
        private static final Color COLOR_CLARO    = Color.web("#f4f6f7"); // Bordes y fondos secundarios

        private static final Font F_NORMAL  = Font.font("Arial", 11);
        private static final Font F_BOLD    = Font.font("Arial", FontWeight.BOLD, 12);
        private static final Font F_TITULO  = Font.font("Arial", FontWeight.BOLD, 14);

        private final Comprobante boleta;

        public ComprobanteView(Comprobante boleta) {
            this.boleta = boleta;
        }

        public VBox construir() {
            VBox pagina = new VBox(15);
            pagina.setStyle("-fx-background-color: white;");
            pagina.setPadding(new Insets(24));
            pagina.setMaxWidth(750);
            pagina.setMinWidth(750);

            pagina.getChildren().addAll(
                seccionCabecera(),
                seccionCliente(),
                seccionItems(),
                seccionTotales(),
                seccionPie()
            );
            return pagina;
        }

        private HBox seccionCabecera() {
            VBox emisor = new VBox(3,
                lbl(boleta.getRazonSocial(), F_TITULO, COLOR_PRIMARIO),
                lbl("RUC: " + boleta.getRucEmisor(), F_BOLD, COLOR_PRIMARIO),
                lbl(boleta.getDireccion() + " - " + boleta.getUbigeo(), F_NORMAL, COLOR_PRIMARIO),
                lbl("Tel: " + boleta.getTelefono(), F_NORMAL, COLOR_PRIMARIO)
            );
            emisor.setPrefWidth(420);

            VBox docBox = new VBox(4,
                lbl(boleta.getTipoDocumento(), F_TITULO, COLOR_ACENTO),
                lbl("R.U.C. " + boleta.getRucEmisor(), F_TITULO, COLOR_PRIMARIO),
                lbl(boleta.getSerie() + " - " + boleta.getNumero(), F_BOLD, COLOR_ACENTO),
                lbl("Fecha: " + boleta.getFechaEmision() + " | Moneda: " + boleta.getMoneda(), F_NORMAL, COLOR_PRIMARIO)
            );
            docBox.setAlignment(Pos.CENTER);
            docBox.setPrefWidth(280);
            docBox.setBorder(borde(COLOR_ACENTO, 2));
            docBox.setPadding(new Insets(10));

            return new HBox(16, emisor, docBox);
        }

        private VBox seccionCliente() {
            GridPane grid = new GridPane();
            grid.setBorder(borde(COLOR_CLARO, 2));
            agregarFilaGrid(grid, 0, boleta.getTipoDocCliente(), boleta.getNroDocCliente());
            agregarFilaGrid(grid, 1, "Cliente", boleta.getNombreCliente());
            agregarFilaGrid(grid, 2, "Dirección", boleta.getDireccionCliente());
            
            ColumnConstraints col1 = new ColumnConstraints(120);
            ColumnConstraints col2 = new ColumnConstraints();
            col2.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().addAll(col1, col2);

            return new VBox(lbl("DATOS DEL CLIENTE", F_BOLD, COLOR_PRIMARIO), grid);
        }

        private VBox seccionItems() {
            GridPane header = new GridPane();
            header.setStyle("-fx-background-color: #2c3e50;");
            header.setPadding(new Insets(5, 8, 5, 8));
            header.addRow(0, 
                celda(header, "CANT.", Color.WHITE, F_BOLD, 50, Pos.CENTER),
                celda(header, "DESCRIPCIÓN", Color.WHITE, F_BOLD, 380, Pos.CENTER_LEFT),
                celda(header, "P. UNIT", Color.WHITE, F_BOLD, 100, Pos.CENTER_RIGHT),
                celda(header, "SUBTOTAL", Color.WHITE, F_BOLD, 100, Pos.CENTER_RIGHT)
            );

            VBox filas = new VBox(0);
            filas.setBorder(borde(COLOR_CLARO, 1));
            for (int i = 0; i < boleta.getItems().size(); i++) {
                ItemComprobante item = boleta.getItems().get(i);
                GridPane fila = new GridPane();
                fila.setPadding(new Insets(5, 8, 5, 8));
                fila.setStyle("-fx-background-color: " + (i % 2 == 0 ? "white" : "#f4f6f7") + ";");
                fila.addRow(0,
                    celda(fila, item.getCantidad() + "", COLOR_PRIMARIO, F_NORMAL, 50, Pos.CENTER),
                    celda(fila, item.getDescripcion(), COLOR_PRIMARIO, F_NORMAL, 380, Pos.CENTER_LEFT),
                    celda(fila, "S/ " + item.getPrecioUnitario(), COLOR_PRIMARIO, F_NORMAL, 100, Pos.CENTER_RIGHT),
                    celda(fila, "S/ " + item.getSubtotal(), COLOR_PRIMARIO, F_NORMAL, 100, Pos.CENTER_RIGHT)
                );
                filas.getChildren().add(fila);
            }
            return new VBox(lbl("DETALLE", F_BOLD, COLOR_PRIMARIO), header, filas);
        }

        private HBox seccionTotales() {
            VBox izq = new VBox(lbl("SON:", F_BOLD, COLOR_PRIMARIO), 
                lbl("TOTAL: S/ " + boleta.getTotal(), F_BOLD, COLOR_PRIMARIO));
            izq.setPrefWidth(380);

            VBox der = new VBox(
                filaTotal("Op. Gravadas", boleta.getOpGravadas().toString(), false),
                filaTotal("IGV (18%)", boleta.getIgv().toString(), false),
                filaTotal("TOTAL", boleta.getTotal().toString(), true)
            );
            der.setPrefWidth(300);
            der.setAlignment(Pos.TOP_RIGHT);

            return new HBox(16, izq, der);
        }

        private VBox seccionPie() {
            VBox pie = new VBox(4,
                lbl("Representación impresa de la " + boleta.getTipoDocumento(), F_NORMAL, COLOR_PRIMARIO),
                lbl("Generado el " + boleta.getFechaEmision(), F_NORMAL, COLOR_PRIMARIO)
            );
            pie.setAlignment(Pos.CENTER);
            pie.setBorder(new Border(new BorderStroke(COLOR_CLARO, BorderStrokeStyle.DASHED, CornerRadii.EMPTY, new BorderWidths(2, 0, 0, 0))));
            pie.setPadding(new Insets(10, 0, 0, 0));
            return pie;
        }

        // -- Componentes UI genéricos reutilizables --

        private Label lbl(String texto, Font font, Color color) {
            Label l = new Label(texto);
            l.setFont(font); l.setTextFill(color); l.setWrapText(true);
            l.setTextAlignment(TextAlignment.CENTER);
            return l;
        }

        private Label celda(GridPane grid, String texto, Color color, Font font, double width, Pos pos) {
            Label l = lbl(texto, font, color);
            l.setPrefWidth(width); l.setAlignment(pos);
            return l;
        }

        private void agregarFilaGrid(GridPane grid, int row, String etiqueta, String valor) {
            Label lEtiqueta = lbl(etiqueta, F_BOLD, COLOR_PRIMARIO);
            lEtiqueta.setPadding(new Insets(4, 8, 4, 8));
            Label lValor = lbl(valor, F_NORMAL, COLOR_PRIMARIO);
            lValor.setPadding(new Insets(4, 8, 4, 8));
            grid.addRow(row, lEtiqueta, lValor);
        }

        private HBox filaTotal(String etiqueta, String valor, boolean esTotal) {
            Label lEtiq = lbl(etiqueta, esTotal ? F_TITULO : F_BOLD, esTotal ? Color.WHITE : COLOR_PRIMARIO);
            lEtiq.setPrefWidth(160); lEtiq.setPadding(new Insets(4, 8, 4, 8));
            Label lVal = lbl("S/ " + valor, esTotal ? F_TITULO : F_NORMAL, esTotal ? Color.WHITE : COLOR_PRIMARIO);
            lVal.setPrefWidth(130); lVal.setAlignment(Pos.CENTER_RIGHT); lVal.setPadding(new Insets(4, 8, 4, 8));
            
            HBox fila = new HBox(lEtiq, lVal);
            fila.setStyle("-fx-background-color: " + (esTotal ? "#c0392b" : "#f4f6f7") + ";");
            return fila;
        }

        private Border borde(Color color, double ancho) {
            return new Border(new BorderStroke(color, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(ancho)));
        }
    }
    ```

- [ ] Crea la vista y el controlador que muestran el comprobante. Observa el `Task` en `mostrarBoleta()`: el armado del comprobante ocurre en segundo plano.

??? example "Código completo de `main_comprobante.fxml` (38 líneas): clic para desplegar"
    ```xml title="src/main/resources/view/main_comprobante.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.scene.control.*?>
    <?import javafx.scene.layout.*?>

    <VBox xmlns="http://javafx.com/javafx"
          xmlns:fx="http://javafx.com/fxml"
          fx:controller="pe.edu.upeu.sysventas.controller.MainComprobanteController"
          spacing="0"
          >

        <!-- Barra de herramientas-->
        <ToolBar >
            <Label text="Comprobante de Pago"/>
            <Region HBox.hgrow="ALWAYS"/>

            <Button fx:id="btnImprimir"
                    text="🖨  Imprimir"
                    onAction="#onImprimir"
                    style="-fx-background-color: #7f8c8d; -fx-text-fill: white;
                           -fx-padding: 6 14; -fx-cursor: hand;"/>

            <Button fx:id="btnExportarPdf"
                    text="⬇  Exportar PDF"
                    onAction="#onExportarPdf"
                    style="-fx-background-color: #e74c3c; -fx-text-fill: white;
                           -fx-font-weight: bold; -fx-padding: 6 14; -fx-cursor: hand;"/>
        </ToolBar>

        <!--Visor: ScrollPane con fondo gris, contenido inyectado por código-->
        <ScrollPane fx:id="scrollVisor"
                    fitToWidth="true"
                    VBox.vgrow="ALWAYS"
                    style="-fx-background-color: #e0e0e0;"/>



    </VBox>
    ```

```java title="src/main/java/pe/edu/upeu/sysventas/controller/MainComprobanteController.java"
package pe.edu.upeu.sysventas.controller;


import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import pe.edu.upeu.sysventas.components.comprob.ComprobantePdfService;
import pe.edu.upeu.sysventas.components.comprob.ComprobanteView;
import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;

import java.awt.*;
import java.io.File;


public class MainComprobanteController {

    @FXML private ScrollPane       scrollVisor;
    @FXML private Button           btnExportarPdf;
    @FXML private Button           btnImprimir;

    private final ComprobantePdfService pdfService = new ComprobantePdfService();

    private VBox   vistaActual;
    private Comprobante boletaActual;

    @FXML
    public void initialize() {
        btnExportarPdf.setDisable(true);
        btnImprimir.setDisable(true);
        mostrarBoleta();
    }


    public void pasarDatos(Comprobante boleta) {
        this.boletaActual = boleta;
    }

    public void mostrarBoleta() {
        btnExportarPdf.setDisable(true);
        btnImprimir.setDisable(true);
        Task<VBox> task = new Task<>() {
            @Override
            protected VBox call() {
                return new ComprobanteView(boletaActual).construir();
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            vistaActual = task.getValue();

            // Centrar la boleta en el ScrollPane con fondo gris
            VBox wrapper = new VBox(vistaActual);
            wrapper.setStyle("-fx-background-color: #e0e0e0; -fx-padding: 16;");
            wrapper.setAlignment(javafx.geometry.Pos.TOP_CENTER);

            scrollVisor.setContent(wrapper);
            btnExportarPdf.setDisable(false);
            btnImprimir.setDisable(false);
        }));

        task.setOnFailed(e -> Platform.runLater(() -> {
            mostrarError("Error", "No se pudo generar la boleta",
                         task.getException().getMessage());
        }));

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    // Acciones
    @FXML
    private void onExportarPdf() {
        if (boletaActual == null) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar Comprobante como PDF");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Archivo PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName(
            "boleta_" + boletaActual.getSerie() + "_" + boletaActual.getNumero() + ".pdf");

        File archivo = chooser.showSaveDialog(btnExportarPdf.getScene().getWindow());
        if (archivo == null) return;
        btnExportarPdf.setDisable(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                pdfService.exportar(boletaActual, archivo.toPath());
                return null;
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            btnExportarPdf.setDisable(false);
            try {
                if (Desktop.isDesktopSupported())
                    Desktop.getDesktop().open(archivo);
            } catch (Exception ignored) {}
        }));

        task.setOnFailed(e -> Platform.runLater(() -> {
            btnExportarPdf.setDisable(false);
            mostrarError("Error al exportar PDF", "No se pudo generar el PDF",
                         task.getException().getMessage());
        }));

        new Thread(task) {{ setDaemon(true); }}.start();
    }

    @FXML
    private void onImprimir() {
        if (vistaActual == null) return;

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            mostrarError("Sin impresora",
                "No se encontró ninguna impresora instalada",
                "Instala una impresora o usa 'Exportar PDF'.");
            return;
        }

        boolean imprimir = job.showPrintDialog(btnImprimir.getScene().getWindow());
        if (imprimir) {
            job.printPage(vistaActual);
            job.endJob();
        }
    }


    private void mostrarError(String titulo, String header, String detalle) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(header);
        alert.setContentText(detalle);
        alert.showAndWait();
    }
}
```

**Producto del paso:** compila.

### 3.4 Mostrar (e imprimir) el comprobante al registrar la venta

- [ ] Crea el administrador de la impresora (busca una ticketera cuyo nombre contenga `pos-80-series`):

??? example "Código completo de `PrinterManager.java` (45 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/utils/PrinterManager.java"
    package pe.edu.upeu.sysventas.utils;

    import com.github.anastaciocintra.output.PrinterOutputStream;

    import javax.print.PrintService;
    import java.io.IOException;

    public class PrinterManager {
        private static PrinterManager instance;
        private PrintService printService;
        private String printerNameR="pos-80-series";
        private PrinterManager() throws IOException {
            initializePrinter();
        }

        public static synchronized PrinterManager getInstance() throws IOException {
            if (instance == null) {
                instance = new PrinterManager();
            }
            return instance;
        }

        private void initializePrinter() throws IOException {
            String[] printerNames = PrinterOutputStream.getListPrintServicesNames();
            System.out.println("Impresoras disponibles:");
            for (String printerName : printerNames) {
                System.out.println(" - " + printerName);
            }
            String targetPrinter = null;
            for (String printerName : printerNames) {
                if (printerName.toLowerCase().contains(printerNameR.toLowerCase())) {
                    targetPrinter = printerName;
                    break;
                }
            }
            if (targetPrinter == null) {
                throw new IOException("No se encontro ninguna impresora 'POS-80-Series'.");
            }
            System.out.println("Impresora seleccionada: " + targetPrinter);
            this.printService = PrinterOutputStream.getPrintServiceByName(targetPrinter);
        }
        public PrintService getPrintService() {
            return printService;
        }
    }
    ```

- [ ] En `VentaController`, al final de `registrarVenta()` reemplaza el *toast* de S11 por las tres líneas resaltadas, y agrega los métodos `mostrarVisorComprobante` y `print`:

```java title="src/main/java/pe/edu/upeu/sysventas/controller/VentaController.java" hl_lines="342-344"
package pe.edu.upeu.sysventas.controller;

import com.github.anastaciocintra.escpos.EscPos;
import com.github.anastaciocintra.escpos.EscPosConst;
import com.github.anastaciocintra.escpos.Style;
import com.github.anastaciocintra.escpos.barcode.QRCode;
import com.github.anastaciocintra.output.PrinterOutputStream;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.components.*;
import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
import pe.edu.upeu.sysventas.dto.PersonaDto;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.dto.TotalesVenta;
import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.exception.ModelNotFoundException;
import pe.edu.upeu.sysventas.model.Cliente;
import pe.edu.upeu.sysventas.model.VentCarrito;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.model.VentaDetalle;
import pe.edu.upeu.sysventas.service.*;
import pe.edu.upeu.sysventas.utils.ConsultaDNI;
import pe.edu.upeu.sysventas.utils.PrinterManager;

import javax.print.PrintService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;

public class VentaController {
    @FXML
    TextField autocompProducto;
    @FXML
    TextField nombreProducto, codigoPro, stockPro, cantidadPro, punitPro, preTPro, txtBaseImp, txtIgv, txtDescuento, txtImporteT;
    @FXML
    Button btnRegVenta, btnRegCarrito, btnFormCliente, btnRegCliente;
    @FXML
    TextField autocompCliente, txtDireccion;
    @FXML
    TextField razonSocial;
    @FXML
    TextField dniRuc;
    @FXML
    TableView<VentCarrito> tableView;
    AutoCompleteTextField actf;
    ModeloDataAutocomplet lastProducto;
    AutoCompleteTextField actfC;
    ModeloDataAutocomplet lastCliente;

    IProductoService ps;
    IClienteService cs;
    IVentaCarritoService daoC;
    IUsuarioService daoU;
    IVentaService daoV;
    IVentaDetalleService daoVD;
    Stage stage;
    @FXML
    private AnchorPane miContenedor;
    private final SortedSet<ModeloDataAutocomplet> entries = new TreeSet<>((ModeloDataAutocomplet o1, ModeloDataAutocomplet o2) -> o1.toString().compareTo(o2.toString()));
    private final SortedSet<ModeloDataAutocomplet> entriesC = new TreeSet<>((ModeloDataAutocomplet o1, ModeloDataAutocomplet o2) -> o1.toString().compareTo(o2.toString()));

    ConsultaDNI cDni;
    TipoProducto tipoProducto;

    public VentaController(IProductoService ps, IClienteService cs, IVentaCarritoService daoC, IUsuarioService daoU, IVentaService daoV, IVentaDetalleService daoVD, ConsultaDNI cDni) {
        this.ps = ps;
        this.cs = cs;
        this.daoC = daoC;
        this.daoU = daoU;
        this.daoV = daoV;
        this.daoVD = daoVD;
        this.cDni = cDni;
    }

    @FXML
    public void initialize(){

        Platform.runLater(() -> {
            stage = (Stage) miContenedor.getScene().getWindow();
            System.out.println("El título del stage es: " + stage.getTitle());
        });

        listarCliente();
        autoCompletarCliente();

        listarProducto();
        actf=new AutoCompleteTextField<>(entries, autocompProducto);
        autocompProducto.setOnKeyReleased(e->{
            lastProducto=(ModeloDataAutocomplet) actf.getLastSelectedObject();
            if(lastProducto!=null){
                System.out.println(lastProducto.getNameDysplay());
                nombreProducto.setText(lastProducto.getNameDysplay());
                codigoPro.setText(lastProducto.getIdx());
                String[] dato=lastProducto.getOtherData().split(":");
                punitPro.setText(dato[0]);
                stockPro.setText(dato[1]);
                tipoProducto=TipoProducto.valueOf(dato[2]);

            }
        });

        personalizarTabla();
        btnRegCarrito.setDisable(true);
        btnRegCliente.setDisable(true);
    }

    public void listarProducto(){
        entries.clear();
        entries.addAll(ps.listAutoCompletProducto());
    }
    public void listarCliente(){
        entriesC.clear();
        entriesC.addAll(cs.listAutoCompletCliente());
    }

    public void autoCompletarCliente(){
        actfC=new AutoCompleteTextField<>(entriesC, autocompCliente);
        autocompCliente.setOnKeyReleased(e->{
            lastCliente=(ModeloDataAutocomplet) actfC.getLastSelectedObject();
            if(lastCliente!=null){
                System.out.println(lastCliente.getNameDysplay());
                razonSocial.setText(lastCliente.getNameDysplay());
                String[] data=lastCliente.getOtherData().split(";");
                txtDireccion.setText(data[1]);
                dniRuc.setText(lastCliente.getIdx());
                listar();
            }else {
                btnRegCliente.setDisable(true);
                limpiarFormCliente();
            }
        });
    }

    @FXML
    public void buscarClienteCdni(){
        limpiarFormCliente();
        Stage stage = StageManager.getPrimaryStage();
        double with=stage.getMaxWidth()/2;
        if(autocompCliente.getText().length()==8 || autocompCliente.getText().length()==11){
            try {
                if(cs.findById(autocompCliente.getText())!=null){
                    btnRegCliente.setDisable(true);
                    Toast.showToast(stage, "El cliente si existe", 2000, with, 50);
                    return;}
                consultarDNIReniec(with);
            } catch (ModelNotFoundException e) {
                btnRegCliente.setDisable(true);
                Toast.showToast(stage, "El cliente no existe", 2000, with, 50);
                consultarDNIReniec(with);
            }
        }else{
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El valor buscado debe tener 8 o 11 digitos", 2000, with, 50);
        }
    }

    public void consultarDNIReniec(double with){
        PersonaDto p=cDni.consultarDNI(autocompCliente.getText());
        if(p!=null){
            razonSocial.setText(p.getNombre()+" "+p.getApellidoPaterno()+" "+p.getApellidoMaterno());
            dniRuc.setText(p.getDni());
            btnRegCliente.setDisable(false);
            Toast.showToast(stage, "El cliente se encontró en RENIEC para registrar debe hacer clik en Add", 2000, with, 50);
        }else{
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El cliente no se encuentra en RENIEC y debe registrar a través del formulario de cliente", 2000, with, 50);
        }
    }

    public void limpiarFormCliente(){
        razonSocial.clear();
        dniRuc.clear();
        txtDireccion.clear();
    }

    @FXML
    public void guardarCliente(){
        Stage stage = StageManager.getPrimaryStage();
        double with=stage.getMaxWidth()/2;
        try {
            Cliente c= Cliente.builder().dniruc(dniRuc.getText())
                    .nombres(razonSocial.getText())
                    .repLegal(razonSocial.getText())
                    .tipoDocumento(TipoDocumento.DNI)
                    .direccion(txtDireccion.getText())
                    .build();
            cs.save(c);
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El cliente se guardo satisfactoriamente!", 2000, with, 50);
            listarCliente();
            listar();
        }catch (Exception e){
            Toast.showToast(stage, "Error al guardar cliente!", 2000, with, 50);
        }
    }

    public void personalizarTabla(){
        TableViewHelper<VentCarrito> tableViewHelper = new TableViewHelper<>();
        LinkedHashMap<String, ColumnInfo> columns = new LinkedHashMap<>();
        columns.put("ID Prod", new ColumnInfo("idProducto.idProducto", 100.0)); // Columna visible "Columna 1" mapea al campo "campo1"
        columns.put("Nombre Producto", new ColumnInfo("nombreProducto", 300.0)); // Columna visible "Columna 1" mapea al campo "campo1"
        columns.put("Cantidad", new ColumnInfo("cantidad", 60.0)); // Columna visible "Columna 2" mapea al campo "campo2"
        columns.put("P.Unitario", new ColumnInfo("punitario", 100.0)); // Columna visible "Columna 2" mapea al campo "campo2"
        columns.put("P.Total", new ColumnInfo("ptotal", 100.0)); // Columna visible "Columna 2" mapea al campo "campo2"

        Consumer<VentCarrito> updateAction = (VentCarrito ventCarrito) -> { System.out.println("Actualizar: " + ventCarrito); };
        Consumer<VentCarrito> deleteAction = (VentCarrito ventCarrito) -> {deleteReg(ventCarrito); };

        tableViewHelper.addColumnsInOrderWithSize(tableView, columns,updateAction, deleteAction );

        tableView.setTableMenuButtonVisible(true);
    }

    public void listar(){
        tableView.getItems().clear();
        List<VentCarrito> lista=daoC.listaCarritoCliente(dniRuc.getText());
        // Totales con BigDecimal: evita errores como 0.1 + 0.2 = 0.30000000000000004
        TotalesVenta t = TotalesVenta.desdeSubtotales(lista.stream().map(VentCarrito::getPtotal).toList());
        txtImporteT.setText(t.total().toPlainString());
        txtBaseImp.setText(t.base().toPlainString());
        txtIgv.setText(t.igv().toPlainString());
        tableView.getItems().addAll(lista);
    }

    public void editVenCarrito(VentCarrito obj) {
        System.out.println(obj.getDniruc());
    }

    public void deleteReg(VentCarrito obj) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText("Confirmar acción");
        alert.setContentText("¿Estás seguro de que deseas eliminar este elemento?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            daoC.delete(obj.getIdCarrito());
            Stage stage = StageManager.getPrimaryStage();
            double with=stage.getMaxWidth()/2;
            Toast.showToast(stage, "¡Acción completada!", 2000, with, 50);
            listar();
        } else {
            System.out.println("Acción cancelada");
        }
    }

    @FXML
    private void calcularPT(){
        if(!cantidadPro.getText().equals("")){
            double cantidad = Double.parseDouble(cantidadPro.getText());
            preTPro.setText(TotalesVenta.subtotal(cantidad, Double.parseDouble(punitPro.getText())).toPlainString());
            if(Double.parseDouble(cantidadPro.getText())>0.0){
                btnRegCarrito.setDisable(false);
            }else{
                btnRegCarrito.setDisable(true);
            }
        }else{
            btnRegCarrito.setDisable(true);
        }
    }

    @FXML
    private void registarPCarrito(){
        System.out.println("ID:"+SessionManager.getInstance().getUserId());
        try {
            VentCarrito ss= VentCarrito.builder()
                    .dniruc(dniRuc.getText())
                    .idProducto(ps.findById(Long.parseLong(codigoPro.getText())))
                    .nombreProducto(nombreProducto.getText())
                    .cantidad(Double.parseDouble(cantidadPro.getText()))
                    .punitario(Double.parseDouble(punitPro.getText()))
                    .ptotal(Double.parseDouble(preTPro.getText()))
                    .estado(1)
                    .idUsuario(daoU.findById(SessionManager.getInstance().getUserId()))
                    .tipoProducto(tipoProducto)
                    .build();
            daoC.save(ss);
            listar();
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

    @FXML
    public void registrarVenta(){
        List<VentCarrito> carrito = daoC.listaCarritoCliente(dniRuc.getText());
        if (carrito.isEmpty()) {
            Toast.showToast(StageManager.getPrimaryStage(), "No hay productos en el carrito", 2000,
                    StageManager.getPrimaryStage().getWidth() / 2, 50);
            return;
        }
        // 1) Cabecera (patrón Builder) con totales calculados en BigDecimal
        TotalesVenta t = TotalesVenta.desdeSubtotales(carrito.stream().map(VentCarrito::getPtotal).toList());
        boolean esRuc = dniRuc.getText().length() == 11;
        Venta venta = Venta.builder()
                .dniruc(cs.findById(dniRuc.getText()))
                .idUsuario(daoU.findById(SessionManager.getInstance().getUserId()))
                .precioBase(t.base().doubleValue())
                .igv(t.igv().doubleValue())
                .precioTotal(t.total().doubleValue())
                .serie(esRuc ? "F001" : "B001")
                .tipoDoc(esRuc ? "Factura" : "Boleta")
                .numDoc(String.format("%08d", daoV.findAll().size() + 1))
                .fechaGener(LocalDate.now())                      // java.time
                .build();

        // 2) Detalle: una línea por cada ítem del carrito (composición)
        List<VentaDetalle> detalle = new ArrayList<>();
        for (VentCarrito car : carrito) {
            detalle.add(VentaDetalle.builder()
                    .idProducto(ps.findById(car.getIdProducto().getIdProducto()))
                    .cantidad(car.getCantidad())
                    .pu(car.getPunitario())
                    .descuento(0.0)
                    .subtotal(car.getPtotal())
                    .build());
        }
        venta.setDetalleVenta(detalle);

        // 3) El servicio guarda todo en UNA transacción
        try {
            daoV.registrarVenta(venta);
        } catch (RuntimeException ex) {
            Alert a = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            a.setHeaderText("No se registró la venta");
            a.showAndWait();
            return;
        }
        daoC.deleteCarAll(dniRuc.getText());
        listar();
        listarProducto();                                          // el stock cambió

        Comprobante comprobante = daoV.generarComprobante(venta);
        mostrarVisorComprobante(comprobante);
        print(comprobante);
    }

    public void mostrarVisorComprobante(Comprobante boleta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main_comprobante.fxml"));
            Parent visorRoot = loader.load();
            MainComprobanteController controller = loader.getController();
            controller.pasarDatos(boleta);
            Alert alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Visualizar Comprobante");
            alert.setHeaderText(null);
            if (visorRoot instanceof javafx.scene.layout.Region) {
                ((javafx.scene.layout.Region) visorRoot).setPrefSize(800, 600);
            }
            StackPane stackPane = new StackPane(visorRoot);
            alert.getDialogPane().setContent(stackPane);
            ButtonType closeButton = new ButtonType("Cerrar");
            alert.getButtonTypes().add(closeButton);
            alert.setOnCloseRequest(event -> alert.close());
            alert.showAndWait().ifPresent(response -> {
                if (response == closeButton) {
                    alert.close();
                }
            });
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Imprime el ticket en una impresora térmica ESC/POS (80 mm) con los MISMOS datos del PDF.
     * Si no hay impresora configurada, se omite: el comprobante PDF sigue disponible.
     */
    public void print(Comprobante c) {
        try {
            PrintService printService = PrinterManager.getInstance().getPrintService();
            EscPos escpos = new EscPos(new PrinterOutputStream(printService));
            Style titulo = new Style().setJustification(EscPosConst.Justification.Center)
                    .setBold(true).setFontSize(Style.FontSize._2, Style.FontSize._2);
            Style normal = new Style().setJustification(EscPosConst.Justification.Left_Default);
            Style centro = new Style().setJustification(EscPosConst.Justification.Center);
            String linea = "--------------------------------";

            // Emisor y documento
            escpos.writeLF(titulo, c.getTipoDocumento());
            escpos.writeLF(centro, c.getRazonSocial());
            escpos.writeLF(centro, "RUC: " + c.getRucEmisor());
            escpos.writeLF(centro, c.getDireccion());
            escpos.writeLF(centro, c.getSerie() + "-" + c.getNumero());
            escpos.writeLF(centro, linea);
            // Cliente
            escpos.writeLF(normal, "Cliente: " + c.getNombreCliente());
            escpos.writeLF(normal, c.getTipoDocCliente() + ": " + c.getNroDocCliente());
            escpos.writeLF(normal, "Fecha: " + c.getFechaEmision());
            escpos.writeLF(normal, linea);
            // Detalle
            escpos.writeLF(normal, "Cant  Descripción        Importe");
            for (ItemComprobante it : c.getItems()) {
                escpos.writeLF(normal, it.getCantidad() + "  " + it.getDescripcion() + "  S/ " + it.getSubtotal());
            }
            escpos.writeLF(normal, linea);
            escpos.writeLF(normal, "Op. gravadas: S/ " + c.getOpGravadas());
            escpos.writeLF(normal, "IGV (18%):    S/ " + c.getIgv());
            escpos.writeLF(normal, "TOTAL:        S/ " + c.getTotal());
            escpos.writeLF(normal, linea);
            // QR con los datos principales del comprobante
            String qr = c.getRucEmisor() + "|" + c.getSerie() + "|" + c.getNumero() + "|"
                    + c.getIgv() + "|" + c.getTotal() + "|" + c.getFechaEmision();
            escpos.write(new QRCode().setJustification(EscPosConst.Justification.Center)
                    .setErrorCorrectionLevel(QRCode.QRErrorCorrectionLevel.QR_ECLEVEL_M_Default)
                    .setModel(QRCode.QRModel._1_Default), qr);
            escpos.feed(2);
            escpos.writeLF(centro, "¡Gracias por su compra!");
            escpos.feed(6);
            escpos.cut(EscPos.CutMode.FULL);
            escpos.close();
        } catch (IOException | RuntimeException e) {
            System.err.println("Impresión omitida: " + e.getMessage());
        }
    }
}
```

`print(Comprobante)` usa **los mismos datos** que el PDF. Si no hay impresora, captura la excepción y la venta sigue su curso: **un periférico opcional nunca debe impedir vender**.

**Producto del paso:** compila.

### 3.5 Crear el componente de reportes

- [ ] Crea el paquete `pe.edu.upeu.sysventas.components.reporte` con estos seis archivos. Son genéricos: sirven para cualquier reporte de cualquier proyecto.

??? example "Código completo de `ColumnaReporte.java` (87 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/ColumnaReporte.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import java.math.BigDecimal;
    import java.text.DecimalFormat;
    import java.text.DecimalFormatSymbols;
    import java.time.LocalDate;
    import java.time.LocalDateTime;
    import java.time.format.DateTimeFormatter;
    import java.util.Locale;

    /**
     * Describe una columna de la tabla del cuerpo del reporte:
     * título, ancho relativo, formato, alineación y si se totaliza.
     */
    public final class ColumnaReporte {

        public enum Formato { TEXTO, ENTERO, DECIMAL, MONEDA, PORCENTAJE, FECHA, FECHA_HORA }
        public enum Alineacion { IZQUIERDA, CENTRO, DERECHA, AUTO }

        private static final DateTimeFormatter F_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        private static final DateTimeFormatter F_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        private static final DecimalFormatSymbols SIMBOLOS = new DecimalFormatSymbols(Locale.US);

        private final String titulo;
        private float ancho = 1f;
        private Formato formato = Formato.TEXTO;
        private Alineacion alineacion = Alineacion.AUTO;
        private boolean sumar;

        private ColumnaReporte(String titulo) { this.titulo = titulo; }

        public static ColumnaReporte de(String titulo) { return new ColumnaReporte(titulo); }
        public static ColumnaReporte texto(String titulo, float ancho) { return de(titulo).ancho(ancho); }
        public static ColumnaReporte entero(String titulo, float ancho) { return de(titulo).ancho(ancho).formato(Formato.ENTERO); }
        public static ColumnaReporte decimal(String titulo, float ancho) { return de(titulo).ancho(ancho).formato(Formato.DECIMAL); }
        public static ColumnaReporte moneda(String titulo, float ancho) { return de(titulo).ancho(ancho).formato(Formato.MONEDA); }
        public static ColumnaReporte fecha(String titulo, float ancho) { return de(titulo).ancho(ancho).formato(Formato.FECHA); }

        public ColumnaReporte ancho(float ancho) { this.ancho = ancho; return this; }
        public ColumnaReporte formato(Formato f) { this.formato = f; return this; }
        public ColumnaReporte alineacion(Alineacion a) { this.alineacion = a; return this; }
        /** Marca la columna para que aparezca en la fila de totales (y subtotales si hay agrupación). */
        public ColumnaReporte sumar() { this.sumar = true; return this; }

        public String titulo() { return titulo; }
        public float ancho() { return ancho; }
        public Formato formato() { return formato; }
        public boolean esSumable() { return sumar; }

        public Alineacion alineacionEfectiva() {
            if (alineacion != Alineacion.AUTO) return alineacion;
            return switch (formato) {
                case ENTERO, DECIMAL, MONEDA, PORCENTAJE -> Alineacion.DERECHA;
                case FECHA, FECHA_HORA -> Alineacion.CENTRO;
                default -> Alineacion.IZQUIERDA;
            };
        }

        /** Convierte el valor de una celda a texto según el formato de la columna. */
        public String formatear(Object v) {
            if (v == null) return "";
            try {
                return switch (formato) {
                    case ENTERO -> new DecimalFormat("#,##0", SIMBOLOS).format(aNumero(v));
                    case DECIMAL -> new DecimalFormat("#,##0.00", SIMBOLOS).format(aNumero(v));
                    case MONEDA -> "S/ " + new DecimalFormat("#,##0.00", SIMBOLOS).format(aNumero(v));
                    case PORCENTAJE -> new DecimalFormat("#,##0.00", SIMBOLOS).format(aNumero(v)) + " %";
                    case FECHA -> v instanceof LocalDate d ? d.format(F_FECHA)
                            : v instanceof LocalDateTime dt ? dt.format(F_FECHA)
                            : v instanceof java.sql.Date sd ? sd.toLocalDate().format(F_FECHA) : v.toString();
                    case FECHA_HORA -> v instanceof LocalDateTime dt ? dt.format(F_FECHA_HORA)
                            : v instanceof java.sql.Timestamp ts ? ts.toLocalDateTime().format(F_FECHA_HORA)
                            : v instanceof LocalDate d ? d.format(F_FECHA) : v.toString();
                    default -> v.toString();
                };
            } catch (RuntimeException e) {
                return v.toString();
            }
        }

        public static double aNumero(Object v) {
            if (v == null) return 0;
            if (v instanceof Number n) return n.doubleValue();
            if (v instanceof BigDecimal b) return b.doubleValue();
            return Double.parseDouble(v.toString().trim());
        }
    }
    ```

??? example "Código completo de `ParametroReporte.java` (59 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/ParametroReporte.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import java.time.LocalDate;
    import java.util.List;

    /**
     * Parámetro de entrada del reporte (filtro). El {@link ReportePanel} genera
     * automáticamente el control adecuado según el {@link Tipo}.
     * El valor llega a la fuente de datos en un {@code Map<clave, valor>}:
     * FECHA → LocalDate, TEXTO/LISTA → String, NUMERO → Double, BOOLEANO → Boolean.
     */
    public final class ParametroReporte {

        public enum Tipo { FECHA, TEXTO, NUMERO, LISTA, BOOLEANO }

        private final String clave;
        private final String etiqueta;
        private final Tipo tipo;
        private Object valorInicial;
        private List<String> opciones = List.of();
        private boolean requerido;

        private ParametroReporte(String clave, String etiqueta, Tipo tipo) {
            this.clave = clave; this.etiqueta = etiqueta; this.tipo = tipo;
        }

        public static ParametroReporte fecha(String clave, String etiqueta, LocalDate inicial) {
            ParametroReporte p = new ParametroReporte(clave, etiqueta, Tipo.FECHA);
            p.valorInicial = inicial; p.requerido = true;
            return p;
        }
        public static ParametroReporte texto(String clave, String etiqueta) {
            return new ParametroReporte(clave, etiqueta, Tipo.TEXTO);
        }
        public static ParametroReporte numero(String clave, String etiqueta) {
            return new ParametroReporte(clave, etiqueta, Tipo.NUMERO);
        }
        public static ParametroReporte lista(String clave, String etiqueta, List<String> opciones) {
            ParametroReporte p = new ParametroReporte(clave, etiqueta, Tipo.LISTA);
            p.opciones = List.copyOf(opciones);
            if (!opciones.isEmpty()) p.valorInicial = opciones.get(0);
            return p;
        }
        public static ParametroReporte booleano(String clave, String etiqueta, boolean inicial) {
            ParametroReporte p = new ParametroReporte(clave, etiqueta, Tipo.BOOLEANO);
            p.valorInicial = inicial;
            return p;
        }

        public ParametroReporte requerido() { this.requerido = true; return this; }
        public ParametroReporte inicial(Object v) { this.valorInicial = v; return this; }

        public String clave() { return clave; }
        public String etiqueta() { return etiqueta; }
        public Tipo tipo() { return tipo; }
        public Object valorInicial() { return valorInicial; }
        public List<String> opciones() { return opciones; }
        public boolean esRequerido() { return requerido; }
    }
    ```

??? example "Código completo de `Reporte.java` (115 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/Reporte.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import java.time.LocalDate;
    import java.util.ArrayList;
    import java.util.Collections;
    import java.util.List;
    import java.util.Map;
    import java.util.function.Function;

    /**
     * DEFINICIÓN declarativa de un reporte. Se arma una vez y el componente se
     * encarga de pedir los parámetros, generar el PDF y mostrarlo.
     *
     * <pre>
     * Reporte r = Reporte.nuevo("Ventas por fecha")
     *     .empresa("Mi Empresa SAC", "RUC 20123456789", "Av. Principal 123")
     *     .rangoFechas(LocalDate.now().withDayOfMonth(1), LocalDate.now())
     *     .columna(ColumnaReporte.texto("Cliente", 4))
     *     .columna(ColumnaReporte.moneda("Total", 2).sumar())
     *     .datos(p -> miServicio.buscar((LocalDate) p.get("desde"), (LocalDate) p.get("hasta")))
     *     .build();
     * </pre>
     *
     * Partes del PDF: CABECERA (logo + empresa + título + filtros), CUERPO (tabla,
     * secciones extra, resumen) y PIE (notas, usuario, fecha, paginación).
     */
    public final class Reporte {

        public enum Orientacion { VERTICAL, HORIZONTAL }

        /** Origen de datos: recibe los parámetros y devuelve filas (una por registro, una celda por columna). */
        @FunctionalInterface
        public interface FuenteDatos { List<Object[]> obtener(Map<String, Object> parametros) throws Exception; }

        /** Bloque libre que se puede insertar en el cuerpo (antes/después de la tabla). */
        @FunctionalInterface
        public interface Seccion { void escribir(com.lowagie.text.Document doc, ContextoReporte ctx) throws Exception; }

        /** Datos disponibles al dibujar secciones personalizadas y resumen. */
        public record ContextoReporte(Reporte reporte, Map<String, Object> parametros, List<Object[]> filas) {}

        String titulo, subtitulo = "";
        List<String> lineasEmpresa = new ArrayList<>();
        String logoRecurso;                 // ruta en classpath (p.ej. /img/store.png)
        byte[] logoBytes;
        Orientacion orientacion = Orientacion.VERTICAL;
        final List<ParametroReporte> parametros = new ArrayList<>();
        final List<ColumnaReporte> columnas = new ArrayList<>();
        FuenteDatos fuente = p -> List.of();
        int columnaAgrupar = -1;
        boolean numerarFilas = true, mostrarFiltros = true, mostrarTotales = true;
        String colorPrimarioHex = "#2c3e50", colorAcentoHex = "#c0392b";
        final List<String> notasPie = new ArrayList<>();
        String usuario = "";
        Function<List<Object[]>, Map<String, String>> resumen;
        final List<Seccion> seccionesAntes = new ArrayList<>(), seccionesDespues = new ArrayList<>();

        private Reporte() {}

        public static Builder nuevo(String titulo) {
            Reporte r = new Reporte();
            r.titulo = titulo;
            return new Builder(r);
        }

        public String titulo() { return titulo; }
        public List<ParametroReporte> parametros() { return Collections.unmodifiableList(parametros); }
        public List<ColumnaReporte> columnas() { return Collections.unmodifiableList(columnas); }
        public FuenteDatos fuente() { return fuente; }

        public static final class Builder {
            private final Reporte r;
            private Builder(Reporte r) { this.r = r; }

            // ---- CABECERA ----
            public Builder subtitulo(String s) { r.subtitulo = s; return this; }
            /** Líneas de la empresa junto al logo: razón social, RUC, dirección... */
            public Builder empresa(String... lineas) { r.lineasEmpresa = new ArrayList<>(List.of(lineas)); return this; }
            public Builder logoRecurso(String rutaClasspath) { r.logoRecurso = rutaClasspath; return this; }
            public Builder logo(byte[] bytes) { r.logoBytes = bytes; return this; }
            public Builder colores(String primarioHex, String acentoHex) { r.colorPrimarioHex = primarioHex; r.colorAcentoHex = acentoHex; return this; }
            public Builder mostrarFiltros(boolean v) { r.mostrarFiltros = v; return this; }

            // ---- PARÁMETROS ----
            public Builder parametro(ParametroReporte p) { r.parametros.add(p); return this; }
            /** Atajo: agrega los parámetros "desde" y "hasta". */
            public Builder rangoFechas(LocalDate desde, LocalDate hasta) {
                r.parametros.add(ParametroReporte.fecha("desde", "Desde", desde));
                r.parametros.add(ParametroReporte.fecha("hasta", "Hasta", hasta));
                return this;
            }

            // ---- CUERPO ----
            public Builder orientacion(Orientacion o) { r.orientacion = o; return this; }
            public Builder columna(ColumnaReporte c) { r.columnas.add(c); return this; }
            public Builder datos(FuenteDatos f) { r.fuente = f; return this; }
            /** Agrupa filas consecutivas por el valor de la columna (índice base 0), con subtotales. */
            public Builder agruparPor(int indiceColumna) { r.columnaAgrupar = indiceColumna; return this; }
            public Builder numerarFilas(boolean v) { r.numerarFilas = v; return this; }
            public Builder mostrarTotales(boolean v) { r.mostrarTotales = v; return this; }
            /** Cuadro de indicadores (etiqueta → valor) calculado a partir de las filas. */
            public Builder resumen(Function<List<Object[]>, Map<String, String>> f) { r.resumen = f; return this; }
            public Builder seccionAntesDeTabla(Seccion s) { r.seccionesAntes.add(s); return this; }
            public Builder seccionDespuesDeTabla(Seccion s) { r.seccionesDespues.add(s); return this; }

            // ---- PIE ----
            public Builder notaPie(String nota) { r.notasPie.add(nota); return this; }
            public Builder usuario(String u) { r.usuario = u; return this; }

            public Reporte build() {
                if (r.columnas.isEmpty()) throw new IllegalStateException("El reporte necesita al menos una columna");
                return r;
            }
        }
    }
    ```

??? example "Código completo de `ReportePdf.java` (385 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/ReportePdf.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import com.lowagie.text.*;
    import com.lowagie.text.Font;
    import com.lowagie.text.Image;
    import com.lowagie.text.Rectangle;
    import com.lowagie.text.pdf.*;

    import java.awt.*;
    import java.io.ByteArrayOutputStream;
    import java.io.InputStream;
    import java.time.LocalDate;
    import java.time.LocalDateTime;
    import java.time.format.DateTimeFormatter;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    import java.util.Objects;

    /**
     * Motor que convierte un {@link Reporte} + valores de parámetros en un PDF (bytes).
     * Organiza el documento en tres zonas:
     * <ul>
     *   <li><b>Cabecera</b>: logo, datos de empresa, título, subtítulo y filtros aplicados
     *       (en las páginas siguientes se repite una mini-cabecera).</li>
     *   <li><b>Cuerpo</b>: secciones previas, tabla (zebra, agrupación, subtotales, total),
     *       resumen de indicadores y secciones posteriores.</li>
     *   <li><b>Pie</b>: notas, usuario, fecha de emisión y "Página X de Y" en cada hoja.</li>
     * </ul>
     */
    public final class ReportePdf {

        private static final DateTimeFormatter F_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        private static final DateTimeFormatter F_EMISION = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        private ReportePdf() {}

        /** Genera el PDF completo. Ejecuta la fuente de datos, así que conviene llamarlo fuera del hilo de UI. */
        public static byte[] generar(Reporte rep, Map<String, Object> params) throws Exception {
            List<Object[]> filas = rep.fuente.obtener(params);
            if (filas == null) filas = List.of();
            return new Generador(rep, params, filas).generar();
        }

        // ------------------------------------------------------------------
        private static final class Generador {
            final Reporte rep;
            final Map<String, Object> params;
            final List<Object[]> filas;
            final Color primario, acento, claro = new Color(0xf4, 0xf6, 0xf7);
            final Font fNormal, fBold, fTitulo, fSub, fBlanco, fPequena;

            Generador(Reporte rep, Map<String, Object> params, List<Object[]> filas) {
                this.rep = rep; this.params = params; this.filas = filas;
                this.primario = Color.decode(rep.colorPrimarioHex);
                this.acento = Color.decode(rep.colorAcentoHex);
                fNormal = FontFactory.getFont(FontFactory.HELVETICA, 9, primario);
                fBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, primario);
                fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, acento);
                fSub = FontFactory.getFont(FontFactory.HELVETICA, 10, primario);
                fBlanco = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
                fPequena = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);
            }

            byte[] generar() throws Exception {
                var rect = rep.orientacion == Reporte.Orientacion.HORIZONTAL ? PageSize.A4.rotate() : PageSize.A4;
                Document doc = new Document(rect, 36, 36, 36, 50);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                PdfWriter writer = PdfWriter.getInstance(doc, bos);
                writer.setPageEvent(new PieYMiniCabecera());
                doc.open();

                // ---------- CABECERA ----------
                doc.add(cabecera());
                doc.add(espacio(6));
                doc.add(tituloReporte());
                if (rep.mostrarFiltros) {
                    PdfPTable f = filtros();
                    if (f != null) { doc.add(espacio(6)); doc.add(f); }
                }
                doc.add(espacio(10));

                // ---------- CUERPO ----------
                var ctx = new Reporte.ContextoReporte(rep, params, filas);
                for (Reporte.Seccion s : rep.seccionesAntes) s.escribir(doc, ctx);

                doc.add(filas.isEmpty() ? sinDatos() : tabla());

                if (rep.resumen != null && !filas.isEmpty()) {
                    Map<String, String> r = rep.resumen.apply(filas);
                    if (r != null && !r.isEmpty()) { doc.add(espacio(10)); doc.add(resumen(r)); }
                }
                for (Reporte.Seccion s : rep.seccionesDespues) s.escribir(doc, ctx);

                // ---------- NOTAS (parte del pie, tras el cuerpo) ----------
                if (!rep.notasPie.isEmpty()) {
                    doc.add(espacio(12));
                    for (String n : rep.notasPie) doc.add(new Paragraph(n, fPequena));
                }
                doc.close();
                return bos.toByteArray();
            }

            // ---------------- CABECERA ----------------
            PdfPTable cabecera() throws Exception {
                Image logo = cargarLogo();
                PdfPTable t = new PdfPTable(logo != null ? new float[]{18, 52, 30} : new float[]{70, 30});
                t.setWidthPercentage(100);
                if (logo != null) {
                    logo.scaleToFit(60, 60);
                    PdfPCell c = new PdfPCell(logo, false);
                    c.setBorder(Rectangle.NO_BORDER);
                    c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    t.addCell(c);
                }
                PdfPCell emp = new PdfPCell();
                emp.setBorder(Rectangle.NO_BORDER);
                for (int i = 0; i < rep.lineasEmpresa.size(); i++) {
                    emp.addElement(new Paragraph(rep.lineasEmpresa.get(i),
                            i == 0 ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primario) : fNormal));
                }
                t.addCell(emp);

                PdfPCell der = new PdfPCell();
                der.setBorder(Rectangle.NO_BORDER);
                Paragraph p1 = new Paragraph("Emitido: " + LocalDateTime.now().format(F_EMISION), fPequena);
                p1.setAlignment(Element.ALIGN_RIGHT);
                der.addElement(p1);
                if (!rep.usuario.isBlank()) {
                    Paragraph p2 = new Paragraph("Usuario: " + rep.usuario, fPequena);
                    p2.setAlignment(Element.ALIGN_RIGHT);
                    der.addElement(p2);
                }
                t.addCell(der);
                return t;
            }

            Image cargarLogo() {
                try {
                    if (rep.logoBytes != null) return Image.getInstance(rep.logoBytes);
                    if (rep.logoRecurso != null) {
                        try (InputStream in = ReportePdf.class.getResourceAsStream(rep.logoRecurso)) {
                            if (in != null) return Image.getInstance(in.readAllBytes());
                        }
                    }
                } catch (Exception ignored) { /* sin logo */ }
                return null;
            }

            PdfPTable tituloReporte() {
                PdfPTable t = new PdfPTable(1);
                t.setWidthPercentage(100);
                PdfPCell c = new PdfPCell();
                c.setBorder(Rectangle.BOTTOM);
                c.setBorderColor(acento);
                c.setBorderWidth(2);
                c.setPaddingBottom(6);
                Paragraph titulo = new Paragraph(rep.titulo.toUpperCase(), fTitulo);
                titulo.setAlignment(Element.ALIGN_CENTER);
                c.addElement(titulo);
                if (!rep.subtitulo.isBlank()) {
                    Paragraph s = new Paragraph(rep.subtitulo, fSub);
                    s.setAlignment(Element.ALIGN_CENTER);
                    c.addElement(s);
                }
                t.addCell(c);
                return t;
            }

            /** Cuadro "Filtros aplicados" con los valores de los parámetros. */
            PdfPTable filtros() {
                List<String[]> pares = new ArrayList<>();
                for (ParametroReporte p : rep.parametros) {
                    Object v = params.get(p.clave());
                    if (v == null || v.toString().isBlank()) continue;
                    pares.add(new String[]{p.etiqueta(), textoValor(v)});
                }
                if (pares.isEmpty()) return null;
                PdfPTable t = new PdfPTable(1);
                t.setWidthPercentage(100);
                Phrase fr = new Phrase();
                fr.add(new Chunk("Filtros:  ", fBold));
                for (int i = 0; i < pares.size(); i++) {
                    fr.add(new Chunk(pares.get(i)[0] + ": ", fBold));
                    fr.add(new Chunk(pares.get(i)[1] + (i < pares.size() - 1 ? "     " : ""), fNormal));
                }
                PdfPCell c = new PdfPCell(fr);
                c.setBackgroundColor(claro);
                c.setBorderColor(claro);
                c.setPadding(6);
                t.addCell(c);
                return t;
            }

            String textoValor(Object v) {
                if (v instanceof LocalDate d) return d.format(F_FECHA);
                if (v instanceof Boolean b) return b ? "Sí" : "No";
                return v.toString();
            }

            // ---------------- CUERPO ----------------
            PdfPTable tabla() {
                List<ColumnaReporte> cols = rep.columnas;
                boolean num = rep.numerarFilas;
                int n = cols.size() + (num ? 1 : 0);
                float[] anchos = new float[n];
                int k = 0;
                if (num) anchos[k++] = 0.6f;
                for (ColumnaReporte c : cols) anchos[k++] = c.ancho();

                PdfPTable t = new PdfPTable(anchos);
                t.setWidthPercentage(100);
                t.setHeaderRows(1);
                t.setSplitLate(false);

                if (num) t.addCell(celda("N°", fBlanco, primario, Element.ALIGN_CENTER, primario));
                for (ColumnaReporte c : cols)
                    t.addCell(celda(c.titulo(), fBlanco, primario, alinear(c), primario));

                int agr = rep.columnaAgrupar;
                Object grupoActual = null;
                double[] subtotal = new double[cols.size()];
                double[] total = new double[cols.size()];
                int correlativo = 0, enGrupo = 0;

                for (int i = 0; i < filas.size(); i++) {
                    Object[] fila = filas.get(i);
                    if (agr >= 0 && agr < fila.length) {
                        Object g = fila[agr];
                        if (i == 0 || !Objects.equals(g, grupoActual)) {
                            if (i > 0) filaSubtotal(t, subtotal, enGrupo);
                            grupoActual = g; enGrupo = 0;
                            java.util.Arrays.fill(subtotal, 0);
                            PdfPCell gc = celda(cols.get(agr).titulo() + ": " + cols.get(agr).formatear(g),
                                    fBold, new Color(0xdf, 0xe6, 0xe9), Element.ALIGN_LEFT, claro);
                            gc.setColspan(n);
                            t.addCell(gc);
                        }
                    }
                    correlativo++; enGrupo++;
                    Color bg = (correlativo % 2 == 0) ? claro : Color.WHITE;
                    if (num) t.addCell(celda(String.valueOf(correlativo), fNormal, bg, Element.ALIGN_CENTER, claro));
                    for (int c = 0; c < cols.size(); c++) {
                        Object v = c < fila.length ? fila[c] : null;
                        t.addCell(celda(cols.get(c).formatear(v), fNormal, bg, alinear(cols.get(c)), claro));
                        if (cols.get(c).esSumable() && v != null) {
                            try {
                                double d = ColumnaReporte.aNumero(v);
                                subtotal[c] += d; total[c] += d;
                            } catch (NumberFormatException ignored) { /* no numérico */ }
                        }
                    }
                }
                if (agr >= 0) filaSubtotal(t, subtotal, enGrupo);

                if (rep.mostrarTotales) filaTotal(t, "TOTAL (" + correlativo + " registros)", total);
                return t;
            }

            private void filaTotal(PdfPTable t, String etiqueta, double[] total) {
                List<ColumnaReporte> cols = rep.columnas;
                int primeraSuma = -1;
                for (int c = 0; c < cols.size(); c++) if (cols.get(c).esSumable()) { primeraSuma = c; break; }
                int inicio = primeraSuma < 0 ? cols.size() : primeraSuma;
                PdfPCell et = celda(etiqueta, fBlanco, acento, Element.ALIGN_RIGHT, acento);
                et.setColspan(Math.max(inicio + (rep.numerarFilas ? 1 : 0), 1));
                t.addCell(et);
                for (int c = inicio; c < cols.size(); c++)
                    t.addCell(celda(cols.get(c).esSumable() ? cols.get(c).formatear(total[c]) : "",
                            fBlanco, acento, alinear(cols.get(c)), acento));
            }

            private void filaSubtotal(PdfPTable t, double[] sub, int cantidad) {
                List<ColumnaReporte> cols = rep.columnas;
                int primeraSuma = -1;
                for (int c = 0; c < cols.size(); c++) if (cols.get(c).esSumable()) { primeraSuma = c; break; }
                if (primeraSuma < 0) return;
                int span = primeraSuma + (rep.numerarFilas ? 1 : 0);
                Color bg = new Color(0xec, 0xf0, 0xf1);
                PdfPCell et = celda("Subtotal (" + cantidad + ")", fBold, bg, Element.ALIGN_RIGHT, claro);
                et.setColspan(Math.max(span, 1));
                t.addCell(et);
                for (int c = primeraSuma; c < cols.size(); c++)
                    t.addCell(celda(cols.get(c).esSumable() ? cols.get(c).formatear(sub[c]) : "", fBold, bg, alinear(cols.get(c)), claro));
            }

            PdfPTable resumen(Map<String, String> datos) {
                PdfPTable t = new PdfPTable(new float[]{40, 25});
                t.setHorizontalAlignment(Element.ALIGN_RIGHT);
                t.setWidthPercentage(45);
                t.setKeepTogether(true);
                PdfPCell cab = celda("RESUMEN", fBlanco, primario, Element.ALIGN_LEFT, primario);
                cab.setColspan(2);
                t.addCell(cab);
                datos.forEach((k, v) -> {
                    t.addCell(celda(k, fBold, claro, Element.ALIGN_LEFT, claro));
                    t.addCell(celda(v, fNormal, Color.WHITE, Element.ALIGN_RIGHT, claro));
                });
                return t;
            }

            PdfPTable sinDatos() {
                PdfPTable t = new PdfPTable(1);
                t.setWidthPercentage(100);
                PdfPCell c = celda("No se encontraron datos para los criterios seleccionados.",
                        fSub, claro, Element.ALIGN_CENTER, claro);
                c.setPadding(20);
                t.addCell(c);
                return t;
            }

            // ---------------- helpers ----------------
            PdfPCell celda(String texto, Font f, Color bg, int align, Color borde) {
                PdfPCell c = new PdfPCell(new Phrase(texto == null ? "" : texto, f));
                c.setBackgroundColor(bg);
                c.setHorizontalAlignment(align);
                c.setBorderColor(borde);
                c.setPadding(4);
                return c;
            }

            int alinear(ColumnaReporte c) {
                return switch (c.alineacionEfectiva()) {
                    case DERECHA -> Element.ALIGN_RIGHT;
                    case CENTRO -> Element.ALIGN_CENTER;
                    default -> Element.ALIGN_LEFT;
                };
            }

            Paragraph espacio(float alto) {
                Paragraph p = new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, alto));
                p.setLeading(alto);
                return p;
            }

            // ---------------- PIE + MINI-CABECERA (evento por página) ----------------
            final class PieYMiniCabecera extends PdfPageEventHelper {
                PdfTemplate total;
                BaseFont bf;

                @Override public void onOpenDocument(PdfWriter w, Document d) {
                    total = w.getDirectContent().createTemplate(40, 12);
                    try { bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false); }
                    catch (Exception e) { throw new IllegalStateException(e); }
                }

                @Override public void onEndPage(PdfWriter w, Document d) {
                    PdfContentByte cb = w.getDirectContent();
                    float izq = d.left(), der = d.right();
                    // línea del pie
                    cb.setColorStroke(claro);
                    cb.setLineWidth(1);
                    cb.moveTo(izq, d.bottom() - 10);
                    cb.lineTo(der, d.bottom() - 10);
                    cb.stroke();
                    cb.setColorFill(Color.GRAY);
                    cb.beginText();
                    cb.setFontAndSize(bf, 8);
                    cb.showTextAligned(Element.ALIGN_LEFT, rep.titulo, izq, d.bottom() - 24, 0);
                    cb.endText();
                    String txt = "Página " + w.getPageNumber() + " de ";
                    cb.beginText();
                    cb.setFontAndSize(bf, 8);
                    cb.showTextAligned(Element.ALIGN_RIGHT, txt, der - 14, d.bottom() - 24, 0);
                    cb.endText();
                    cb.addTemplate(total, der - 14, d.bottom() - 24);
                    // mini-cabecera desde la 2.ª hoja
                    if (w.getPageNumber() > 1) {
                        cb.beginText();
                        cb.setFontAndSize(bf, 8);
                        cb.showTextAligned(Element.ALIGN_LEFT, rep.titulo + " (continuación)", izq, d.top() + 14, 0);
                        cb.endText();
                    }
                }

                @Override public void onCloseDocument(PdfWriter w, Document d) {
                    total.beginText();
                    total.setFontAndSize(bf, 8);
                    total.setColorFill(Color.GRAY);
                    total.showTextAligned(Element.ALIGN_LEFT, String.valueOf(w.getPageNumber() - 1), 0, 0, 0);
                    total.endText();
                }
            }
        }
    }
    ```

??? example "Código completo de `PdfVisorPane.java` (135 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/PdfVisorPane.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import javafx.concurrent.Task;
    import javafx.geometry.Insets;
    import javafx.geometry.Pos;
    import javafx.scene.control.Button;
    import javafx.scene.control.Label;
    import javafx.scene.control.ScrollPane;
    import javafx.scene.control.ToolBar;
    import javafx.scene.image.ImageView;
    import javafx.scene.image.PixelFormat;
    import javafx.scene.image.WritableImage;
    import javafx.scene.layout.BorderPane;
    import javafx.scene.layout.VBox;
    import org.apache.pdfbox.Loader;
    import org.apache.pdfbox.pdmodel.PDDocument;
    import org.apache.pdfbox.rendering.PDFRenderer;

    import java.awt.image.BufferedImage;
    import java.util.ArrayList;
    import java.util.List;

    /**
     * Visor de PDF embebible en cualquier layout JavaFX. Recibe los bytes del PDF,
     * renderiza cada página como imagen (PDFBox) y las muestra en un scroll continuo
     * con zoom. No toca el disco.
     */
    public class PdfVisorPane extends BorderPane {

        private static final double DPI_BASE = 96;
        private static final double[] ZOOMS = {0.5, 0.75, 1.0, 1.25, 1.5, 2.0};

        private final VBox paginas = new VBox(12);
        private final ScrollPane scroll = new ScrollPane();
        private final Label lblZoom = new Label("100%");
        private final Label lblPaginas = new Label("");
        private final Label lblMensaje = new Label("Seleccione los filtros y presione «Generar».");

        private byte[] pdf;
        private int zoomIdx = 2;
        private long version;   // evita que un render lento pise a uno más reciente

        public PdfVisorPane() {
            paginas.setAlignment(Pos.TOP_CENTER);
            paginas.setPadding(new Insets(16));
            paginas.setStyle("-fx-background-color: #6b6f73;");
            lblMensaje.setStyle("-fx-text-fill: white; -fx-font-size: 14;");
            paginas.getChildren().add(lblMensaje);

            scroll.setContent(paginas);
            scroll.setFitToWidth(true);
            scroll.setStyle("-fx-background: #6b6f73;");
            setCenter(scroll);

            Button menos = new Button("−"), mas = new Button("+"), ajustar = new Button("100%");
            menos.setOnAction(e -> cambiarZoom(-1));
            mas.setOnAction(e -> cambiarZoom(+1));
            ajustar.setOnAction(e -> { zoomIdx = 2; renderizar(); });
            ToolBar barra = new ToolBar(menos, lblZoom, mas, ajustar, lblPaginas);
            setTop(barra);
        }

        /** Muestra el PDF (null limpia el visor). */
        public void mostrar(byte[] pdfBytes) {
            this.pdf = pdfBytes;
            renderizar();
        }

        public void mensaje(String texto) {
            this.pdf = null;
            version++;
            lblMensaje.setText(texto);
            paginas.getChildren().setAll(lblMensaje);
            lblPaginas.setText("");
        }

        public byte[] getPdf() { return pdf; }

        private void cambiarZoom(int delta) {
            int n = Math.max(0, Math.min(ZOOMS.length - 1, zoomIdx + delta));
            if (n == zoomIdx) return;
            zoomIdx = n;
            renderizar();
        }

        private void renderizar() {
            lblZoom.setText((int) (ZOOMS[zoomIdx] * 100) + "%");
            if (pdf == null) return;
            final byte[] datos = pdf;
            final float dpi = (float) (DPI_BASE * ZOOMS[zoomIdx] * 1.5); // 1.5 = nitidez en pantallas HiDPI
            final long mia = ++version;

            Task<List<WritableImage>> tarea = new Task<>() {
                @Override protected List<WritableImage> call() throws Exception {
                    List<WritableImage> imgs = new ArrayList<>();
                    try (PDDocument doc = Loader.loadPDF(datos)) {
                        PDFRenderer r = new PDFRenderer(doc);
                        for (int i = 0; i < doc.getNumberOfPages(); i++)
                            imgs.add(aFx(r.renderImageWithDPI(i, dpi)));
                    }
                    return imgs;
                }
            };
            tarea.setOnSucceeded(e -> {
                if (mia != version) return;
                List<WritableImage> imgs = tarea.getValue();
                paginas.getChildren().clear();
                for (WritableImage img : imgs) {
                    ImageView iv = new ImageView(img);
                    iv.setPreserveRatio(true);
                    iv.setFitWidth(img.getWidth() / 1.5);
                    iv.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,.5), 8, 0, 0, 2);");
                    paginas.getChildren().add(iv);
                }
                lblPaginas.setText("   " + imgs.size() + (imgs.size() == 1 ? " página" : " páginas"));
            });
            tarea.setOnFailed(e -> {
                if (mia != version) return;
                Throwable ex = tarea.getException();
                mensaje("No se pudo mostrar el PDF: " + (ex == null ? "" : ex.getMessage()));
            });
            Thread t = new Thread(tarea, "pdf-render");
            t.setDaemon(true);
            t.start();
        }

        /** BufferedImage → WritableImage sin depender de javafx.swing. */
        private static WritableImage aFx(BufferedImage bi) {
            int w = bi.getWidth(), h = bi.getHeight();
            int[] px = bi.getRGB(0, 0, w, h, null, 0, w);
            WritableImage wi = new WritableImage(w, h);
            wi.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), px, 0, w);
            return wi;
        }
    }
    ```

??? example "Código completo de `ReportePanel.java` (282 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/reporte/ReportePanel.java"
    package pe.edu.upeu.sysventas.components.reporte;

    import javafx.application.Platform;
    import javafx.concurrent.Task;
    import javafx.geometry.Insets;
    import javafx.geometry.Pos;
    import javafx.scene.Node;
    import javafx.scene.control.*;
    import javafx.scene.layout.*;
    import javafx.stage.FileChooser;

    import java.io.File;
    import java.nio.file.Files;
    import java.time.LocalDate;
    import java.util.LinkedHashMap;
    import java.util.List;
    import java.util.Map;

    /**
     * COMPONENTE LISTO PARA USAR: formulario de filtros + visor PDF.
     *
     * <pre>
     * ReportePanel panel = new ReportePanel(reporteVentas, reporteProductos); // 1 o varios reportes
     * tab.setContent(panel);
     * </pre>
     *
     * - Con varios reportes aparece un selector.
     * - Los filtros se construyen solos a partir de {@link ParametroReporte}.
     * - «Generar» ejecuta la fuente de datos y el PDF en segundo plano y lo muestra en el visor.
     * - «Guardar PDF» y «Abrir/Imprimir» trabajan sobre el PDF ya generado.
     */
    public class ReportePanel extends BorderPane {

        private final List<Reporte> reportes;
        private final ComboBox<Reporte> cmbReporte = new ComboBox<>();
        private final FlowPane zonaFiltros = new FlowPane(12, 8);
        private final Map<String, Node> controles = new LinkedHashMap<>();
        private final PdfVisorPane visor = new PdfVisorPane();
        private final Button btnGenerar = new Button("▶  Generar");
        private final Button btnGuardar = new Button("⬇  Guardar PDF");
        private final Button btnImprimir = new Button("🖨  Imprimir");
        private final Label lblEstado = new Label();
        private final ProgressIndicator progreso = new ProgressIndicator();

        private Reporte actual;
        private String nombreArchivoSugerido = "reporte.pdf";

        public ReportePanel(Reporte... reportes) {
            this(List.of(reportes));
        }

        public ReportePanel(List<Reporte> reportes) {
            if (reportes.isEmpty()) throw new IllegalArgumentException("Se requiere al menos un reporte");
            this.reportes = reportes;

            // ---------- barra superior: selector + filtros + acciones ----------
            Label titulo = new Label("Reporte:");
            titulo.setStyle("-fx-font-weight: bold;");
            cmbReporte.getItems().addAll(reportes);
            cmbReporte.setConverter(new javafx.util.StringConverter<>() {
                @Override public String toString(Reporte r) { return r == null ? "" : r.titulo(); }
                @Override public Reporte fromString(String s) { return null; }
            });
            cmbReporte.valueProperty().addListener((o, a, n) -> { if (n != null) seleccionar(n); });
            HBox selector = new HBox(8, titulo, cmbReporte);
            selector.setAlignment(Pos.CENTER_LEFT);
            selector.setVisible(reportes.size() > 1);
            selector.setManaged(reportes.size() > 1);

            estilizar(btnGenerar, "#27ae60");
            estilizar(btnGuardar, "#e74c3c");
            estilizar(btnImprimir, "#7f8c8d");
            btnGuardar.setDisable(true);
            btnImprimir.setDisable(true);
            btnGenerar.setDefaultButton(true);
            btnGenerar.setOnAction(e -> generar());
            btnGuardar.setOnAction(e -> guardar());
            btnImprimir.setOnAction(e -> imprimir());

            progreso.setPrefSize(20, 20);
            progreso.setVisible(false);
            Region espacio = new Region();
            HBox.setHgrow(espacio, Priority.ALWAYS);
            HBox acciones = new HBox(8, btnGenerar, btnGuardar, btnImprimir, progreso, espacio, lblEstado);
            acciones.setAlignment(Pos.CENTER_LEFT);

            zonaFiltros.setAlignment(Pos.BOTTOM_LEFT);
            VBox superior = new VBox(10, selector, zonaFiltros, acciones);
            superior.setPadding(new Insets(10, 12, 10, 12));
            superior.setStyle("-fx-background-color: -fx-base; -fx-border-color: derive(-fx-base,-15%); -fx-border-width: 0 0 1 0;");

            setTop(superior);
            setCenter(visor);
            seleccionar(reportes.get(0));
            cmbReporte.getSelectionModel().select(reportes.get(0));
        }

        // ------------------------------------------------------------------ API pública

        /** Genera el reporte actual con los valores del formulario. */
        public void generar() {
            final Map<String, Object> valores;
            try {
                valores = leerValores();
            } catch (IllegalArgumentException ex) {
                alerta(Alert.AlertType.WARNING, "Datos de entrada", ex.getMessage());
                return;
            }
            final Reporte rep = actual;
            btnGenerar.setDisable(true);
            btnGuardar.setDisable(true);
            btnImprimir.setDisable(true);
            progreso.setVisible(true);
            lblEstado.setText("Generando…");

            Task<byte[]> tarea = new Task<>() {
                @Override protected byte[] call() throws Exception { return ReportePdf.generar(rep, valores); }
            };
            tarea.setOnSucceeded(e -> {
                visor.mostrar(tarea.getValue());
                nombreArchivoSugerido = rep.titulo().toLowerCase().replaceAll("[^a-z0-9]+", "_") + "_" + LocalDate.now() + ".pdf";
                terminar("Listo (" + (tarea.getValue().length / 1024 + 1) + " KB)", true);
            });
            tarea.setOnFailed(e -> {
                Throwable ex = tarea.getException();
                ex.printStackTrace();
                visor.mensaje("No se pudo generar el reporte.");
                terminar("Error", false);
                alerta(Alert.AlertType.ERROR, "Error al generar el reporte", ex.getMessage() == null ? ex.toString() : ex.getMessage());
            });
            Thread t = new Thread(tarea, "reporte-gen");
            t.setDaemon(true);
            t.start();
        }

        /** Asigna un valor a un parámetro desde código (p.ej. precargar fechas). */
        public void setValor(String clave, Object valor) {
            Node n = controles.get(clave);
            if (n instanceof DatePicker dp) dp.setValue((LocalDate) valor);
            else if (n instanceof TextField tf) tf.setText(valor == null ? "" : valor.toString());
            else if (n instanceof ComboBox<?> cb) { @SuppressWarnings("unchecked") ComboBox<Object> c = (ComboBox<Object>) cb; c.setValue(valor); }
            else if (n instanceof CheckBox ck) ck.setSelected(Boolean.TRUE.equals(valor));
        }

        public byte[] getPdf() { return visor.getPdf(); }
        public PdfVisorPane getVisor() { return visor; }

        // ------------------------------------------------------------------ internos

        private void seleccionar(Reporte r) {
            this.actual = r;
            controles.clear();
            zonaFiltros.getChildren().clear();
            for (ParametroReporte p : r.parametros()) {
                Node ctl = crearControl(p);
                controles.put(p.clave(), ctl);
                Label et = new Label(p.etiqueta() + (p.esRequerido() ? " *" : ""));
                et.setStyle("-fx-font-size: 11; -fx-text-fill: gray;");
                if (p.tipo() == ParametroReporte.Tipo.BOOLEANO) zonaFiltros.getChildren().add(ctl);
                else zonaFiltros.getChildren().add(new VBox(2, et, ctl));
            }
            visor.mensaje("Seleccione los filtros y presione «Generar».");
            btnGuardar.setDisable(true);
            btnImprimir.setDisable(true);
            lblEstado.setText("");
        }

        private Node crearControl(ParametroReporte p) {
            return switch (p.tipo()) {
                case FECHA -> {
                    DatePicker dp = new DatePicker((LocalDate) p.valorInicial());
                    dp.setPrefWidth(140);
                    yield dp;
                }
                case NUMERO -> {
                    TextField tf = new TextField(p.valorInicial() == null ? "" : p.valorInicial().toString());
                    tf.setPrefWidth(110);
                    tf.textProperty().addListener((o, a, n) -> { if (!n.matches("-?\\d*([.]\\d*)?")) tf.setText(a); });
                    yield tf;
                }
                case LISTA -> {
                    ComboBox<String> cb = new ComboBox<>();
                    cb.getItems().addAll(p.opciones());
                    cb.setValue((String) p.valorInicial());
                    cb.setPrefWidth(170);
                    yield cb;
                }
                case BOOLEANO -> new CheckBox(p.etiqueta()) {{ setSelected(Boolean.TRUE.equals(p.valorInicial())); }};
                default -> {
                    TextField tf = new TextField(p.valorInicial() == null ? "" : p.valorInicial().toString());
                    tf.setPrefWidth(180);
                    tf.setPromptText(p.etiqueta());
                    yield tf;
                }
            };
        }

        /** Lee y valida los controles. Lanza IllegalArgumentException con un mensaje apto para el usuario. */
        private Map<String, Object> leerValores() {
            Map<String, Object> v = new LinkedHashMap<>();
            for (ParametroReporte p : actual.parametros()) {
                Node n = controles.get(p.clave());
                Object valor = switch (p.tipo()) {
                    case FECHA -> ((DatePicker) n).getValue();
                    case NUMERO -> {
                        String s = ((TextField) n).getText().trim();
                        yield s.isEmpty() || s.equals("-") || s.equals(".") ? null : Double.valueOf(s);
                    }
                    case LISTA -> ((ComboBox<?>) n).getValue();
                    case BOOLEANO -> ((CheckBox) n).isSelected();
                    default -> {
                        String s = ((TextField) n).getText().trim();
                        yield s.isEmpty() ? null : s;
                    }
                };
                if (p.esRequerido() && (valor == null || valor.toString().isBlank()))
                    throw new IllegalArgumentException("El campo «" + p.etiqueta() + "» es obligatorio.");
                v.put(p.clave(), valor);
            }
            if (v.get("desde") instanceof LocalDate d && v.get("hasta") instanceof LocalDate h && d.isAfter(h))
                throw new IllegalArgumentException("La fecha «Desde» no puede ser posterior a «Hasta».");
            return v;
        }

        private void terminar(String estado, boolean ok) {
            progreso.setVisible(false);
            btnGenerar.setDisable(false);
            btnGuardar.setDisable(!ok);
            btnImprimir.setDisable(!ok);
            lblEstado.setText(estado);
        }

        private void guardar() {
            byte[] pdf = visor.getPdf();
            if (pdf == null) return;
            FileChooser fc = new FileChooser();
            fc.setTitle("Guardar reporte como PDF");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF (*.pdf)", "*.pdf"));
            fc.setInitialFileName(nombreArchivoSugerido);
            File f = fc.showSaveDialog(getScene().getWindow());
            if (f == null) return;
            try {
                Files.write(f.toPath(), pdf);
                lblEstado.setText("Guardado: " + f.getName());
            } catch (Exception ex) {
                alerta(Alert.AlertType.ERROR, "No se pudo guardar", ex.getMessage());
            }
        }

        /** Escribe un PDF temporal y lo envía a imprimir con la aplicación del sistema (o lo abre si no hay opción). */
        private void imprimir() {
            byte[] pdf = visor.getPdf();
            if (pdf == null) return;
            Thread t = new Thread(() -> {
                try {
                    File tmp = File.createTempFile("reporte_", ".pdf");
                    tmp.deleteOnExit();
                    Files.write(tmp.toPath(), pdf);
                    java.awt.Desktop d = java.awt.Desktop.getDesktop();
                    if (d.isSupported(java.awt.Desktop.Action.PRINT)) d.print(tmp);
                    else d.open(tmp);
                } catch (Exception ex) {
                    Platform.runLater(() -> alerta(Alert.AlertType.ERROR, "No se pudo imprimir",
                            "Guarde el PDF y ábralo con su visor para imprimirlo.\n" + ex.getMessage()));
                }
            }, "reporte-print");
            t.setDaemon(true);
            t.start();
        }

        private static void estilizar(Button b, String color) {
            b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-cursor: hand;");
        }

        private void alerta(Alert.AlertType tipo, String cabecera, String detalle) {
            Alert a = new Alert(tipo);
            a.setTitle("Reportes");
            a.setHeaderText(cabecera);
            a.setContentText(detalle);
            a.showAndWait();
        }
    }
    ```

| Clase | Responsabilidad |
|---|---|
| `ColumnaReporte` / `ParametroReporte` | Describen una columna y un filtro. |
| `Reporte` | La definición completa (Builder). |
| `ReportePdf` | Motor: definición + filtros → bytes PDF (OpenPDF). |
| `PdfVisorPane` | Muestra los bytes PDF como imágenes con zoom (PDFBox, en un `Task`). |
| `ReportePanel` | Componente listo: formulario de filtros + visor; genera en segundo plano. |

**Producto del paso:** compila.

### 3.6 Crear el repositorio, el servicio y la pantalla de reportes

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ReporteRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.repository.helper.SqlHelper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class ReporteRepository extends SqlHelper<Object[]> {

    @Override
    protected Object[] mapRow(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        Object[] fila = new Object[md.getColumnCount()];
        for (int i = 0; i < fila.length; i++) fila[i] = rs.getObject(i + 1);
        return fila;
    }

    /**
     * Columnas: fecha, documento (serie-número), tipo, cliente, base, igv, total.
     * Los filtros tipoDoc y cliente son opcionales (null = sin filtrar).
     */
    public List<Object[]> ventasPorFecha(LocalDate desde, LocalDate hasta, String tipoDoc, String cliente) {
        StringBuilder sql = new StringBuilder(
                "SELECT v.fecha_gener, v.serie || '-' || v.num_doc, v.tipo_doc, c.nombres, " +
                "v.precio_base, v.igv, v.precio_total " +
                "FROM venta v JOIN cliente c ON c.dniruc = v.dniruc " +
                "WHERE v.fecha_gener BETWEEN ? AND ? AND v.estado = 'REGISTRADA' ");
        List<Object> args = new ArrayList<>(List.of(java.sql.Date.valueOf(desde), java.sql.Date.valueOf(hasta)));
        if (tipoDoc != null) { sql.append("AND UPPER(v.tipo_doc) = UPPER(?) "); args.add(tipoDoc); }
        if (cliente != null) { sql.append("AND UPPER(c.nombres) LIKE UPPER(?) "); args.add("%" + cliente + "%"); }
        sql.append("ORDER BY v.fecha_gener, v.id_venta");
        return executeQuery(sql.toString(), args.toArray());
    }

    /**
     * Columnas: categoría, producto, stock, precio unitario, valor (stock * pu).
     * Todos los filtros son opcionales (null / false = sin filtrar).
     */
    public List<Object[]> inventario(String producto, Double stockMax, boolean soloStockBajo, double umbralBajo) {
        StringBuilder sql = new StringBuilder(
                "SELECT ca.nombre, pr.nombre, pr.stock, pr.pu, pr.stock * pr.pu " +
                "FROM producto pr JOIN categoria ca ON ca.id_categoria = pr.id_categoria WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (producto != null) { sql.append("AND UPPER(pr.nombre) LIKE UPPER(?) "); args.add("%" + producto + "%"); }
        if (stockMax != null) { sql.append("AND pr.stock <= ? "); args.add(stockMax); }
        if (soloStockBajo) { sql.append("AND pr.stock <= ? "); args.add(umbralBajo); }
        sql.append("ORDER BY ca.nombre, pr.nombre");
        return executeQuery(sql.toString(), args.toArray());
    }
}
```

`ReporteRepository` extiende `SqlHelper<Object[]>`: cada fila es un arreglo de valores, porque un reporte no corresponde a una sola entidad. Observa cómo arma el SQL: cada filtro opcional agrega su condición **y** su parámetro solo si tiene valor (el texto del usuario nunca se concatena: siempre va como `?`), y el `WHERE v.estado = 'REGISTRADA'`.

```java title="src/main/java/pe/edu/upeu/sysventas/service/IReporteService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.components.reporte.Reporte;

import java.util.List;


public interface IReporteService {
    /** Reporte de ventas por rango de fechas (filtros: tipo de documento, cliente). */
    Reporte reporteVentas();

    /** Inventario valorizado, agrupado por categoría. */
    Reporte reporteInventario();

    /** Todos los reportes que se ofrecen en la pantalla de reportes. */
    List<Reporte> reportesDisponibles();
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/ReporteServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.reporte.ColumnaReporte;
import pe.edu.upeu.sysventas.components.reporte.ParametroReporte;
import pe.edu.upeu.sysventas.components.reporte.Reporte;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.repository.ReporteRepository;
import pe.edu.upeu.sysventas.service.IReporteService;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ReporteServiceImp implements IReporteService {

    private static final String[] EMPRESA = {"MiMarket · SysVentas", "Sistema de Ventas e Inventario"};
    private static final double STOCK_BAJO = 5;

    private final ReporteRepository reporteRepository;

    @Override
    public List<Reporte> reportesDisponibles() {
        return List.of(reporteVentas(), reporteInventario());
    }

    @Override
    public Reporte reporteVentas() {
        LocalDate hoy = LocalDate.now();
        return Reporte.nuevo("Reporte de Ventas")
                .subtitulo("Documentos emitidos en el periodo")
                .empresa(EMPRESA)
                .usuario(usuario())
                .rangoFechas(hoy.withDayOfMonth(1), hoy)
                .parametro(ParametroReporte.lista("tipo", "Tipo de documento", List.of("Todos", "Factura", "Boleta")))
                .parametro(ParametroReporte.texto("cliente", "Cliente contiene"))
                .orientacion(Reporte.Orientacion.HORIZONTAL)
                .columna(ColumnaReporte.fecha("Fecha", 1.2f))
                .columna(ColumnaReporte.texto("Documento", 1.6f))
                .columna(ColumnaReporte.texto("Tipo", 1.2f))
                .columna(ColumnaReporte.texto("Cliente", 4f))
                .columna(ColumnaReporte.moneda("Base", 1.5f).sumar())
                .columna(ColumnaReporte.moneda("IGV", 1.3f).sumar())
                .columna(ColumnaReporte.moneda("Total", 1.5f).sumar())
                .resumen(filas -> {
                    double total = filas.stream().mapToDouble(f -> ColumnaReporte.aNumero(f[6])).sum();
                    Map<String, String> r = new LinkedHashMap<>();
                    r.put("Documentos", String.valueOf(filas.size()));
                    r.put("Venta total", String.format("S/ %,.2f", total));
                    r.put("Promedio por documento", String.format("S/ %,.2f", filas.isEmpty() ? 0.0 : total / filas.size()));
                    return r;
                })
                .notaPie("Montos expresados en soles (PEN). Incluye IGV.")
                .datos(p -> {
                    String tipo = (String) p.get("tipo");
                    return reporteRepository.ventasPorFecha(
                            (LocalDate) p.get("desde"), (LocalDate) p.get("hasta"),
                            tipo == null || "Todos".equals(tipo) ? null : tipo,
                            (String) p.get("cliente"));
                })
                .build();
    }

    @Override
    public Reporte reporteInventario() {
        return Reporte.nuevo("Inventario de Productos")
                .subtitulo("Existencias valorizadas por categoría")
                .empresa(EMPRESA)
                .usuario(usuario())
                .parametro(ParametroReporte.texto("producto", "Producto contiene"))
                .parametro(ParametroReporte.numero("stockMax", "Stock máximo"))
                .parametro(ParametroReporte.booleano("soloBajo", "Solo stock bajo (≤ " + (int) STOCK_BAJO + ")", false))
                .columna(ColumnaReporte.texto("Categoría", 2f))
                .columna(ColumnaReporte.texto("Producto", 4f))
                .columna(ColumnaReporte.decimal("Stock", 1.2f).sumar())
                .columna(ColumnaReporte.moneda("P. Unit.", 1.5f))
                .columna(ColumnaReporte.moneda("Valor", 1.7f).sumar())
                .agruparPor(0)
                .datos(p -> reporteRepository.inventario(
                        (String) p.get("producto"), (Double) p.get("stockMax"),
                        Boolean.TRUE.equals(p.get("soloBajo")), STOCK_BAJO))
                .build();
    }

    private static String usuario() {
        String u = SessionManager.getInstance().getUserName();
        return u == null ? "" : u;
    }
}
```

```xml title="src/main/resources/view/main_reporte.fxml"
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.scene.layout.StackPane?>

<StackPane xmlns="http://javafx.com/javafx"
           xmlns:fx="http://javafx.com/fxml"
           fx:id="contenedor"
           fx:controller="pe.edu.upeu.sysventas.controller.ReporteController"
           prefWidth="1000" prefHeight="650"/>
```

```java title="src/main/java/pe/edu/upeu/sysventas/controller/ReporteController.java"
package pe.edu.upeu.sysventas.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.reporte.ReportePanel;
import pe.edu.upeu.sysventas.service.IReporteService;
@RequiredArgsConstructor
public class ReporteController {

    @FXML private StackPane contenedor;

    private final IReporteService reporteService;


    @FXML
    public void initialize() {
        contenedor.getChildren().add(new ReportePanel(reporteService.reportesDisponibles()));
    }
}
```

**Producto del paso:** compila.

### 3.7 Registrar en el contenedor y el menú; probar

```java title="src/main/java/pe/edu/upeu/sysventas/config/AppContext.java" hl_lines="48 71 97"
package pe.edu.upeu.sysventas.config;

import pe.edu.upeu.sysventas.controller.*;
import pe.edu.upeu.sysventas.repository.*;
import pe.edu.upeu.sysventas.service.*;
import pe.edu.upeu.sysventas.service.impl.*;
import pe.edu.upeu.sysventas.utils.ConsultaDNI;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

public class AppContext {
    // Singleton: una sola instancia en toda la app
    private static AppContext instance;

    public static synchronized AppContext getInstance() {
        if (instance == null) instance = new AppContext();
        return instance;
    }

    // El "directorio": Clase → Objeto
    private final Map<Class<?>, Object> contenedor = new HashMap<>();

    // Constructor privado: aquí se arma toda la aplicación
    private AppContext() {
        registrarRepositorios();
        registrarServicios();
        registrarControladores();
    }

    // CAPA 1 — REPOSITORIOS
    // Cada repositorio sabe hablar con una tabla de la base de datos.
    // No reciben dependencias: solo necesitan la conexión (DatabaseConfig).
    private void registrarRepositorios() {
        registrar(CategoriaRepository.class,     new CategoriaRepository());
        registrar(MarcaRepository.class,         new MarcaRepository());
        registrar(UnidadMedidaRepository.class,  new UnidadMedidaRepository());
        registrar(ProductoRepository.class,      new ProductoRepository());

        registrar(UsuarioRepository.class, new UsuarioRepository());

        registrar(ClienteRepository.class, new ClienteRepository());
        registrar(VentCarritoRepository.class, new VentCarritoRepository());
        registrar(VentaDetalleRepository.class, new VentaDetalleRepository());
        registrar(VentaRepository.class, new VentaRepository());

        registrar(ReporteRepository.class, new ReporteRepository());
    }

    // CAPA 2 — SERVICIOS
    // Cada servicio recibe su repositorio por constructor.
    // Usamos getBean() para buscarlo en el directorio: no creamos nada nuevo.
    private void registrarServicios() {
        registrar(ICategoriaService.class,    new CategoriaServiceImp(   getBean(CategoriaRepository.class)));
        registrar(IMarcaService.class,        new MarcaServiceImp(       getBean(MarcaRepository.class)));
        registrar(IProductoService.class,     new ProductoServiceImp(    getBean(ProductoRepository.class)));
        registrar(IUnidadMedidaService.class, new UnidadMedidaServiceImp(getBean(UnidadMedidaRepository.class)));

        registrar(IUsuarioService.class, new UsuarioServiceImp( getBean(UsuarioRepository.class)));
        registrar(IMenuMenuItemDao.class, new MenuMenuItemDaoImp());

        registrar(ConsultaDNI.class, new ConsultaDNI());
        DataSource ds = DatabaseConfig.getDataSource();
        registrar(IClienteService.class, new ClienteServiceImp( getBean(ClienteRepository.class)));
        registrar(IVentaCarritoService.class, new VentaCarritoServiceImp(getBean(VentCarritoRepository.class)));
        registrar(IVentaDetalleService.class, new VentaDetalleServiceImp(getBean(VentaDetalleRepository.class)));
        registrar(IVentaService.class, new VentaServiceImp(getBean(VentaRepository.class),
                getBean(VentaDetalleRepository.class), getBean(ProductoRepository.class), ds));

        registrar(IReporteService.class, new ReporteServiceImp( getBean(ReporteRepository.class)));
    }

    // CAPA 3 — CONTROLADORES JavaFX
    // Cada controlador recibe los servicios que necesita por constructor.
    // El FXMLLoader los busca aquí a través de setControllerFactory().
    private void registrarControladores() {
        registrar(MainguiController.class, new MainguiController(getBean(IMenuMenuItemDao.class)));
        registrar(ProductoController.class,
                new ProductoController(
                        getBean(IMarcaService.class),
                        getBean(ICategoriaService.class),
                        getBean(IProductoService.class),
                        getBean(IUnidadMedidaService.class)));

        registrar(LoginController.class, new LoginController(getBean(IUsuarioService.class)));

        registrar(VentaController.class,
                new VentaController(
                        getBean(IProductoService.class),
                        getBean(IClienteService.class),
                        getBean(IVentaCarritoService.class),
                        getBean(IUsuarioService.class),
                        getBean(IVentaService.class),
                        getBean(IVentaDetalleService.class),
                        getBean(ConsultaDNI.class)  ));
        registrar(ReporteController.class, new ReporteController(getBean(IReporteService.class)));
        registrar(ClienteController.class, new ClienteController(getBean(IClienteService.class)));
    }

    // API del contenedor — estos dos métodos son todo lo que hace la DI
    /** Guarda un objeto en el directorio, indexado por su tipo o interfaz. */
    private void registrar(Class<?> tipo, Object bean) {
        contenedor.put(tipo, bean);
    }

    /**
     * Busca y devuelve un objeto por su tipo o interfaz.
     * Equivale a lo que hace Spring/Micronaut con @Inject automáticamente.
     */
    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> tipo) {
        Object bean = contenedor.get(tipo);
        if (bean == null) {
            // Búsqueda por compatibilidad: sirve cuando se pide una interfaz
            // y el objeto guardado es su implementación concreta.
            bean = contenedor.values().stream()
                    .filter(b -> tipo.isAssignableFrom(b.getClass()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException(
                            "Bean no encontrado: " + tipo.getName() +
                                    "\n→ ¿Lo registraste en AppContext?"));
        }
        return (T) bean;
    }
}
```

- [ ] En `MenuMenuItemDaoImp` reemplaza el comentario `// S14: ...` por el ítem de reportes y agrégalo a los perfiles Root (ya ve todo), Administrador y Reporte:

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/MenuMenuItemDaoImp.java" hl_lines="28-30 39 46"
package pe.edu.upeu.sysventas.service.impl;

import pe.edu.upeu.sysventas.dto.MenuMenuItenTO;
import pe.edu.upeu.sysventas.service.IMenuMenuItemDao;

import java.util.*;

public class MenuMenuItemDaoImp implements IMenuMenuItemDao {
    @Override
    public List<MenuMenuItenTO> listaAccesos(String perfil, Properties idioma) {

        List<MenuMenuItenTO> lista = new ArrayList<>();

        lista.add(new MenuMenuItenTO("miprincipal", "/view/login.fxml", idioma.getProperty("menu.nombre.principal"),
                idioma.getProperty("menuitem.nombre.salir"), "Salir", "C"));

        lista.add(new MenuMenuItenTO("miproducto", "/view/main_producto.fxml",
                idioma.getProperty("menu.nombre.producto"), idioma.getProperty("menuitem.nombre.producto"), "Gestión Productos", "T"));

        lista.add(new MenuMenuItenTO("micliente", "/view/main_cliente.fxml",
                idioma.getProperty("menu.nombre.venta"), idioma.getProperty("menuitem.nombre.cliente"),
                "Gestionar Cliente", "T"));

        lista.add(new MenuMenuItenTO("miventa", "/view/main_venta.fxml",
                idioma.getProperty("menu.nombre.venta"), idioma.getProperty("menuitem.nombre.venta"),
                "Gestionar Ventas", "T"));

        lista.add(new MenuMenuItenTO("mireporte", "/view/main_reporte.fxml",
                idioma.getProperty("menu.nombre.reporte"), idioma.getProperty("menuitem.nombre.reporte"),
                "Gestionar Reportes", "T"));

        List<MenuMenuItenTO> accesoReal = new ArrayList<>();

        accesoReal.add(lista.get(0));
        switch (perfil) {
            case "Administrador":
                accesoReal.add(lista.get(1)); // miproducto
                accesoReal.add(lista.get(2)); // micliente
                accesoReal.add(lista.get(4)); // mireporte
                break;
            case "Root":
                accesoReal = lista;
                break;
            case "Reporte":
                accesoReal.add(lista.get(2)); // micliente
                accesoReal.add(lista.get(4)); // mireporte
                break;
            default:
                // Perfil desconocido: solo puede cerrar sesión
                break;
        }
        return accesoReal;

    }


    @Override
    public Map<String, String[]> accesosAutorizados(List<MenuMenuItenTO> accesos) {
        Map<String, String[]> menuConfig = new HashMap<>();
        for (MenuMenuItenTO menu : accesos) {
            menuConfig.put("mi" + menu.getIdNombreObj(),  new String[]{menu.getRutaFile(), menu.getNombreTab(),menu.getTipoTab() });
        }
        return menuConfig;
    }

    @Override
    public int[] contarMenuMunuItem(List<MenuMenuItenTO> data) {
        int menui = 0, menuitem = 0;
        String menuN = "";
        for (MenuMenuItenTO mmiItem : data) {
            if (!mmiItem.getMenunombre().equals(menuN)) {
                menuN = mmiItem.getMenunombre();
                menui++;
            }
            if (!mmiItem.getMenuitemnombre().equals("")) {
                menuitem++;
            }
        }
        return new int[]{menui, menuitem};
    }
}
```

- [ ] Ejecuta `App`, entra como `admin` y prueba:
    1. Registra una venta a *Clientes varios* → aparece el visor con la **BOLETA DE VENTA ELECTRÓNICA** B001-…, ítems, op. gravadas, IGV y total. En la consola: `Impresión omitida: ...` (no hay ticketera; la venta se registró igual).
    2. Registra una venta a un cliente con RUC (11 dígitos) → **FACTURA ELECTRÓNICA** F001-….
    3. *Reporte → Reportes*: elige *Reporte de Ventas* con el rango del mes → aparecen tus ventas con totales; mientras se genera, la ventana **no se congela**.
    4. Filtra por tipo *Factura* → solo la factura.
    5. Elige *Inventario de Productos* → productos agrupados por categoría con su valor; marca *Solo stock bajo*.

**Producto del paso:** las cinco pruebas se comportan como se describe.

### 3.8 Empaquetar la aplicación

- [ ] Mueve la base de datos a la carpeta del usuario (un programa instalado no puede escribir en *Archivos de programa*). En `application.properties`:

```properties title="src/main/resources/application.properties" hl_lines="2-3 5"
# ============================================================
# Base de datos H2 embebida en la carpeta del usuario (~/mimarket/sysventas.mv.db).
# S14: así el programa instalado puede escribir aunque esté en "Archivos de programa".
# ============================================================
db.url=jdbc:h2:file:~/mimarket/sysventas
db.username=sa
db.password=
# ============================================================
# DDL: crea tablas y datos iniciales al arrancar (idempotente)
# ============================================================
db.ddl.auto=true
db.ddl.script=schema_sv.sql
```

- [ ] En `DatabaseConfig`, cambia también la URL por defecto (la que se usa si falta `application.properties`):

??? example "Código completo de `DatabaseConfig.java` (138 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/config/DatabaseConfig.java" hl_lines="36"
    package pe.edu.upeu.sysventas.config;

    import com.zaxxer.hikari.HikariConfig;
    import com.zaxxer.hikari.HikariDataSource;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;

    import javax.sql.DataSource;
    import java.io.IOException;
    import java.io.InputStream;
    import java.nio.charset.StandardCharsets;
    import java.sql.Connection;
    import java.sql.SQLException;
    import java.sql.Statement;
    import java.util.Properties;
    import java.util.stream.Collectors;

    /**
     * Configuración de la base de datos H2 (embebida, en archivo o en memoria) con pool HikariCP.
     *
     * <p>Propiedades opcionales en {@code application.properties}:
     * <ul>
     *   <li>{@code db.url} (por defecto {@value #DEFAULT_URL})</li>
     *   <li>{@code db.username} (por defecto {@value #DEFAULT_USER})</li>
     *   <li>{@code db.password} (por defecto vacío)</li>
     *   <li>{@code db.ddl.auto} (por defecto {@code true})</li>
     *   <li>{@code db.ddl.script} (por defecto {@value #DEFAULT_SCRIPT})</li>
     * </ul>
     */
    public final class DatabaseConfig {

        private static final Logger LOG = LoggerFactory.getLogger(DatabaseConfig.class);

        private static final String PROPERTIES_FILE = "application.properties";

        private static final String DEFAULT_URL = "jdbc:h2:file:~/mimarket/sysventas";
        private static final String DEFAULT_USER = "sa";
        private static final String DEFAULT_SCRIPT = "schema_sv.sql";

        private static volatile HikariDataSource dataSource;

        private DatabaseConfig() {
        }

        /** Inicializa el pool y ejecuta el DDL una sola vez. */
        public static synchronized void init() {
            if (dataSource != null) {
                return;
            }
            Properties props = loadProperties();
            String url = props.getProperty("db.url", DEFAULT_URL);

            HikariDataSource ds = createDataSource(url, props);
            try {
                if (Boolean.parseBoolean(props.getProperty("db.ddl.auto", "true"))) {
                    runScript(ds, props.getProperty("db.ddl.script", DEFAULT_SCRIPT));
                }
            } catch (RuntimeException e) {
                ds.close();
                throw e;
            }
            dataSource = ds;
            LOG.info("H2 listo: {}", url);
        }

        public static DataSource getDataSource() {
            if (dataSource == null) {
                init();
            }
            return dataSource;
        }

        public static Connection getConnection() throws SQLException {
            return getDataSource().getConnection();
        }

        /** Cierra el pool. Una base H2 en memoria se pierde al cerrar su última conexión. */
        public static synchronized void shutdown() {
            if (dataSource != null) {
                dataSource.close();
                dataSource = null;
            }
        }

        private static HikariDataSource createDataSource(String url, Properties props) {
            HikariConfig config = new HikariConfig();
            config.setPoolName("SysVentasPool");
            config.setDriverClassName("org.h2.Driver");
            config.setJdbcUrl(url);
            config.setUsername(props.getProperty("db.username", DEFAULT_USER));
            config.setPassword(props.getProperty("db.password", ""));
            // App de escritorio con un solo usuario: un pool pequeño es suficiente.
            config.setMaximumPoolSize(5);
            try {
                return new HikariDataSource(config);
            } catch (RuntimeException e) {
                throw new IllegalStateException("No fue posible abrir la base de datos H2: " + url, e);
            }
        }

        private static Properties loadProperties() {
            try (InputStream in = DatabaseConfig.class.getResourceAsStream("/" + PROPERTIES_FILE)) {
                if (in == null) {
                    throw new IllegalStateException("No se encontró " + PROPERTIES_FILE);
                }
                Properties props = new Properties();
                props.load(in);
                return props;
            } catch (IOException e) {
                throw new IllegalStateException("Error leyendo " + PROPERTIES_FILE, e);
            }
        }

        /** Ejecuta el script DDL (idempotente) sentencia por sentencia. */
        private static void runScript(DataSource ds, String script) {
            try (InputStream in = DatabaseConfig.class.getResourceAsStream("/" + script)) {
                if (in == null) {
                    LOG.warn("No se encontró el script DDL {}", script);
                    return;
                }
                String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                        .lines()
                        .filter(line -> !line.strip().startsWith("--"))
                        .collect(Collectors.joining("\n"));

                try (Connection conn = ds.getConnection(); Statement stmt = conn.createStatement()) {
                    for (String statement : sql.split(";")) {
                        if (!statement.isBlank()) {
                            stmt.execute(statement);
                        }
                    }
                }
                LOG.info("DDL ejecutado: {}", script);
            } catch (IOException | SQLException e) {
                throw new IllegalStateException("Error ejecutando el script " + script, e);
            }
        }
    }
    ```

!!! info "Tu base cambia de lugar"
    Desde ahora la base está en `C:\Users\<tu-usuario>\mimarket\`. La carpeta `data` del proyecto ya no se usa; si necesitas recrear la base, borra `mimarket\sysventas.mv.db` con la app cerrada.

- [ ] Agrega al `pom.xml`, dentro de `<plugins>` y antes del `javafx-maven-plugin`, la copia del JAR y sus librerías a `target/dist`:

```xml title="pom.xml (fragmento)"
            <!-- S14 · Distribución: "mvn clean package" deja en target/dist el JAR de la app
                 y todas sus librerías, listo para jpackage -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-jar-plugin</artifactId>
                <version>3.4.2</version>
                <configuration>
                    <outputDirectory>${project.build.directory}/dist</outputDirectory>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-dependency-plugin</artifactId>
                <version>3.8.1</version>
                <executions>
                    <execution>
                        <id>copiar-librerias</id>
                        <phase>package</phase>
                        <goals>
                            <goal>copy-dependencies</goal>
                        </goals>
                        <configuration>
                            <outputDirectory>${project.build.directory}/dist</outputDirectory>
                            <includeScope>runtime</includeScope>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
```

??? example "`pom.xml` final completo (para comparar)"
    ```xml title="pom.xml"
    <?xml version="1.0" encoding="UTF-8"?>
    <project xmlns="http://maven.apache.org/POM/4.0.0"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
        <modelVersion>4.0.0</modelVersion>

        <groupId>pe.edu.upeu</groupId>
        <artifactId>SysVentas</artifactId>
        <version>1.0-SNAPSHOT</version>
        <name>SysVentas</name>

        <properties>
            <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
            <maven.compiler.release>21</maven.compiler.release>
            <javafx.version>21.0.6</javafx.version>
            <lombok.version>1.18.46</lombok.version>
        </properties>

        <dependencies>
            <!-- Interfaz gráfica -->
            <dependency>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-controls</artifactId>
                <version>${javafx.version}</version>
            </dependency>
            <dependency>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-fxml</artifactId>
                <version>${javafx.version}</version>
            </dependency>
            <!-- Menos código repetitivo: getters, setters, builder... -->
            <dependency>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>${lombok.version}</version>
                <scope>provided</scope>
            </dependency>
            <!-- S9 · Persistencia: base de datos H2, pool de conexiones y logging -->
            <dependency>
                <groupId>com.h2database</groupId>
                <artifactId>h2</artifactId>
                <version>2.4.240</version>
            </dependency>
            <dependency>
                <groupId>com.zaxxer</groupId>
                <artifactId>HikariCP</artifactId>
                <version>6.3.0</version>
            </dependency>
            <!-- S10 · Validación declarativa (Bean Validation) -->
            <dependency>
                <groupId>org.hibernate.validator</groupId>
                <artifactId>hibernate-validator</artifactId>
                <version>8.0.3.Final</version>
            </dependency>
            <dependency>
                <groupId>org.glassfish.expressly</groupId>
                <artifactId>expressly</artifactId>
                <version>5.0.0</version>
            </dependency>
            <!-- S11 · Consumo de un servicio web (consulta de DNI) -->
            <dependency>
                <groupId>org.jsoup</groupId>
                <artifactId>jsoup</artifactId>
                <version>1.18.1</version>
            </dependency>
            <!-- S14 · Comprobantes y reportes: PDF (OpenPDF), visor (PDFBox) e impresora térmica (ESC/POS) -->
            <dependency>
                <groupId>com.github.librepdf</groupId>
                <artifactId>openpdf</artifactId>
                <version>2.0.3</version>
            </dependency>
            <dependency>
                <groupId>org.apache.pdfbox</groupId>
                <artifactId>pdfbox</artifactId>
                <version>3.0.4</version>
            </dependency>
            <dependency>
                <groupId>com.github.anastaciocintra</groupId>
                <artifactId>escpos-coffee</artifactId>
                <version>4.1.0</version>
            </dependency>
            <!-- HikariCP trae slf4j 1.7; logback necesita slf4j 2.x: fijamos la versión -->
            <dependency>
                <groupId>org.slf4j</groupId>
                <artifactId>slf4j-api</artifactId>
                <version>2.0.17</version>
            </dependency>
            <dependency>
                <groupId>ch.qos.logback</groupId>
                <artifactId>logback-classic</artifactId>
                <version>1.5.18</version>
            </dependency>
        </dependencies>

        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.13.0</version>
                    <configuration>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
                <!-- S14 · Distribución: "mvn clean package" deja en target/dist el JAR de la app
                     y todas sus librerías, listo para jpackage -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-jar-plugin</artifactId>
                    <version>3.4.2</version>
                    <configuration>
                        <outputDirectory>${project.build.directory}/dist</outputDirectory>
                    </configuration>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-dependency-plugin</artifactId>
                    <version>3.8.1</version>
                    <executions>
                        <execution>
                            <id>copiar-librerias</id>
                            <phase>package</phase>
                            <goals>
                                <goal>copy-dependencies</goal>
                            </goals>
                            <configuration>
                                <outputDirectory>${project.build.directory}/dist</outputDirectory>
                                <includeScope>runtime</includeScope>
                            </configuration>
                        </execution>
                    </executions>
                </plugin>
                <plugin>
                    <groupId>org.openjfx</groupId>
                    <artifactId>javafx-maven-plugin</artifactId>
                    <version>0.0.8</version>
                    <configuration>
                        <!-- mvn clean javafx:run -->
                        <mainClass>pe.edu.upeu.sysventas/pe.edu.upeu.sysventas.SysVentas</mainClass>
                    </configuration>
                </plugin>
            </plugins>
        </build>
    </project>
    ```

- [ ] En la terminal de IntelliJ (en la carpeta del proyecto):

```powershell
mvn clean package
```

```powershell
jpackage --type app-image --name MiMarket --input target/dist --main-jar SysVentas-1.0-SNAPSHOT.jar --main-class pe.edu.upeu.sysventas.App --dest target/instalador
```

- [ ] Abre `target/instalador/MiMarket/MiMarket.exe` con doble clic: aparece el login. Copia la carpeta `MiMarket` completa a otra computadora (sin Java): también funciona.

!!! note "¿Por qué `--main-class pe.edu.upeu.sysventas.App`?"
    `jpackage` ejecuta la aplicación desde el *classpath*. Por eso arrancamos desde `App` (que no extiende `Application`, S7) y JavaFX muestra el aviso inofensivo *Unsupported JavaFX configuration*. Para generar un instalador `.msi` o `.exe` usa `--type msi` (requiere instalar WiX Toolset en Windows).

**Producto del paso:** `MiMarket.exe` abre el sistema completo.

**Evidencia de aprendizaje:** comprobantes PDF consistentes con la venta, reportes con filtros sobre el flujo principal y aplicación distribuible (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `module not found: com.github.librepdf.openpdf` | No recargaste Maven. | *Maven → Reload project*. |
| `IllegalStateException: Not on FX application thread` | Tocaste un control desde el `Task`. | Mueve ese código a `setOnSucceeded` o `Platform.runLater`. |
| El reporte de ventas sale vacío | El rango de fechas no incluye tus ventas o están anuladas. | Amplía el rango; revisa `venta.estado`. |
| `MiMarket.exe` abre y se cierra | Error al arrancar (p. ej., base bloqueada por otra instancia). | Genera con `--win-console` para ver el error. |
| `jpackage: command not found` | El JDK no está en el `PATH`. | Usa la terminal de IntelliJ o la ruta completa `...\jdk-21\bin\jpackage`. |
| No aparece *Reporte* en el menú | Tu perfil no lo incluye o no agregaste el ítem. | Revisa `MenuMenuItemDaoImp`. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega al reporte de ventas el filtro **Usuario** (quién vendió), aprovechando que la venta guarda `id_usuario` desde S13.

    ??? success "Solución"
        En `reporteVentas()`: `.parametro(ParametroReporte.texto("usuario", "Vendedor contiene"))`, y en `ReporteRepository.ventasPorFecha` agrega `JOIN usuario u ON u.id_usuario = v.id_usuario` y, como los otros filtros, `if (usuario != null) { sql.append("AND UPPER(u.usuario) LIKE UPPER(?) "); args.add("%" + usuario + "%"); }`.

=== "🥈 Intermedio"
    Crea el reporte **Productos más vendidos** (producto, unidades, importe) del periodo, ordenado de mayor a menor importe.

    ??? tip "Pista"
        `SELECT p.nombre, SUM(d.cantidad), SUM(d.subtotal) FROM venta_detalle d JOIN venta v ON ... JOIN producto p ON ... WHERE v.estado = 'REGISTRADA' AND v.fecha_gener BETWEEN ? AND ? GROUP BY p.nombre ORDER BY 3 DESC`, y descríbelo con el Builder en `ReporteServiceImp`; agrégalo a `reportesDisponibles()`.

=== "🥇 Avanzado"
    Genera un instalador `.msi` con ícono, carpeta de menú inicio y acceso directo en el escritorio.

    ??? success "Discusión"
        Instala WiX Toolset 3.x y usa `jpackage --type msi ... --icon mimarket.ico --win-menu --win-shortcut --win-dir-chooser`. Explica en tu README por qué la base de datos debe vivir en la carpeta del usuario y no en la de instalación.

### ✅ Autoevaluación

??? question "1. ¿Por qué el comprobante es un DTO separado de la venta?"
    Para separar el dato del formato: el mismo comprobante se presenta en PDF y en ticket sin repetir cálculos.

??? question "2. ¿Qué hilo puede modificar los controles de JavaFX?"
    Solo el *JavaFX Application Thread*; el trabajo pesado va en un `Task` y el resultado vuelve por `setOnSucceeded`/`Platform.runLater`.

??? question "3. ¿Por qué el reporte de ventas filtra `estado = 'REGISTRADA'`?"
    Para que las ventas anuladas no inflen los totales: los resultados deben ser consistentes con el negocio.

??? question "4. ¿Qué incluye la carpeta que genera `jpackage`?"
    El lanzador (`MiMarket.exe`), el JAR con sus librerías y un runtime de Java propio.

??? question "5. ¿Qué pasa con la venta si no hay impresora térmica?"
    Se registra igual; `print` captura el error y el comprobante PDF sigue disponible.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Genera el documento de salida de tu flujo principal (comprobante, constancia, ticket) en PDF con vista previa.
2. Implementa al menos **dos reportes** con filtros sobre tu flujo principal, con totales consistentes (excluye registros anulados).
3. Mueve toda operación lenta a un `Task`.
4. Empaqueta tu sistema con `jpackage` y pruébalo en otra computadora.
5. Empieza el **manual de usuario** (capturas de cada pantalla y pasos de uso).
6. Investiga e implementa en tu aplicación el **tema o tópico no visto** que propusiste en S13; documenta la fuente, la decisión técnica y la evidencia de que funciona.

### 4.2 Propósito

Cumplir los criterios de la unidad: *construye consultas y filtros sobre el flujo principal y presenta resultados consistentes; desarrolla un sistema funcional para un caso de negocio*.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S14_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué cambió en tu sistema al probarlo en una computadora distinta a la tuya?
```

**Anexo: Feedback de la sesión** (última hoja del PDF)

1. ¿Cuál es el aprendizaje más importante que te llevas de la clase de hoy?
2. ¿Qué punto de la clase te resultó más confuso o te dejó con dudas?
3. ¿Tienes alguna pregunta que te gustaría que sea respondida la siguiente clase?
4. Sobre tu nivel de comprensión: ¡Entendido! / Más o menos / Necesito ayuda.
5. ¿Cómo puedo ayudarte a comprender mejor el tema?
6. ¿Cómo te autoevaluarías? Muy comprometido/a / Comprometido/a / Poco comprometido/a.
7. Mi satisfacción con la clase fue... (del 1 al 10).

### 4.4 Criterios mínimos de aceptación

- El archivo respeta el nombre solicitado.
- Hay un documento PDF del flujo principal y dos reportes con filtros y totales consistentes.
- Ninguna operación lenta congela la interfaz.
- El tema o tópico no visto está implementado en la aplicación, con fuente citada y evidencia de funcionamiento.
- La aplicación empaquetada abre en una computadora sin IntelliJ.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Genera un reporte en vivo y explica qué hilo hace cada parte.
2. Muestra que una venta anulada no aparece en el reporte.
3. ¿Dónde guarda los datos tu aplicación instalada y por qué?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Consultas y filtros sobre el flujo principal con resultados consistentes | 30 | Dos o más reportes con filtros, totales y exclusión de anulados. | Un reporte completo. | Reportes sin filtros. | Sin reportes. | |
| 2. Documento de salida del flujo | 20 | PDF con vista previa, coherente con los datos y totales. | PDF sin vista previa. | Documento incompleto. | Sin documento. | |
| 3. Sistema funcional y distribuible | 20 | Ejecutable probado en otra computadora. | Ejecutable solo probado localmente. | Solo corre desde IntelliJ. | No ejecuta. | |
| 4. Interfaz responsiva (concurrencia)* | 15 | Toda operación lenta en `Task`. | Parcial. | La interfaz se congela. | Sin evidencia. | |
| 5. Investigación de un tema no visto en clase | 15 | Implementado, integrado, con fuente y decisión técnica explicadas. | Implementado con explicación parcial. | Investigado pero no integrado. | No presenta tema. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Investiga **JUnit 5** y escribe pruebas automáticas para `TotalesVenta` y `PasswordUtil`: son clases puras, sin interfaz ni base de datos, ideales para empezar a probar.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** un DTO de comprobante alimenta el PDF y el ticket; los reportes se describen con un Builder y un componente genérico los genera en segundo plano; `jpackage` convierte el proyecto en una aplicación que cualquier persona puede usar.

**Dinámica participativa:** "Feria de reportes": cada equipo muestra en 1 minuto el reporte más útil de su sistema.

**Metacognición:** mirando desde S1, ¿qué concepto de POO usaste más veces sin darte cuenta?

**Proyección:** **S15** y **S16** son la evaluación final: sustentarás el sistema completo de tu equipo. Completa el manual de usuario, el instalador y tu aporte individual.

## Bibliografía

- LibrePDF. (2024). *OpenPDF*. https://github.com/LibrePDF/OpenPDF
- Apache Software Foundation. (2024). *Apache PDFBox 3.0*. https://pdfbox.apache.org/
- OpenJFX. (2024). *Concurrency in JavaFX (javafx.concurrent.Task)*. https://openjfx.io/javadoc/21/javafx.graphics/javafx/concurrent/Task.html
- Oracle. (2023). *Packaging Tool User's Guide (jpackage)*. https://docs.oracle.com/en/java/javase/21/jpackage/
- Cintra, A. (2024). *escpos-coffee*. https://github.com/anastaciocintra/escpos-coffee
