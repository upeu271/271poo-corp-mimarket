# S9 - Acceso a datos con JDBC y CRUD persistente

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «El que es fiel en lo muy poco, también en lo más es fiel» (Lucas 16:10, RVR1960).

[🧩 Abrir la explicación interactiva de S9](../interactivo/s09/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Hasta hoy, cada vez que cerrabas `SysVentas` se perdía todo: los datos vivían en un `ArrayList`. Hoy los guardamos en una **base de datos relacional** (H2, embebida en un archivo) usando **JDBC**, la API estándar de Java para hablar SQL. Y gracias a S8 lo haremos cambiando **solo la capa de repositorios**: servicios, controladores y vistas no se tocan.

### 1.2 Índice

1. Del modelo de objetos al modelo relacional: tablas, PK, FK.
2. JDBC: `Connection`, `PreparedStatement`, `ResultSet`.
3. Pool de conexiones (HikariCP) y configuración externa (`application.properties`).
4. *try-with-resources*, transacciones (`commit`/`rollback`) y manejo de `SQLException`.
5. Mapeo fila → objeto (`mapRow`) y consultas con `JOIN`.
6. Seguridad: por qué **nunca** concatenar datos en el SQL.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** un CRUD persistente con JDBC detrás de la misma interfaz de repositorio.
- **Demostrar** el flujo completo de persistencia con un primer listado en la interfaz gráfica.

### 1.4 Producto de sesión

`SysVentas` con base de datos H2 (`./data/sysventas.mv.db`): tablas creadas automáticamente con datos iniciales, repositorios JDBC para categoría, marca, unidad de medida y producto, y la pantalla de productos funcionando **igual que antes**, pero con datos que sobreviven al cierre.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasa SQL básico (`SELECT`, `INSERT`, `UPDATE`, `DELETE`, `JOIN`) y recorre la explicación interactiva (viaje de una consulta). | Explicación interactiva de S9. |
| Clase presencial | Sustitución guiada de la capa de repositorios. | Pasos 3.1 a 3.8 de esta guía. |
| Evaluación formativa | Demostración: cerrar y abrir la app; los datos siguen ahí. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: Bobby Tables

Un sistema buscaba clientes con `"SELECT * FROM cliente WHERE nombres = '" + texto + "'"`. Alguien escribió en la caja de búsqueda: `x' OR '1'='1`. El sistema mostró **todos** los clientes con sus datos personales. Con un texto un poco más malicioso, pudo haber borrado tablas enteras. Se llama **inyección SQL** y sigue estando entre los fallos de seguridad más comunes del mundo.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S8, ¿qué clases tendrías que cambiar si los datos vinieran de otro lugar?

**Comprensión**

1. ¿Por qué el texto del usuario nunca debería formar parte del código SQL?
2. Si guardar una venta requiere 3 `INSERT` y el segundo falla, ¿qué debería pasar con el primero?

### 1.7 Ubicación en el curso

- Unidad: U2 - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.
- Avance del producto en esta sesión: **primer listado persistente** y CRUD sobre base de datos.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S7 · JavaFX y MVC"] --> B["S8 · Capas, DI y componentes"]
    B --> C["S9 · JDBC<br/>(H2 + HikariCP, CRUD persistente)"]
    C --> D["S10 · Validación y búsqueda"]
    D --> E["S11 · Cabecera–detalle"]
    E --> F["S12 · Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B done;
    class C today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. ¿Qué cambia y qué no?**

```mermaid
flowchart LR
    V["Vistas FXML"] --> C["Controladores"] --> S["Servicios"]
    S --> R["Repositorios<br/>AbstractJpaRepository<br/>(ahora JDBC)"]
    R --> H["SqlHelper<br/>(PreparedStatement, ResultSet)"]
    H --> P["DatabaseConfig<br/>(pool HikariCP)"]
    P --> DB[("H2<br/>./data/sysventas.mv.db")]
    classDef same fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef nuevo fill:#ffe08a,stroke:#9a6b00,color:#111;
    class V,C,S same;
    class R,H,P,DB nuevo;
```

Verde: **no cambia**. Amarillo: nuevo o reescrito. El contrato `ICrudGenericoRepository<T, ID>` es el mismo de S5.

### 2.2 Del objeto a la tabla

**Figura 3. Modelo relacional del catálogo**

```mermaid
erDiagram
    CATEGORIA ||--o{ PRODUCTO : clasifica
    MARCA ||--o{ PRODUCTO : fabrica
    UNID_MEDIDA ||--o{ PRODUCTO : mide
    CATEGORIA { int id_categoria PK
                string nombre }
    MARCA { int id_marca PK
            string nombre }
    UNID_MEDIDA { int id_unidad PK
                  string nombre_medida }
    PRODUCTO { int id_producto PK
               string nombre
               double pu
               double stock
               int id_categoria FK
               int id_marca FK
               int id_unidad FK
               string tipo_producto }
```

| Objeto (Java) | Tabla (SQL) |
|---|---|
| Clase `Producto` | Tabla `producto` |
| Atributo `idProducto` | Columna `id_producto` (PK, autogenerada) |
| Referencia `idCategoria` (objeto `Categoria`) | Columna `id_categoria` (FK) |
| `TipoProducto.PRODUCTO` (enum) | `'PRODUCTO'` (texto) |

### 2.3 JDBC en cuatro piezas

```java
try (Connection conn = dataSource.getConnection();                          // 1. conexión del pool
     PreparedStatement ps = conn.prepareStatement(
         "SELECT * FROM producto WHERE nombre LIKE ?")) {                   // 2. SQL con parámetros
    ps.setString(1, "%leche%");                                            // 3. datos separados del SQL
    try (ResultSet rs = ps.executeQuery()) {                               // 4. filas de resultado
        while (rs.next()) { lista.add(mapRow(rs)); }
    }
}   // try-with-resources cierra rs, ps y conn (devuelve la conexión al pool)
```

- **`PreparedStatement` con `?`**: el dato **nunca** se mezcla con el SQL. Es la defensa contra la inyección SQL.
- **Pool (HikariCP)**: abrir una conexión es caro; el pool mantiene varias abiertas y las presta.
- **Transacción**: `setAutoCommit(false)` → varias operaciones → `commit()` si todo salió bien o `rollback()` si algo falló. *Todo o nada*.

### 2.4 Template Method, segunda versión

`AbstractJpaRepository` sigue siendo una plantilla, pero ahora los "huecos" son SQL:

| Hueco | Qué aporta cada repositorio |
|---|---|
| `getTableName()` / `getPkColumn()` | `"producto"` / `"id_producto"` |
| `insert(conn, entity)` | El `INSERT` con sus parámetros |
| `updateRow(conn, entity)` | El `UPDATE` con sus parámetros |
| `mapRow(rs)` (de `SqlHelper`) | Cómo convertir una fila en objeto |

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** reemplazar la persistencia en memoria por JDBC sobre H2 (Producto de la sesión en 1.4).

**Propósito de la actividad:** demostrar que una buena arquitectura permite cambiar el almacenamiento sin tocar el resto del sistema.

**Orientaciones metodológicas:** antes de empezar, ejecuta la app y registra un producto; ciérrala y ábrela: desaparece. Repite la prueba al final.

**Actividades para realizar:**

- **3.1** Agregar las dependencias y actualizar el módulo.
- **3.2** Agregar la configuración: propiedades, logging y script SQL.
- **3.3** Crear `DatabaseConfig` (pool de conexiones).
- **3.4** Crear `SqlHelper` (utilidades JDBC).
- **3.5** Reescribir `AbstractJpaRepository` con JDBC.
- **3.6** Reescribir los cuatro repositorios.
- **3.7** Cerrar el pool al salir.
- **3.8** Ejecutar y probar la persistencia.

### 3.1 Agregar las dependencias y actualizar el módulo

- [ ] Crea la rama `s09-jdbc`.
- [ ] En el `pom.xml`, agrega estas dependencias dentro de `<dependencies>` (después de Lombok):

```xml title="pom.xml (fragmento)"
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
```

??? example "`pom.xml` completo tras S9 (puedes reemplazar el tuyo por este)"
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

- [ ] Reemplaza `module-info.java`:

```java title="src/main/java/module-info.java" hl_lines="6-10"
module pe.edu.upeu.sysventas {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    // S9 · JDBC + pool + logging
    requires java.sql;
    requires java.naming;        // HikariCP lo usa internamente
    requires com.zaxxer.hikari;
    requires org.slf4j;

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // PropertyValueFactory (TableView) lee los getters del modelo por reflexión
    opens pe.edu.upeu.sysventas.model to javafx.base;

    exports pe.edu.upeu.sysventas;
}
```

**Producto del paso:** *Maven → Reload project* descarga las librerías sin errores.

### 3.2 Agregar la configuración: propiedades, logging y script SQL

- [ ] En `src/main/resources/` crea:

```properties title="src/main/resources/application.properties"
# ============================================================
# Base de datos H2 embebida (archivo ./data/sysventas.mv.db)
# ============================================================
db.url=jdbc:h2:file:./data/sysventas
db.username=sa
db.password=
# ============================================================
# DDL: crea tablas y datos iniciales al arrancar (idempotente)
# ============================================================
db.ddl.auto=true
db.ddl.script=schema_sv.sql
```

??? example "Código completo de `logback.xml` (16 líneas): clic para desplegar"
    ```xml title="src/main/resources/logback.xml"
    <configuration>
        <!-- Muestra los mensajes en consola con hora, nivel y clase -->
        <appender name="CONSOLA" class="ch.qos.logback.core.ConsoleAppender">
            <encoder>
                <pattern>%d{HH:mm:ss} %-5level %logger{20} - %msg%n</pattern>
            </encoder>
        </appender>

        <!-- Nuestro código: INFO. Librerías (Hikari, H2): solo advertencias -->
        <logger name="pe.edu.upeu.sysventas" level="INFO"/>
        <logger name="com.zaxxer.hikari" level="WARN"/>

        <root level="WARN">
            <appender-ref ref="CONSOLA"/>
        </root>
    </configuration>
    ```

- [ ] Crea `schema_sv.sql` con el **modelo relacional completo** del sistema. Hoy solo usaremos categoría, marca, unidad y producto; las demás tablas (cliente, venta, usuario...) las usarás desde S11 y ya quedan listas:

??? example "Código completo de `schema_sv.sql` (182 líneas): clic para desplegar"
    ```sql title="src/main/resources/schema_sv.sql"
    -- SysVentas - esquema H2 (idempotente: se puede ejecutar en cada arranque)

    CREATE TABLE IF NOT EXISTS emisor (
        id_emisor        INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        ruc              VARCHAR(20) NOT NULL,
        nombre_comercial VARCHAR(60) NOT NULL,
        ubigeo           VARCHAR(10) NOT NULL,
        domicilio_fiscal VARCHAR(60) NOT NULL,
        urbanizacion     VARCHAR(40) NOT NULL,
        departamento     VARCHAR(30) NOT NULL,
        provincia        VARCHAR(30) NOT NULL,
        distrito         VARCHAR(30) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS perfil (
        id_perfil INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        nombre    VARCHAR(20) NOT NULL,
        codigo    VARCHAR(60) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS proveedor (
        id_proveedor INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        dniruc       VARCHAR(12) NOT NULL,
        nombres_raso VARCHAR(60) NOT NULL,
        tipo_doc     VARCHAR(12) NOT NULL,
        celular      VARCHAR(12) NOT NULL,
        email        VARCHAR(40) NOT NULL,
        direccion    VARCHAR(80) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS unid_medida (
        id_unidad     INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        nombre_medida VARCHAR(40) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS usuario (
        id_usuario INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        usuario    VARCHAR(20) NOT NULL,
        clave      VARCHAR(100) NOT NULL,
        estado     VARCHAR(10) NOT NULL,
        id_perfil  INTEGER NOT NULL REFERENCES perfil (id_perfil)
    );

    CREATE TABLE IF NOT EXISTS comp_carrito (
        id_compcarrito  INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        id_proveedor    INTEGER NOT NULL,
        id_producto     INTEGER NOT NULL,
        nombre_producto VARCHAR(40) NOT NULL,
        cantidad        DOUBLE PRECISION NOT NULL,
        punitario       DOUBLE PRECISION NOT NULL,
        ptotal          DOUBLE PRECISION NOT NULL,
        estado          INTEGER NOT NULL,
        id_usuario      INTEGER NOT NULL REFERENCES usuario (id_usuario)
    );

    CREATE TABLE IF NOT EXISTS vent_carrito (
        id_carrito      INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        dniruc          VARCHAR(12) NOT NULL,
        id_producto     INTEGER NOT NULL,
        nombre_producto VARCHAR(40) NOT NULL,
        cantidad        DOUBLE PRECISION NOT NULL,
        punitario       DOUBLE PRECISION NOT NULL,
        ptotal          DOUBLE PRECISION NOT NULL,
        estado          INTEGER NOT NULL,
        id_usuario      INTEGER NOT NULL REFERENCES usuario (id_usuario),
        tipo_producto   VARCHAR(20) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS compra (
        id_compra    INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        precio_base  DOUBLE PRECISION NOT NULL,
        igv          DOUBLE PRECISION NOT NULL,
        precio_total DOUBLE PRECISION NOT NULL,
        serie        VARCHAR(10) NOT NULL,
        num_doc      VARCHAR(12) NOT NULL,
        tipo_doc     VARCHAR(20) NOT NULL,
        fecha_comp   DATE NOT NULL,
        fecha_reg    DATE NOT NULL,
        id_proveedor INTEGER NOT NULL REFERENCES proveedor (id_proveedor),
        id_usuario   INTEGER NOT NULL REFERENCES usuario (id_usuario)
    );

    CREATE TABLE IF NOT EXISTS cliente (
        dniruc         VARCHAR(12) PRIMARY KEY,
        nombres        VARCHAR(60) NOT NULL,
        rep_legal      VARCHAR(60) NOT NULL,
        direccion      VARCHAR(60) NOT NULL,
        tipo_documento VARCHAR(12) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS venta (
        id_venta     INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        precio_base  DOUBLE PRECISION NOT NULL,
        igv          DOUBLE PRECISION NOT NULL,
        precio_total DOUBLE PRECISION NOT NULL,
        serie        VARCHAR(10) NOT NULL,
        num_doc      VARCHAR(40) NOT NULL,
        tipo_doc     VARCHAR(20) NOT NULL,
        estado       VARCHAR(12) DEFAULT 'REGISTRADA' NOT NULL,
        fecha_gener  DATE NOT NULL,
        dniruc       VARCHAR(12) NOT NULL REFERENCES cliente (dniruc),
        id_usuario   INTEGER NOT NULL REFERENCES usuario (id_usuario)
    );

    CREATE TABLE IF NOT EXISTS marca (
        id_marca INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        nombre   VARCHAR(20) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS categoria (
        id_categoria INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        nombre       VARCHAR(20) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS producto (
        id_producto   INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        nombre        VARCHAR(40) NOT NULL,
        pu            DOUBLE PRECISION NOT NULL,
        puold         DOUBLE PRECISION NOT NULL,
        utilidad      DOUBLE PRECISION NOT NULL,
        stock         DOUBLE PRECISION NOT NULL,
        stockold      DOUBLE PRECISION NOT NULL,
        id_categoria  INTEGER NOT NULL REFERENCES categoria (id_categoria),
        id_marca      INTEGER NOT NULL REFERENCES marca (id_marca),
        id_unidad     INTEGER NOT NULL REFERENCES unid_medida (id_unidad),
        tipo_producto VARCHAR(20) NOT NULL
    );

    CREATE TABLE IF NOT EXISTS venta_detalle (
        id_venta_detalle INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        pu               DOUBLE PRECISION NOT NULL,
        cantidad         DOUBLE PRECISION NOT NULL,
        descuento        DOUBLE PRECISION NOT NULL,
        subtotal         DOUBLE PRECISION NOT NULL,
        id_venta         INTEGER NOT NULL REFERENCES venta (id_venta),
        id_producto      INTEGER NOT NULL REFERENCES producto (id_producto)
    );

    CREATE TABLE IF NOT EXISTS compra_detalle (
        id_compra_detalle INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
        pu                DOUBLE PRECISION NOT NULL,
        cantidad          DOUBLE PRECISION NOT NULL,
        subtotal          DOUBLE PRECISION NOT NULL,
        id_compra         INTEGER NOT NULL REFERENCES compra (id_compra),
        id_producto       INTEGER NOT NULL REFERENCES producto (id_producto)
    );

    -- Datos iniciales. MERGE ... KEY (columna natural) inserta solo si no existe:
    -- se puede ejecutar en cada arranque sin duplicar filas. No indicamos los IDs
    -- para que la columna IDENTITY de H2 siga numerando correctamente.
    MERGE INTO perfil (nombre, codigo) KEY (codigo) VALUES
        ('Root', 'ROOT'),
        ('Administrador', 'ADM'),
        ('Reporte', 'REP');

    MERGE INTO usuario (usuario, clave, estado, id_perfil) KEY (usuario) VALUES
        -- clave: admin123 (guardada como hash "sal$sha256", ver PasswordUtil)
        ('admin', 'VUZuLTsV6qF/zWBfSO8F2w==$27BAg6Hoe5HVQiKv5RsO1ydL7s1B9XTg1U7IqwmZnUI=', 'ACTIVO', (SELECT id_perfil FROM perfil WHERE codigo = 'ROOT'));

    MERGE INTO categoria (nombre) KEY (nombre) VALUES ('Abarrotes'), ('Bebidas'), ('Lácteos'), ('Limpieza');

    MERGE INTO marca (nombre) KEY (nombre) VALUES ('Gloria'), ('Costeño'), ('Coca-Cola'), ('Sapolio');

    MERGE INTO unid_medida (nombre_medida) KEY (nombre_medida) VALUES ('Unidad'), ('Litro'), ('Kilogramo');

    MERGE INTO cliente (dniruc, nombres, rep_legal, direccion, tipo_documento) KEY (dniruc) VALUES
        ('00000000', 'Clientes varios', '-', '-', 'DNI');

    MERGE INTO producto (nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad, tipo_producto)
        KEY (nombre) VALUES
        ('Leche Gloria 1 L', 4.50, 4.30, 0.60, 24, 24,
         (SELECT id_categoria FROM categoria WHERE nombre = 'Lácteos'),
         (SELECT id_marca FROM marca WHERE nombre = 'Gloria'),
         (SELECT id_unidad FROM unid_medida WHERE nombre_medida = 'Unidad'), 'PRODUCTO'),
        ('Arroz Costeño 1 kg', 4.20, 4.00, 0.50, 50, 50,
         (SELECT id_categoria FROM categoria WHERE nombre = 'Abarrotes'),
         (SELECT id_marca FROM marca WHERE nombre = 'Costeño'),
         (SELECT id_unidad FROM unid_medida WHERE nombre_medida = 'Kilogramo'), 'PRODUCTO'),
        ('Coca-Cola 500 ml', 3.00, 3.00, 0.80, 36, 36,
         (SELECT id_categoria FROM categoria WHERE nombre = 'Bebidas'),
         (SELECT id_marca FROM marca WHERE nombre = 'Coca-Cola'),
         (SELECT id_unidad FROM unid_medida WHERE nombre_medida = 'Unidad'), 'PRODUCTO');
    ```

Lee estas ideas del script:

- `CREATE TABLE IF NOT EXISTS` y `MERGE ... KEY (columna)` lo hacen **idempotente**: puede ejecutarse en cada arranque sin duplicar nada.
- Las semillas se identifican por una **clave natural** (`nombre`, `codigo`, `dniruc`), no por id: los ids los genera la base de datos.
- La columna `usuario.clave` guarda un *hash*, no una contraseña legible (lo explicaremos en S13).

**Producto del paso:** tres archivos nuevos en `resources`.

### 3.3 Crear `DatabaseConfig` (pool de conexiones)

```java title="src/main/java/pe/edu/upeu/sysventas/config/DatabaseConfig.java"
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

    private static final String DEFAULT_URL = "jdbc:h2:file:./data/sysventas";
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

- `init()` crea el pool **una sola vez** y ejecuta el script si `db.ddl.auto=true`.
- `getConnection()` **presta** una conexión; al cerrarla (try-with-resources) vuelve al pool.
- `loadProperties()` lee `application.properties` desde el *classpath*: los datos de conexión no están escritos en el código.

**Producto del paso:** compila.

### 3.4 Crear `SqlHelper` (utilidades JDBC)

- [ ] Crea el paquete `pe.edu.upeu.sysventas.repository.helper`:

```java title="src/main/java/pe/edu/upeu/sysventas/repository/helper/SqlHelper.java"
package pe.edu.upeu.sysventas.repository.helper;

import pe.edu.upeu.sysventas.config.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *  SqlHelper Capa de Acceso a Datos (JDBC puro)
 */
public abstract class SqlHelper<T> {

    protected Connection openConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }


    //  BLOQUE 2: MÉTODO ABSTRACTO DE MAPEO
    protected abstract T mapRow(ResultSet rs) throws SQLException;


    //  BLOQUE 3: HELPERS PARA CONSULTAS (SELECT)
    protected List<T> executeQuery(String sql, Object... params) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en query: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta un SELECT y retorna solo EL PRIMER resultado (o vacío).
     *
     * Usar Optional evita retornar null y previene NullPointerException:
     *   - Optional.of(objeto) → se encontró el registro
     *   - Optional.empty()    → no existe ningún registro
     *
     * ATENCIÓN: Este método llama a mapRow(). Solo usarlo con SELECT
     * que traigan todas las columnas de la entidad.
     * Para "SELECT 1" usar executeExists().
     *
     * @param sql    Sentencia SELECT con "?" como marcadores.
     * @param params Valores que reemplazan cada "?".
     * @return Optional con la entidad si se encontró, o Optional.empty().
     */
    protected Optional<T> executeQueryOne(String sql, Object... params) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs)); // ← requiere columnas completas
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en queryOne: " + e.getMessage(), e);
        }
    }

    /**
     * MÉTODO NUEVO — Verifica si existe un registro con el ID dado.
     *
     * ¿POR QUÉ EXISTE ESTE MÉTODO SEPARADO?
     * ----------------------------------------
     * El SQL "SELECT 1 FROM tabla WHERE pk = ?" devuelve un ResultSet
     * con UNA sola columna sin nombre de entidad. Si se pasara ese
     * ResultSet a mapRow(), este intentaría leer "id_producto",
     * "nombre", etc., y fallaría con:
     *   Column "id_producto" not found
     *
     * Este método maneja el ResultSet directamente (sin mapRow),
     * por eso es seguro para "SELECT 1".
     *
     * Solo retorna true/false — no construye ningún objeto.
     *
     * @param sql    Sentencia "SELECT 1 FROM tabla WHERE pk = ?"
     * @param id     Valor de la clave primaria a buscar
     * @return true si encontró al menos una fila, false si no existe
     */
    protected boolean executeExists(String sql, Object id) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true = existe, false = no existe
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en existsById: " + e.getMessage(), e);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  BLOQUE 4: HELPERS PARA MODIFICACIONES (INSERT / UPDATE / DELETE)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Ejecuta un INSERT y retorna el ID generado automáticamente por la BD.
     *
     * NOTA: No maneja su propia transacción.
     * El commit/rollback lo hace AbstractJpaRepository en save().
     *
     * @param conn   Conexión activa con transacción ya abierta.
     * @param sql    Sentencia INSERT con "?" como marcadores.
     * @param params Valores que reemplazan cada "?" en orden.
     * @return El ID (clave primaria) generado por la base de datos.
     */
    protected long executeInsertGetKey(Connection conn, String sql, Object... params)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, params);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new SQLException("No se generó clave para: " + sql);
            }
        }
    }

    /**
     * Ejecuta un UPDATE o DELETE dentro de una transacción ya abierta.
     *
     * No abre conexión propia — usa la que le pasan.
     * El commit/rollback lo maneja AbstractJpaRepository.
     *
     * @param conn   Conexión con transacción abierta.
     * @param sql    Sentencia UPDATE o DELETE con "?" como marcadores.
     * @param params Valores que reemplazan cada "?".
     */
    protected void executeUpdate(Connection conn, String sql, Object... params)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            setParams(ps, params);
            ps.executeUpdate();
        }
    }

    /**
     * Ejecuta un UPDATE o DELETE abriendo su PROPIA conexión y transacción.
     *
     * Útil para operaciones aisladas fuera del flujo normal de save()/update().
     *
     * @param sql    Sentencia UPDATE o DELETE con "?" como marcadores.
     * @param params Valores que reemplazan cada "?".
     * @return Número de filas modificadas o eliminadas.
     */
    protected int executeUpdateStandalone(String sql, Object... params) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            setParams(ps, params);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows;

        } catch (SQLException e) {
            throw new RuntimeException("Error en executeUpdate: " + e.getMessage(), e);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  BLOQUE 5: MÉTODO PRIVADO DE APOYO INTERNO
    // ═══════════════════════════════════════════════════════════════

    /**
     * Asigna los valores a los marcadores "?" del PreparedStatement.
     *
     * Los índices en JDBC comienzan en 1, no en 0.
     *   params[0] → posición 1
     *   params[1] → posición 2  ... etc.
     */
    private void setParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
```

Todos los métodos reciben `Object... params` (*varargs*) y los asignan con `setParams` a los `?`. Ningún método concatena datos en el SQL.

**Producto del paso:** compila.

### 3.5 Reescribir `AbstractJpaRepository` con JDBC

- [ ] Reemplaza el contenido completo (el nombre de la clase y su interfaz **no cambian**):

```java title="src/main/java/pe/edu/upeu/sysventas/repository/AbstractJpaRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.repository.helper.SqlHelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractJpaRepository<T, ID> extends SqlHelper<T> implements ICrudGenericoRepository<T, ID>{

    protected abstract String getTableName();
    protected abstract String getPkColumn();
    protected abstract T insert(Connection connection, T entity) throws SQLException;
    protected abstract T updateRow(Connection connection, T entity) throws SQLException;

    @Override
    public T save(T entity) {
        try(Connection conn=openConnection()) {
            conn.setAutoCommit(false);
            try {
                T result=insert(conn, entity);
                conn.commit();
                return  result;
            }catch (Exception e){
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error en guardar:"+e.getMessage(), e);
        }
    }

    @Override
    public T update(T entity) {
        try(Connection conn=openConnection()) {
            conn.setAutoCommit(false);
            try {
                T result=updateRow(conn, entity);
                conn.commit();
                return  result;
            }catch (Exception e){
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar:"+e.getMessage(), e);
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        String sql=" select * from "+getTableName()+" where "+getPkColumn()+"=?";
        return executeQueryOne(sql, id);
    }

    @Override
    public List<T> findAll() {
        String sql=" select * from "+getTableName();
        return executeQuery(sql);
    }

    @Override
    public void deleteById(ID id) {
        String sql="delete from "+getTableName()+" where "+getPkColumn()+"=?";
        executeUpdateStandalone(sql, id);
    }

    @Override
    public boolean existsById(ID id) {
        String sql=" select 1 from "+getTableName()+" where "+getPkColumn()+"=?";
        return executeExists(sql, id);
    }
}
```

`save` y `update` usan una transacción: si el `insert` falla, `rollback()` deshace cualquier cambio parcial.

**Producto del paso:** compila... pero los cuatro repositorios marcan error: les faltan los nuevos métodos abstractos. Es lo esperado.

### 3.6 Reescribir los cuatro repositorios

```java title="src/main/java/pe/edu/upeu/sysventas/repository/CategoriaRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Marca;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CategoriaRepository extends AbstractJpaRepository<Categoria, Long>{
    @Override
    protected String getTableName() {
        return "categoria";
    }

    @Override
    protected String getPkColumn() {
        return "id_categoria";
    }

    @Override
    protected Categoria insert(Connection connection, Categoria entity) throws SQLException {
        long id=executeInsertGetKey(connection,
                " insert into categoria(nombre) values(?) "
                , entity.getNombre());
        entity.setIdCategoria(id);
        return entity;
    }

    @Override
    protected Categoria updateRow(Connection connection, Categoria entity) throws SQLException {
        executeUpdate(connection,
                "update categoria set nombre=? where id_categoria=?",
                entity.getNombre(),
                entity.getIdCategoria());

        return entity;
    }

    @Override
    protected Categoria mapRow(ResultSet rs) throws SQLException {
        return Categoria.builder()
                .idCategoria(rs.getLong("id_categoria"))
                .nombre(rs.getString("nombre"))
                .build();
    }
}
```

??? example "Código completo de `MarcaRepository.java` (49 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/MarcaRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Categoria;
    import pe.edu.upeu.sysventas.model.Marca;

    import java.sql.Connection;
    import java.sql.ResultSet;
    import java.sql.SQLException;

    public class MarcaRepository extends AbstractJpaRepository<Marca,Long >{


        @Override
        protected String getTableName() {
            return "marca";
        }

        @Override
        protected String getPkColumn() {
            return "id_marca";
        }

        @Override
        protected Marca insert(Connection connection, Marca entity) throws SQLException {
            long id=executeInsertGetKey(connection,
                    " insert into marca(nombre) values(?) "
                    , entity.getNombre());
            entity.setIdMarca(id);
            return entity;
        }

        @Override
        protected Marca updateRow(Connection connection, Marca entity) throws SQLException {
            executeUpdate(connection,
                    "update marca set nombre=? where id_marca=?",
                    entity.getNombre(),
                    entity.getIdMarca());

            return entity;
        }

        @Override
        protected Marca mapRow(ResultSet rs) throws SQLException {
            return Marca.builder()
                    .idMarca(rs.getLong("id_marca"))
                    .nombre(rs.getString("nombre"))
                    .build();
        }
    }
    ```

??? example "Código completo de `UnidadMedidaRepository.java` (48 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/UnidadMedidaRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Categoria;
    import pe.edu.upeu.sysventas.model.UnidMedida;

    import java.sql.Connection;
    import java.sql.ResultSet;
    import java.sql.SQLException;

    public class UnidadMedidaRepository extends AbstractJpaRepository<UnidMedida, Long>{

        @Override
        protected String getTableName() {
            return "unid_medida";
        }

        @Override
        protected String getPkColumn() {
            return "id_unidad";
        }

        @Override
        protected UnidMedida insert(Connection connection, UnidMedida entity) throws SQLException {
            long id=executeInsertGetKey(connection,
                    " insert into unid_medida(nombre_medida) values(?) "
                    , entity.getNombreMedida());
            entity.setIdUnidad(id);
            return entity;
        }

        @Override
        protected UnidMedida updateRow(Connection connection, UnidMedida entity) throws SQLException {
            executeUpdate(connection,
                    "update unid_medida set nombre_medida=? where id_unidad=?",
                    entity.getNombreMedida(),
                    entity.getIdUnidad());

            return entity;
        }

        @Override
        protected UnidMedida mapRow(ResultSet rs) throws SQLException {
            return UnidMedida.builder()
                    .idUnidad(rs.getLong("id_unidad"))
                    .nombreMedida(rs.getString("nombre_medida"))
                    .build();
        }
    }
    ```

`ProductoRepository` necesita algo más: la tabla `producto` solo tiene los **ids** de categoría, marca y unidad, pero la pantalla muestra sus **nombres**. Por eso sobrescribe `findAll` y `findById` con un `JOIN`:

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ProductoRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Marca;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.model.UnidMedida;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductoRepository extends AbstractJpaRepository<Producto, Long>{


    @Override
    protected String getTableName() {
        return "producto";
    }

    @Override
    protected String getPkColumn() {
        return "id_producto";
    }


    private static final String SELECT_JOIN =
            "SELECT p.*, c.nombre AS cat_nombre, m.nombre AS mar_nombre, " +
                    "u.nombre_medida FROM producto p " +
                    "JOIN categoria c ON p.id_categoria = c.id_categoria " +
                    "JOIN marca m ON p.id_marca = m.id_marca " +
                    "JOIN unid_medida u ON p.id_unidad = u.id_unidad ";

    @Override public List<Producto> findAll() { return executeQuery(SELECT_JOIN); }

    @Override public Optional<Producto> findById(Long id) {
        return executeQueryOne(SELECT_JOIN + "WHERE p.id_producto = ?", id);
    }


    @Override
    protected Producto insert(Connection connection, Producto entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO producto(nombre,pu,puold,utilidad,stock,stockold,id_categoria,id_marca,id_unidad, tipo_producto) " +
                        " VALUES(?,?,?,?,?,?,?,?,?, ?)",
                entity.getNombre(),
                entity.getPu(),
                entity.getPuold(),
                entity.getUtilidad(),
                entity.getStock(),
                entity.getStockold(),
                entity.getIdCategoria().getIdCategoria(),
                entity.getIdMarca().getIdMarca(),
                entity.getIdUnidad().getIdUnidad(),
                entity.getTipoProducto().name()
        );
        entity.setIdProducto(id); return entity;
    }

    @Override
    protected Producto updateRow(Connection connection, Producto entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE producto SET nombre=?,pu=?,puold=?,utilidad=?,stock=?,stockold=?, " +
                        "id_categoria=?,id_marca=?,id_unidad=?,tipo_producto=? " +
                        "WHERE id_producto=?",
                entity.getNombre(),
                entity.getPu(),
                entity.getPuold(),
                entity.getUtilidad(),
                entity.getStock(),
                entity.getStockold(),
                entity.getIdCategoria().getIdCategoria(),
                entity.getIdMarca().getIdMarca(),
                entity.getIdUnidad().getIdUnidad(),
                entity.getTipoProducto().name(),
                entity.getIdProducto());
        return entity;
    }

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return Producto.builder()
                .idProducto(rs.getLong("id_producto"))
                .nombre(rs.getString("nombre"))
                .pu(rs.getDouble("pu"))
                .puold(rs.getDouble("puold"))
                .utilidad(rs.getDouble("utilidad"))
                .stock(rs.getDouble("stock"))
                .stockold(rs.getDouble("stockold"))
                .tipoProducto((TipoProducto.valueOf(rs.getString("tipo_producto"))))

                .idCategoria(Categoria.builder()
                        .idCategoria(rs.getLong("id_categoria"))
                        .nombre(rs.getString("cat_nombre")).build())

                .idMarca(Marca.builder()
                        .idMarca(rs.getLong("id_marca"))
                        .nombre(rs.getString("mar_nombre")).build())

                .idUnidad(UnidMedida.builder()
                        .idUnidad(rs.getLong("id_unidad"))
                        .nombreMedida(rs.getString("nombre_medida")).build())
                .build();
    }

    public List<Producto> listAutoCompletProducto(String filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.nombre LIKE ?", filter);
    }

    public List<Producto> listProductoMarca(Integer filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.id_marca = ?", filter);
    }


}
```

**Producto del paso:** el proyecto compila completo. Observa: **no tocaste** ningún servicio, controlador ni vista.

### 3.7 Cerrar el pool al salir

- [ ] Agrega `stop()` a `SysVentas` (JavaFX lo llama al cerrar la ventana):

```java title="src/main/java/pe/edu/upeu/sysventas/SysVentas.java" hl_lines="26-29"
package pe.edu.upeu.sysventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.config.DatabaseConfig;

import java.io.IOException;

public class SysVentas extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        AppContext context = AppContext.getInstance();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
        // En vez de que FXMLLoader haga "new Controlador()", le pedimos el objeto al contenedor:
        loader.setControllerFactory(context::getBean);
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("MiMarket · SysVentas");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.shutdown();   // libera las conexiones del pool al cerrar la ventana
    }
}
```

**Producto del paso:** compila.

### 3.8 Ejecutar y probar la persistencia

- [ ] Ejecuta `App`. En la consola de IntelliJ verás `H2 listo: jdbc:h2:file:./data/sysventas`.
- [ ] Pruebas:
    1. *Archivo → Producto*: la tabla muestra los productos iniciales del script con su categoría y marca.
    2. Registra *Yogurt Gloria 1 L*. **Cierra la aplicación y vuelve a abrirla**: el yogurt sigue ahí. ✅ Persistencia.
    3. Edita su precio; reinicia; el cambio se conservó.
    4. Ejecuta **dos** veces la aplicación a la vez: la segunda falla con *Database may be already in use*. H2 en modo archivo admite un solo proceso. Ciérrala.
    5. Cierra la app y **borra la carpeta `data`** del proyecto. Ábrela: la base se recrea con los datos iniciales (el script es idempotente).

!!! warning "Si cambias `schema_sv.sql`"
    `CREATE TABLE IF NOT EXISTS` no modifica una tabla que ya existe. Si agregas o cambias columnas, **cierra la aplicación y borra la carpeta `data`** para que se recree. Agrega `data/` a tu `.gitignore`: la base de datos no se versiona.

**Producto del paso:** las cinco pruebas se comportan como se describe.

**Evidencia de aprendizaje:** CRUD persistente con JDBC, transacciones y consultas parametrizadas detrás de la misma interfaz (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `module not found: com.zaxxer.hikari` | No recargaste Maven. | *Maven → Reload project*. |
| `SLF4J: No SLF4J providers were found` | Falta fijar `slf4j-api` 2.x. | Agrega la dependencia `slf4j-api 2.0.17`. |
| `Table "PRODUCTO" not found` | El script no se ejecutó o tiene un error. | Revisa `db.ddl.auto=true` y el log de arranque. |
| `Column "CAT_NOMBRE" not found` | `mapRow` espera columnas del `JOIN` pero se ejecutó `select *`. | `ProductoRepository` debe sobrescribir `findAll`/`findById` con `SELECT_JOIN`. |
| `Database may be already in use` | Otra instancia de la app (o un depurador colgado) tiene abierta la base. | Cierra todas las instancias. |
| Agregaste una columna y no aparece | La tabla ya existía. | Borra la carpeta `data` y reinicia. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega a `ProductoRepository` el método `List<Producto> findByStockMenorA(double limite)` usando `SELECT_JOIN` y un parámetro.

    ??? success "Solución"
        ```java
        public List<Producto> findByStockMenorA(double limite) {
            return executeQuery(SELECT_JOIN + "WHERE p.stock < ?", limite);
        }
        ```

=== "🥈 Intermedio"
    Escribe una prueba que intente "inyectar" SQL: busca productos con el texto `x' OR '1'='1` usando `listAutoCompletProducto`. ¿Cuántos resultados obtienes y por qué?

    ??? tip "Pista"
        Cero resultados: con `PreparedStatement` el texto completo se compara como **dato**; nunca se interpreta como SQL.

=== "🥇 Avanzado"
    Intenta eliminar (desde código o la consola H2) una categoría que tenga productos. Captura la `SQLException`, identifica el código de error de integridad referencial y muestra al usuario un mensaje comprensible en vez del error técnico.

    ??? success "Discusión"
        H2 lanza `JdbcSQLIntegrityConstraintViolationException` (SQLState `23503`). El servicio puede capturarla y lanzar una excepción de negocio: *"No se puede eliminar: hay productos con esta categoría"*. En S10 lo aplicaremos a la pantalla de productos.

### ✅ Autoevaluación

??? question "1. ¿Por qué no cambiaron los controladores al pasar a JDBC?"
    Porque dependen de las interfaces de servicio, que dependen del contrato del repositorio; solo cambió la implementación.

??? question "2. ¿Qué hace un pool de conexiones?"
    Mantiene conexiones abiertas y las presta; cerrar una conexión la devuelve al pool en lugar de destruirla.

??? question "3. ¿Cómo protege `PreparedStatement` contra la inyección SQL?"
    Envía el SQL y los datos por separado: los datos nunca se interpretan como código.

??? question "4. ¿Para qué sirve el `rollback()` en `save`?"
    Para deshacer cualquier cambio parcial si la operación falla (todo o nada).

??? question "5. ¿Por qué `ProductoRepository` usa `JOIN`?"
    Para traer en una sola consulta los nombres de categoría, marca y unidad que la tabla `producto` solo guarda como ids.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Diseña el modelo relacional de tu dominio (diagrama ER) y escribe su script idempotente con datos iniciales.
2. Implementa los repositorios JDBC de tus entidades detrás de la misma interfaz genérica.
3. Demuestra el **primer listado persistente** en la interfaz: datos que sobreviven al reinicio.
4. Prueba y documenta tres casos: lista vacía, error de conexión (dos instancias) y error de integridad referencial.

### 4.2 Propósito

Cumplir el criterio de la unidad: *demuestra el flujo completo de persistencia mediante un primer listado presentado en la interfaz gráfica*.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S09_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Cuántos archivos fuera de "repository" y "config" tuviste que modificar para pasar a JDBC? ¿Por qué?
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
- El listado de la entidad principal se lee de la base de datos y persiste tras reiniciar.
- Todas las consultas usan `PreparedStatement` con parámetros.
- Se documentan los tres casos de prueba.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Muestra en vivo que los datos persisten y explica qué clase los escribió en disco.
2. ¿Qué ocurre exactamente al cerrar una `Connection` obtenida del pool?
3. Cambia en vivo una consulta para que sea vulnerable a inyección SQL y explica por qué lo es.

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Flujo completo de persistencia con primer listado en la GUI | 35 | Listado persistente demostrado tras reinicio. | Persiste con pasos manuales. | Lee de BD pero no guarda. | Sin persistencia. | |
| 2. Acceso a datos por capas (repositorio JDBC genérico) | 30 | Plantilla genérica y repositorios concretos; servicios intactos. | Repositorios sin plantilla. | SQL en el controlador. | Sin capa de datos. | |
| 3. Seguridad y manejo de errores | 20 | Solo `PreparedStatement`; transacciones; errores comprensibles. | Parametrizado sin transacciones. | Algún SQL concatenado. | SQL concatenado en general. | |
| 4. Modelo relacional y script* | 15 | Diagrama ER coherente y script idempotente. | Script no idempotente. | Sin diagrama. | Sin script. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Investiga **JPA/Hibernate**: con anotaciones como `@Entity` y `@ManyToOne` el *framework* genera el SQL que hoy escribiste a mano. Compara: ¿qué ganas y qué pierdes?

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** JDBC conecta Java con SQL mediante `Connection`, `PreparedStatement` y `ResultSet`; el pool reutiliza conexiones; las transacciones garantizan *todo o nada*; los parámetros `?` evitan la inyección SQL. Y la arquitectura por capas permitió cambiar el almacenamiento sin tocar el resto.

**Dinámica participativa:** "¿Vulnerable o seguro?": el docente proyecta consultas y la clase vota.

**Metacognición:** ¿qué parte de SQL necesitas repasar para tu proyecto?

**Proyección:** en **S10** reemplazamos la validación manual por anotaciones (Jakarta Validation), agregamos búsqueda con filtro y combos con autocompletado, y manejamos errores de integridad al eliminar.

## Bibliografía

- Oracle. (2024). *JDBC Basics (The Java Tutorials)*. https://docs.oracle.com/javase/tutorial/jdbc/
- H2 Database. (2025). *H2 Documentation*. https://h2database.com/
- Wooldridge, B. (2025). *HikariCP*. https://github.com/brettwooldridge/HikariCP
- OWASP Foundation. (2021). *OWASP Top 10: A03 Injection*. https://owasp.org/Top10/
- Elmasri, R., & Navathe, S. B. (2016). *Fundamentals of database systems* (7.ª ed.). Pearson.
