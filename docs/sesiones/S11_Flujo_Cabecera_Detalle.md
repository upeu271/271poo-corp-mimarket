# S11 - Flujo de negocio cabecera–detalle: la venta

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «El peso falso es abominación a Jehová; mas la pesa cabal le agrada» (Proverbios 11:1, RVR1960).

[🧩 Abrir la explicación interactiva de S11](../interactivo/s11/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Todo lo que construimos hasta ahora existe para este momento: **vender**. Una venta tiene una **cabecera** (cliente, comprobante, fecha, totales, usuario) y un **detalle** (una línea por producto). Registrarla bien exige cuatro cosas que no se negocian: totales **exactos** al céntimo, IGV correcto, stock que **no** queda negativo, y que si algo falla **no quede nada a medias**. Hoy construimos la pantalla de venta con carrito, el registro de clientes y una transacción que guarda cabecera, detalle y descuento de stock como una sola operación.

### 1.2 Índice

1. El patrón cabecera–detalle y el carrito como estado intermedio.
2. Dinero exacto: `BigDecimal`, redondeo `HALF_UP` e IGV incluido en el precio.
3. Transacciones de negocio: varias tablas, todo o nada (`saveWith`, `commit`, `rollback`).
4. Estados con `enum`: venta REGISTRADA o ANULADA.
5. Clientes: validación de DNI/RUC, consulta a un servicio web y protección de datos personales (Ley 29733).
6. Autocompletado de texto y sesión de usuario (Singleton).

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Desarrollar** un flujo de negocio cabecera–detalle con cálculos, validaciones, actualización de estado y consistencia.
- **Garantizar** la consistencia de los datos mediante transacciones.

### 1.4 Producto de sesión

Menú **Venta** con dos pantallas: **Clientes** (CRUD con búsqueda) y **Registrar venta** (buscar o registrar cliente, agregar productos al carrito con autocompletado, totales con IGV y botón *Registrar venta* que guarda cabecera + detalle y descuenta stock en una transacción).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva: simulador de transacción (¿qué pasa si falla el paso 3?). | Explicación interactiva de S11. |
| Clase presencial | Construcción por capas: modelo → repositorios → servicios → pantallas. | Pasos 3.1 a 3.10 de esta guía. |
| Evaluación formativa | Demostración de una venta exitosa y de una venta rechazada sin cambios en el stock. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el céntimo perdido y la venta fantasma

Prueba esto en `jshell`: `0.1 + 0.2`. Resultado: `0.30000000000000004`. Ahora imagina miles de ventas al día con `double`: los céntimos "aparecen" y "desaparecen" y el cuadre de caja nunca coincide. Segundo problema: un sistema guardó la cabecera de una venta, se cortó la luz y no guardó el detalle. Resultado: una venta de S/ 21.60 **sin productos**, y un stock que nadie descontó.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S4, ¿qué relación UML había entre `Venta` y `VentaDetalle`? ¿Qué implica para guardarlas?
2. En S9, ¿para qué servía el `rollback()`?

**Comprensión**

1. ¿Por qué los totales de dinero no deberían calcularse con `double`?
2. Si al guardar el tercer producto de una venta no alcanza el stock, ¿qué debe pasar con los dos primeros?

### 1.7 Ubicación en el curso

- Unidad: U2 - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.
- Avance del producto en esta sesión: **flujo de negocio cabecera–detalle** (cierre del producto de la unidad).

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S7 · JavaFX y MVC"] --> B["S8 · Capas, DI y componentes"]
    B --> C["S9 · JDBC"]
    C --> D["S10 · Validación y búsqueda"]
    D --> E["S11 · Cabecera–detalle<br/>(la venta, BigDecimal, transacción)"]
    E --> F["S12 · Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C,D done;
    class E today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Del carrito a la venta**

```mermaid
flowchart LR
    U(["Cajero"]) --> CL["1. Cliente<br/>(buscar / registrar)"]
    CL --> CA["2. Carrito<br/>(vent_carrito)<br/>agregar/quitar productos"]
    CA --> T["3. Totales<br/>TotalesVenta (BigDecimal)"]
    T --> RV["4. Registrar venta"]
    RV --> TX{{"VentaServiceImp.registrarVenta<br/>UNA transacción"}}
    TX --> V[("venta")]
    TX --> VD[("venta_detalle")]
    TX --> P[("producto.stock")]
    TX -- "commit" --> OK["Carrito vacío + Toast"]
    TX -- "rollback" --> ERR["Alert: nada cambió"]
```

El **carrito** es un estado intermedio persistente: puedes agregar y quitar productos antes de confirmar. La **venta** solo se crea al confirmar.

### 2.2 Dinero exacto con `BigDecimal`

```java
0.1 + 0.2                                             // 0.30000000000000004 (double: binario)
BigDecimal.valueOf(0.1).add(BigDecimal.valueOf(0.2))  // 0.3 (decimal exacto)
```

En el minimarket los precios **ya incluyen** IGV (18 %). Entonces:

| | Fórmula | Ejemplo con total S/ 21.60 |
|---|---|---|
| Total | suma de subtotales | 21.60 |
| Base imponible | total / 1.18 (2 decimales, `HALF_UP`) | 18.31 |
| IGV | total − base | 3.29 |

El record `TotalesVenta` encapsula este cálculo para que **todas** las pantallas lo hagan igual.

### 2.3 Transacción de negocio

**Figura 3. Secuencia de `registrarVenta`**

```mermaid
sequenceDiagram
    participant C as VentaController
    participant S as VentaServiceImp
    participant DB as Base de datos
    C->>S: registrarVenta(venta)
    S->>DB: conn.setAutoCommit(false)
    S->>DB: INSERT venta (cabecera) → id_venta
    loop por cada línea
        S->>DB: INSERT venta_detalle
        S->>DB: UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ?
        alt 0 filas actualizadas
            S->>DB: rollback()
            S-->>C: IllegalStateException("Stock insuficiente...")
        end
    end
    S->>DB: commit()
    S-->>C: venta (con id)
```

La clave está en `saveWith(conn, entidad)`: los repositorios usan **la misma conexión** que abrió el servicio, así todo queda dentro de la misma transacción. Y la condición `AND stock >= ?` hace que sea **la base de datos** quien garantiza que el stock nunca quede negativo, incluso si dos cajas venden a la vez.

### 2.4 Estados con `enum`

Una venta no se borra: se **anula**. `EstadoVenta` (REGISTRADA, ANULADA) con su método `puedeAnularse()` encapsula la regla "solo una venta registrada puede anularse". Anular devuelve el stock, también en una transacción.

### 2.5 Datos personales del cliente (Ley 29733)

Consultar los nombres de un DNI en un servicio web es cómodo, pero son **datos personales**. Principios que aplicamos (y que están documentados en `ConsultaDNI`):

- **Consentimiento y finalidad**: se consulta solo para emitir el comprobante, con conocimiento del cliente.
- **Minimización**: se guardan solo DNI, nombres y dirección.
- **Seguridad**: el DNI no se escribe en los *logs*.
- **Proveedor autorizado**: en producción se usa una API con contrato; aquí, por fines didácticos, se lee una página pública con `jsoup` y el sistema funciona aunque el servicio no responda.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** construir el flujo completo de venta (Producto de la sesión en 1.4).

**Propósito de la actividad:** integrar modelo, persistencia, servicios e interfaz en un proceso de negocio real y consistente.

**Orientaciones metodológicas:** es la sesión con más archivos del curso. Sigue el orden (de abajo hacia arriba en las capas) y **compila al terminar cada paso**. Las pantallas solo funcionarán en el paso 3.10.

**Actividades para realizar:**

- **3.1** Agregar `jsoup` y actualizar el módulo.
- **3.2** Completar el modelo: estado, validación del cliente, DTOs y sesión.
- **3.3** Preparar los repositorios para transacciones de negocio.
- **3.4** Crear los repositorios de cliente, usuario, carrito y venta.
- **3.5** Crear los servicios (incluida la transacción de venta).
- **3.6** Crear la consulta de DNI.
- **3.7** Crear los componentes `StageManager` y `AutoCompleteTextField`.
- **3.8** Crear la pantalla de clientes.
- **3.9** Crear la pantalla de venta.
- **3.10** Registrar todo en el contenedor y el menú; probar.

### 3.1 Agregar `jsoup` y actualizar el módulo

- [ ] Crea la rama `s11-venta`.
- [ ] Agrega al `pom.xml`, después de `expressly`:

```xml title="pom.xml (fragmento)"
        <!-- S11 · Consumo de un servicio web (consulta de DNI) -->
        <dependency>
            <groupId>org.jsoup</groupId>
            <artifactId>jsoup</artifactId>
            <version>1.18.1</version>
        </dependency>
```

??? example "`pom.xml` completo tras S11 (puedes reemplazar el tuyo por este)"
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

```java title="src/main/java/module-info.java" hl_lines="15-16"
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

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // El modelo se abre a todos: TableView (javafx.base) y Hibernate Validator lo leen por reflexión
    opens pe.edu.upeu.sysventas.model;

    exports pe.edu.upeu.sysventas;
}
```

**Producto del paso:** *Maven → Reload project* sin errores.

### 3.2 Completar el modelo: estado, validación del cliente, DTOs y sesión

- [ ] Crea el enum de estados y agrega el estado a `Venta` (`@Builder.Default` hace que el *builder* use `REGISTRADA` si no indicas otro):

```java title="src/main/java/pe/edu/upeu/sysventas/enums/EstadoVenta.java"
package pe.edu.upeu.sysventas.enums;

/** Estados posibles de una venta. Solo una venta REGISTRADA puede anularse. */
public enum EstadoVenta {
    REGISTRADA("Registrada"),
    ANULADA("Anulada");

    private final String descripcion;

    EstadoVenta(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean puedeAnularse() {
        return this == REGISTRADA;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/model/Venta.java" hl_lines="26-27"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import pe.edu.upeu.sysventas.enums.EstadoVenta;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Venta extends DocumentoComercial {
    private Cliente dniruc;                  // asociación con el cliente
    private Usuario idUsuario;               // quién registró la venta
    private LocalDate fechaGener;
    private List<VentaDetalle> detalleVenta; // composición: el detalle vive dentro de la venta
    @Builder.Default
    private EstadoVenta estado = EstadoVenta.REGISTRADA;

    /** Total de la venta = suma de los subtotales de su detalle. */
    @Override
    public double calcularTotal() {
        if (detalleVenta == null) return 0;
        return detalleVenta.stream().mapToDouble(VentaDetalle::getSubtotal).sum();
    }
}
```

- [ ] Agrega validaciones a `Cliente` (el DNI tiene 8 dígitos; el RUC, 11):

```java title="src/main/java/pe/edu/upeu/sysventas/model/Cliente.java"
package pe.edu.upeu.sysventas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;
import pe.edu.upeu.sysventas.enums.TipoDocumento;

@Builder
@Data
public class Cliente {
    @NotBlank(message = "El DNI/RUC es obligatorio")
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "El DNI tiene 8 dígitos y el RUC 11")
    String dniruc;
    @NotBlank(message = "Los nombres son obligatorios")
    String nombres;
    String repLegal;
    String direccion;
    @NotNull(message = "El tipo de documento es obligatorio")
    TipoDocumento tipoDocumento;
}
```

- [ ] Crea el modelo del **carrito temporal** (`vent_carrito`): cada línea que agregas en pantalla se guarda aquí, asociada al cliente (`dniruc`) y al usuario, hasta que registras la venta:

```java title="src/main/java/pe/edu/upeu/sysventas/model/VentCarrito.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.upeu.sysventas.enums.TipoProducto;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentCarrito {

    private Long idCarrito;
    private String dniruc;
    private Producto idProducto;
    private String nombreProducto;
    private Double cantidad;
    private Double punitario;
    private Double ptotal;
    private int estado;
    private Usuario idUsuario;
    private TipoProducto tipoProducto;
}
```

- [ ] En el paquete `dto`, crea el cálculo de totales, dos DTOs de apoyo y la sesión:

```java title="src/main/java/pe/edu/upeu/sysventas/dto/TotalesVenta.java"
package pe.edu.upeu.sysventas.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Totales de una venta calculados con BigDecimal (dinero exacto, sin errores de double).
 * Los precios del minimarket YA incluyen IGV: total = base + igv, con base = total / 1.18.
 */
public record TotalesVenta(BigDecimal base, BigDecimal igv, BigDecimal total) {

    public static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    /** Suma los subtotales (cantidad × precio) y separa base imponible e IGV. */
    public static TotalesVenta desdeSubtotales(Collection<Double> subtotales) {
        BigDecimal total = subtotales.stream()
                .map(BigDecimal::valueOf)              // valueOf(double) usa el texto "4.5", no el binario
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal base = total.divide(BigDecimal.ONE.add(TASA_IGV), 2, RoundingMode.HALF_UP);
        return new TotalesVenta(base, total.subtract(base), total);
    }

    /** Subtotal de una línea: cantidad × precio unitario, redondeado a céntimos. */
    public static BigDecimal subtotal(double cantidad, double precioUnitario) {
        return BigDecimal.valueOf(cantidad)
                .multiply(BigDecimal.valueOf(precioUnitario))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/dto/ModeloDataAutocomplet.java"
package pe.edu.upeu.sysventas.dto;

import lombok.Data;

/**
 * DTO para autocompletado de combos/búsquedas.
 * No requiere cambios — es un POJO simple.
 */

@Data
public class ModeloDataAutocomplet {
    private String idx;
    private String nameDysplay;
    private String otherData;

    @Override
    public String toString()
    {
        return idx+" - "+nameDysplay;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/dto/PersonaDto.java"
package pe.edu.upeu.sysventas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PersonaDto {
    String dni, nombre, apellidoPaterno, apellidoMaterno;
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/dto/SessionManager.java"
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
```

`SessionManager` es un Singleton que guarda **quién** está usando el sistema: la venta registrará ese usuario. El inicio de sesión real llega en S13; por ahora lo "simulamos" al arrancar (paso 3.10).

**Producto del paso:** compila.

### 3.3 Preparar los repositorios para transacciones de negocio

- [ ] En `AbstractJpaRepository` agrega `saveWith` (inserta usando una conexión que **ya** tiene una transacción abierta):

```java title="src/main/java/pe/edu/upeu/sysventas/repository/AbstractJpaRepository.java" hl_lines="36-42"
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

    /**
     * Inserta usando una conexión que ya tiene una transacción abierta.
     * Lo usa un servicio que necesita guardar varias cosas "todo o nada".
     */
    public T saveWith(Connection conn, T entity) throws SQLException {
        return insert(conn, entity);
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

- [ ] En `ProductoRepository` agrega `descontarStock` y `reponerStock` (al final de la clase):

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ProductoRepository.java" hl_lines="108-126"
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

    /**
     * Descuenta stock dentro de una transacción. La condición "stock >= ?" hace que la
     * base NO actualice si no alcanza: entonces devuelve 0 filas y el servicio hace rollback.
     */
    public int descontarStock(Connection conn, Long idProducto, double cantidad) throws SQLException {
        try (var ps = conn.prepareStatement(
                "UPDATE producto SET stockold = stock, stock = stock - ? WHERE id_producto = ? AND stock >= ?")) {
            ps.setDouble(1, cantidad);
            ps.setLong(2, idProducto);
            ps.setDouble(3, cantidad);
            return ps.executeUpdate();
        }
    }

    /** Devuelve stock (al anular una venta). */
    public void reponerStock(Connection conn, Long idProducto, double cantidad) throws SQLException {
        executeUpdate(conn, "UPDATE producto SET stockold = stock, stock = stock + ? WHERE id_producto = ?",
                cantidad, idProducto);
    }

    public List<Producto> listAutoCompletProducto(String filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.nombre LIKE ?", filter);
    }

    public List<Producto> listProductoMarca(Integer filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.id_marca = ?", filter);
    }


}
```

**Producto del paso:** compila.

### 3.4 Crear los repositorios de cliente, usuario, carrito y venta

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ClienteRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteRepository extends AbstractJpaRepository<Cliente, String> {
    @Override protected String getTableName() { return "cliente"; }
    @Override protected String getPkColumn()  { return "dniruc"; }

    @Override
    protected Cliente mapRow(ResultSet rs) throws SQLException {
        return Cliente.builder()
                .dniruc(rs.getString("dniruc"))
                .nombres(rs.getString("nombres"))
                .direccion(rs.getString("direccion"))
                .repLegal(rs.getString("rep_legal"))
                .tipoDocumento(TipoDocumento.valueOf(rs.getString("tipo_documento")))
                .build();
    }

    @Override
    protected Cliente insert(Connection conn, Cliente e) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO cliente(dniruc,nombres,rep_legal,tipo_documento, direccion) VALUES(?,?,?,?, ?)")) {
            ps.setString(1, e.getDniruc());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getRepLegal());
            ps.setString(4, e.getTipoDocumento().name());
            ps.setString(5, e.getDireccion());
            ps.executeUpdate();
        }
        return e;
    }
    @Override
    protected Cliente updateRow(Connection conn, Cliente e) throws SQLException {
        executeUpdate(conn,
                "UPDATE cliente SET nombres=?,rep_legal=?,tipo_documento=?,direccion=? WHERE dniruc=?",
                e.getNombres(),
                e.getRepLegal(),
                e.getTipoDocumento().name(),
                e.getDireccion(),
                e.getDniruc());
        return e;
    }
}
```

??? example "Código completo de `UsuarioRepository.java` (77 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/UsuarioRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Perfil;
    import pe.edu.upeu.sysventas.model.Usuario;

    import java.sql.Connection;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.util.List;
    import java.util.Optional;

    public class UsuarioRepository extends AbstractJpaRepository<Usuario, Long> {
        private static final String SELECT_JOIN =
                "SELECT u.*, p.nombre AS perfil_nombre, p.codigo AS perfil_codigo " +
                        "FROM usuario u JOIN perfil p ON u.id_perfil = p.id_perfil ";
        @Override
        protected String getTableName() {return "usuario";}
        @Override
        protected String getPkColumn() {return "id_usuario";}

        @Override
        public List<Usuario> findAll() {
            return executeQuery(SELECT_JOIN);
        }

        @Override
        public Optional<Usuario> findById(Long id) {
            return executeQueryOne(SELECT_JOIN + "WHERE u.id_usuario = ?", id);
        }

        @Override
        protected Usuario mapRow(ResultSet rs) throws SQLException {
            Perfil perfil = Perfil.builder()
                    .idPerfil(rs.getLong("id_perfil"))
                    .nombre(rs.getString("perfil_nombre"))
                    .codigo(rs.getString("perfil_codigo"))
                    .build();

            return Usuario.builder()
                    .idUsuario(rs.getLong("id_usuario"))
                    .usuario(rs.getString("usuario"))
                    .clave(rs.getString("clave"))
                    .estado(rs.getString("estado"))
                    .idPerfil(perfil)
                    .build();
        }
        public Optional<Usuario> buscarUsuario(String usuario) {
            return executeQueryOne(SELECT_JOIN + "WHERE u.usuario = ?",
                    usuario);
        }

        public Optional<Usuario> findByUsuarioAndClave(String usuario, String clave) {
            return executeQueryOne(SELECT_JOIN + "WHERE u.usuario = ? AND u.clave = ?",
                    usuario,
                    clave
            );
        }

        @Override
        protected Usuario insert(Connection conn, Usuario entity) throws SQLException {
            long id = executeInsertGetKey(conn,
                    "INSERT INTO usuario(usuario,clave,estado,id_perfil) VALUES(?,?,?,?)",
                    entity.getUsuario(), entity.getClave(), entity.getEstado(),
                    entity.getIdPerfil() != null ? entity.getIdPerfil().getIdPerfil() : null);
            entity.setIdUsuario(id); return entity;
        }

        @Override
        protected Usuario updateRow(Connection conn, Usuario entity) throws SQLException {
            executeUpdate(conn,
                    "UPDATE usuario SET usuario=?,clave=?,estado=?,id_perfil=? WHERE id_usuario=?",
                    entity.getUsuario(), entity.getClave(), entity.getEstado(),
                    entity.getIdPerfil() != null ? entity.getIdPerfil().getIdPerfil() : null,
                    entity.getIdUsuario());
            return entity;
        }
    }
    ```

??? example "Código completo de `VentCarritoRepository.java` (70 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/VentCarritoRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Producto;
    import pe.edu.upeu.sysventas.model.Usuario;
    import pe.edu.upeu.sysventas.model.VentCarrito;

    import java.sql.Connection;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.util.List;
    import java.util.Optional;

    public class VentCarritoRepository extends AbstractJpaRepository<VentCarrito, Long> {
        @Override protected String getTableName() { return "vent_carrito"; }
        @Override protected String getPkColumn()  { return "id_carrito"; }

        private static final String SELECT_JOIN =
                "SELECT vc.*, p.nombre AS prod_nombre, p.pu AS prod_pu, p.stock AS prod_stock " +
                "FROM vent_carrito vc " +
                "JOIN producto p ON vc.id_producto = p.id_producto ";

        @Override public List<VentCarrito> findAll() { return executeQuery(SELECT_JOIN); }
        @Override public Optional<VentCarrito> findById(Long id) {
            return executeQueryOne(SELECT_JOIN + "WHERE vc.id_carrito = ?", id);
        }

        @Override
        protected VentCarrito mapRow(ResultSet rs) throws SQLException {
            VentCarrito vc = new VentCarrito();
            vc.setIdCarrito(rs.getLong("id_carrito"));
            vc.setDniruc(rs.getString("dniruc"));
            vc.setNombreProducto(rs.getString("nombre_producto"));
            vc.setCantidad(rs.getDouble("cantidad"));
            vc.setPunitario(rs.getDouble("punitario"));
            vc.setPtotal(rs.getDouble("ptotal"));
            vc.setEstado(rs.getInt("estado"));
            // Producto mínimo (solo id y nombre para la tabla)
            Producto p = Producto.builder().idProducto(rs.getLong("id_producto"))
                    .nombre(rs.getString("prod_nombre")).build();
            vc.setIdProducto(p);
            // Usuario mínimo (solo id)
            Usuario u = new Usuario();
            u.setIdUsuario(rs.getLong("id_usuario"));
            vc.setIdUsuario(u);
            return vc;
        }
        @Override
        protected VentCarrito insert(Connection conn, VentCarrito e) throws SQLException {
            long id = executeInsertGetKey(conn,
                    "INSERT INTO vent_carrito(dniruc,id_producto,nombre_producto,cantidad,punitario,ptotal,estado,id_usuario,tipo_producto) VALUES(?,?,?,?,?,?,?,?,?)",
                    e.getDniruc(),e.getIdProducto().getIdProducto(),e.getNombreProducto(),
                    e.getCantidad(),e.getPunitario(),e.getPtotal(),e.getEstado(),
                    e.getIdUsuario().getIdUsuario(), e.getTipoProducto().name() );
            e.setIdCarrito(id); return e;
        }
        @Override
        protected VentCarrito updateRow(Connection conn, VentCarrito e) throws SQLException {
            executeUpdate(conn,
                    "UPDATE vent_carrito SET dniruc=?,id_producto=?,nombre_producto=?,cantidad=?,punitario=?,ptotal=?,estado=? WHERE id_carrito=?",
                    e.getDniruc(),e.getIdProducto().getIdProducto(),e.getNombreProducto(),
                    e.getCantidad(),e.getPunitario(),e.getPtotal(),e.getEstado(),e.getIdCarrito());
            return e;
        }
        public List<VentCarrito> listaCarritoCliente(String dniruc) {
            return executeQuery(SELECT_JOIN + "WHERE vc.dniruc = ?", dniruc);
        }
        public void deleteByDniruc(String dniruc) {
            executeUpdateStandalone("DELETE FROM vent_carrito WHERE dniruc = ?", dniruc);
        }
    }
    ```

??? example "Código completo de `VentaDetalleRepository.java` (37 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/VentaDetalleRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Producto;
    import pe.edu.upeu.sysventas.model.Venta;
    import pe.edu.upeu.sysventas.model.VentaDetalle;

    import java.sql.Connection;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    public class VentaDetalleRepository extends AbstractJpaRepository<VentaDetalle, Long> {
        @Override protected String getTableName() { return "venta_detalle"; }
        @Override protected String getPkColumn()  { return "id_venta_detalle"; }
        @Override
        protected VentaDetalle mapRow(ResultSet rs) throws SQLException {
            Venta v = new Venta(); v.setId(rs.getLong("id_venta"));
            Producto p = new Producto(); p.setIdProducto(rs.getLong("id_producto"));
            return VentaDetalle.builder().idVentaDetalle(rs.getLong("id_venta_detalle"))
                    .pu(rs.getDouble("pu")).cantidad(rs.getDouble("cantidad"))
                    .descuento(rs.getDouble("descuento")).subtotal(rs.getDouble("subtotal"))
                    .idVenta(v).idProducto(p).build();
        }
        @Override
        protected VentaDetalle insert(Connection conn, VentaDetalle e) throws SQLException {
            long id = executeInsertGetKey(conn,
                    "INSERT INTO venta_detalle(pu,cantidad,descuento,subtotal,id_venta,id_producto) VALUES(?,?,?,?,?,?)",
                    e.getPu(),e.getCantidad(),e.getDescuento(),e.getSubtotal(),
                    e.getIdVenta().getId(),e.getIdProducto().getIdProducto());
            e.setIdVentaDetalle(id); return e;
        }
        @Override
        protected VentaDetalle updateRow(Connection conn, VentaDetalle e) throws SQLException {
            executeUpdate(conn,"UPDATE venta_detalle SET pu=?,cantidad=?,descuento=?,subtotal=?,id_venta=?,id_producto=? WHERE id_venta_detalle=?",
                    e.getPu(),e.getCantidad(),e.getDescuento(),e.getSubtotal(),
                    e.getIdVenta().getId(),e.getIdProducto().getIdProducto(),e.getIdVentaDetalle()); return e;
        }

    }
    ```

`VentaRepository` es el más completo: `findById` trae la cabecera con el nombre del cliente **y** su detalle (lo necesita la anulación), y `cambiarEstado` actualiza el estado dentro de una transacción:

```java title="src/main/java/pe/edu/upeu/sysventas/repository/VentaRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VentaRepository extends AbstractJpaRepository<Venta, Long> {
    @Override protected String getTableName() { return "venta"; }
    @Override protected String getPkColumn()  { return "id_venta"; }

    @Override
    protected Venta mapRow(ResultSet rs) throws SQLException {
        // Construye cliente con nombre si la columna existe (viene del JOIN en findById)
        Cliente.ClienteBuilder cliBuilder = Cliente.builder()
                        .dniruc(rs.getString("dniruc"))
                .nombres(rs.getString("nombres"));

        //try { cliBuilder.nombres(rs.getString("nombres")); } catch (SQLException ignored) {}

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getLong("id_usuario"));

        Venta v=new Venta();
        v.setId(rs.getLong("id_venta"));
        v.setPrecioBase(rs.getDouble("precio_base"));
        v.setIgv(rs.getDouble("igv"));
        v.setPrecioTotal(rs.getDouble("precio_total"));
        v.setDniruc(cliBuilder.build());
        v.setIdUsuario(usuario);
        v.setNumDoc(rs.getString("num_doc"));
        v.setFechaGener(rs.getTimestamp("fecha_gener")
                .toInstant()
                .atZone(ZoneId.systemDefault()) // O ZoneId.of("America/Lima"), etc.
                .toLocalDate());
        v.setSerie(rs.getString("serie"));
        v.setTipoDoc(rs.getString("tipo_doc"));
        v.setEstado(pe.edu.upeu.sysventas.enums.EstadoVenta.valueOf(rs.getString("estado")));

        return v;

       /* return Venta.builder()
                .id(rs.getLong("id_venta"))
                .precioBase(rs.getDouble("precio_base"))
                .igv(rs.getDouble("igv"))
                .precioTotal(rs.getDouble("precio_total"))
                .dniruc(cliBuilder.build())
                .idUsuario(usuario)
                .numDoc(rs.getString("num_doc"))
                .fechaGener(rs.getTimestamp("fecha_gener")
                        .toInstant()
                        .atZone(ZoneId.systemDefault()) // O ZoneId.of("America/Lima"), etc.
                        .toLocalDate())
                .serie(rs.getString("serie")).tipoDoc(rs.getString("tipo_doc"))
                .build();*/
    }

    @Override
    protected Venta insert(Connection conn, Venta e) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO venta(precio_base,igv,precio_total,dniruc,id_usuario,num_doc,fecha_gener,serie,tipo_doc,estado) VALUES(?,?,?,?,?,?,?,?,?,?)",
                e.getPrecioBase(), e.getIgv(), e.getPrecioTotal(),
                e.getDniruc().getDniruc(), e.getIdUsuario().getIdUsuario(),
                e.getNumDoc(), e.getFechaGener(),
                e.getSerie(), e.getTipoDoc(), e.getEstado().name());
        e.setId(id);
        return e;
    }

    @Override
    protected Venta updateRow(Connection conn, Venta e) throws SQLException {
        executeUpdate(conn,
                "UPDATE venta SET precio_base=?,igv=?,precio_total=?,dniruc=?,id_usuario=?,num_doc=?,fecha_gener=?,serie=?,tipo_doc=?,estado=? WHERE id_venta=?",
                e.getPrecioBase(), e.getIgv(), e.getPrecioTotal(),
                e.getDniruc().getDniruc(), e.getIdUsuario().getIdUsuario(),
                e.getNumDoc(), e.getFechaGener(),
                e.getSerie(), e.getTipoDoc(), e.getEstado().name(), e.getId());
        return e;
    }

    /** Lista todas las ventas con el nombre del cliente (mapRow lo necesita). */
    @Override
    public List<Venta> findAll() {
        return executeQuery("SELECT v.*, c.nombres FROM venta v " +
                "JOIN cliente c ON v.dniruc = c.dniruc ORDER BY v.id_venta");
    }

    /**
     * findById con JOIN a cliente + eager-load de detalles.
     * Necesario para JasperReports y impresión ESC/POS.
     */
    @Override
    public Optional<Venta> findById(Long id) {
        Optional<Venta> opt = executeQueryOne(
                "SELECT v.*, c.nombres FROM venta v " +
                "JOIN cliente c ON v.dniruc = c.dniruc WHERE v.id_venta = ?", id);
        opt.ifPresent(v -> v.setDetalleVenta(loadDetalles(id)));
        return opt;
    }

    private List<VentaDetalle> loadDetalles(Long idVenta) {
        List<VentaDetalle> detalles = new ArrayList<>();
        String sql = "SELECT vd.*, p.nombre AS prod_nombre FROM venta_detalle vd " +
                     "JOIN producto p ON vd.id_producto = p.id_producto WHERE vd.id_venta = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(VentaDetalle.builder()
                            .idVentaDetalle(rs.getLong("id_venta_detalle"))
                            .pu(rs.getDouble("pu")).cantidad(rs.getDouble("cantidad"))
                            .descuento(rs.getDouble("descuento")).subtotal(rs.getDouble("subtotal"))
                            .idProducto(Producto.builder().idProducto(rs.getLong("id_producto"))
                                    .nombre(rs.getString("prod_nombre")).build())
                            .build());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error cargando detalles de venta", e);
        }
        return detalles;
    }

    /** Cambia solo el estado, dentro de la transacción del servicio. */
    public void cambiarEstado(Connection conn, Long idVenta, String estado) throws SQLException {
        executeUpdate(conn, "UPDATE venta SET estado = ? WHERE id_venta = ?", estado, idVenta);
    }
}
```

**Producto del paso:** compila.

### 3.5 Crear los servicios (incluida la transacción de venta)

- [ ] Servicios de apoyo (siguen el molde de S5/S7):

??? example "Código completo de `IClienteService.java` (10 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IClienteService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
    import pe.edu.upeu.sysventas.model.Cliente;

    import java.util.List;

    public interface IClienteService extends ICrudGenericoService<Cliente, String>{
        List<ModeloDataAutocomplet> listAutoCompletCliente();
    }
    ```

??? example "Código completo de `ClienteServiceImp.java` (45 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/ClienteServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
    import pe.edu.upeu.sysventas.model.Cliente;
    import pe.edu.upeu.sysventas.repository.ClienteRepository;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.service.IClienteService;

    import java.util.ArrayList;
    import java.util.List;

    public class ClienteServiceImp extends CrudGenericoServiceImp<Cliente, String>
            implements IClienteService {

        private static final Logger logger = LoggerFactory.getLogger(ClienteServiceImp.class);
        private final ClienteRepository clienteRepository;

        public ClienteServiceImp(ClienteRepository clienteRepository) {
            this.clienteRepository = clienteRepository;
        }

        @Override
        protected ICrudGenericoRepository<Cliente, String> getRepo() {
            return clienteRepository;
        }

        @Override
        public List<ModeloDataAutocomplet> listAutoCompletCliente() {
            List<ModeloDataAutocomplet> listarclientes = new ArrayList<>();
            try {
                for (Cliente cliente : clienteRepository.findAll()) {
                    ModeloDataAutocomplet data = new ModeloDataAutocomplet();
                    data.setIdx(cliente.getDniruc());
                    data.setNameDysplay(cliente.getNombres());
                    data.setOtherData(cliente.getTipoDocumento().name()+";"+cliente.getDireccion());
                    listarclientes.add(data);
                }
            } catch (Exception e) {
                logger.error("Error durante la operación", e);
            }
            return listarclientes;
        }
    }
    ```

??? example "Código completo de `IUsuarioService.java` (6 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IUsuarioService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.Usuario;

    public interface IUsuarioService extends ICrudGenericoService<Usuario, Long> {
    }
    ```

??? example "Código completo de `UsuarioServiceImp.java` (20 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/UsuarioServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import pe.edu.upeu.sysventas.model.Usuario;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.UsuarioRepository;
    import pe.edu.upeu.sysventas.service.IUsuarioService;

    /** S11: solo lo necesitamos para asociar la venta al usuario. El login llega en S13. */
    public class UsuarioServiceImp extends CrudGenericoServiceImp<Usuario, Long> implements IUsuarioService {
        private final UsuarioRepository repo;

        public UsuarioServiceImp(UsuarioRepository repo) {
            this.repo = repo;
        }

        @Override
        protected ICrudGenericoRepository<Usuario, Long> getRepo() {
            return repo;
        }
    }
    ```

??? example "Código completo de `IVentaCarritoService.java` (10 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IVentaCarritoService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.VentCarrito;

    import java.util.List;

    public interface IVentaCarritoService extends ICrudGenericoService<VentCarrito, Long>{
        List<VentCarrito> listaCarritoCliente(String dni);
        void deleteCarAll(String dniruc);
    }
    ```

??? example "Código completo de `VentaCarritoServiceImp.java` (33 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/VentaCarritoServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import pe.edu.upeu.sysventas.model.VentCarrito;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.VentCarritoRepository;
    import pe.edu.upeu.sysventas.service.IVentaCarritoService;

    import java.util.List;

    public class VentaCarritoServiceImp extends CrudGenericoServiceImp<VentCarrito, Long>
            implements IVentaCarritoService {

        private final VentCarritoRepository ventCarritoRepository;

        public VentaCarritoServiceImp(VentCarritoRepository ventCarritoRepository) {
            this.ventCarritoRepository = ventCarritoRepository;
        }

        @Override
        protected ICrudGenericoRepository<VentCarrito, Long> getRepo() {
            return ventCarritoRepository;
        }

        @Override
        public List<VentCarrito> listaCarritoCliente(String dni) {
            return ventCarritoRepository.listaCarritoCliente(dni);
        }

        @Override
        public void deleteCarAll(String dniruc) {
            ventCarritoRepository.deleteByDniruc(dniruc);
        }
    }
    ```

??? example "Código completo de `IVentaDetalleService.java` (6 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IVentaDetalleService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.VentaDetalle;

    public interface IVentaDetalleService extends ICrudGenericoService<VentaDetalle, Long>{
    }
    ```

??? example "Código completo de `VentaDetalleServiceImp.java` (21 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/VentaDetalleServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import pe.edu.upeu.sysventas.model.VentaDetalle;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.VentaDetalleRepository;
    import pe.edu.upeu.sysventas.service.IVentaDetalleService;

    public class VentaDetalleServiceImp extends CrudGenericoServiceImp<VentaDetalle, Long>
            implements IVentaDetalleService {

        private final VentaDetalleRepository repository;

        public VentaDetalleServiceImp(VentaDetalleRepository repository) {
            this.repository = repository;
        }

        @Override
        protected ICrudGenericoRepository<VentaDetalle, Long> getRepo() {
            return repository;
        }
    }
    ```

- [ ] `ProductoService` agrega la lista para el autocompletado (id, nombre y `"precio:stock:tipo"`):

```java title="src/main/java/pe/edu/upeu/sysventas/service/IProductoService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
import pe.edu.upeu.sysventas.model.Producto;

import java.util.List;

public interface IProductoService extends ICrudGenericoService<Producto, Long>{
    List<ComboBoxOption> listarTipoProducto();
    List<ModeloDataAutocomplet> listAutoCompletProducto();

}
```

??? example "Código completo de `ProductoServiceImp.java` (63 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/ProductoServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import lombok.RequiredArgsConstructor;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import pe.edu.upeu.sysventas.dto.ComboBoxOption;
    import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
    import pe.edu.upeu.sysventas.enums.TipoProducto;
    import pe.edu.upeu.sysventas.model.Producto;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.ProductoRepository;
    import pe.edu.upeu.sysventas.service.IProductoService;

    import java.util.ArrayList;
    import java.util.List;

    @RequiredArgsConstructor
    public class ProductoServiceImp extends CrudGenericoServiceImp<Producto, Long> implements IProductoService {

        Logger logger= LoggerFactory.getLogger(ProductoServiceImp.class);

        private final ProductoRepository productoRepository;
        @Override
        protected ICrudGenericoRepository<Producto, Long> getRepo() {
            return productoRepository;
        }

        @Override
        public List<ComboBoxOption> listarTipoProducto() {
            List<ComboBoxOption> listar=new ArrayList<>();
            for (TipoProducto tp:TipoProducto.values()){
                ComboBoxOption cb=new ComboBoxOption();
                cb.setKey(tp.name());
                cb.setValue(tp.getDescripcion());
                listar.add(cb);
            }
            return listar;
        }

        @Override
        public List<Producto> findAll() {
            return productoRepository.findAll();
        }

        @Override
        public List<ModeloDataAutocomplet> listAutoCompletProducto() {
            List<ModeloDataAutocomplet> listarProducto = new ArrayList<>();
            try {
                productoRepository.findAll().forEach(producto -> {
                    ModeloDataAutocomplet data = new ModeloDataAutocomplet();
                    data.setIdx(String.valueOf(producto.getIdProducto()));
                    data.setNameDysplay(producto.getNombre());
                    data.setOtherData(producto.getPu() + ":" + producto.getStock() + ":" +producto.getTipoProducto().name());
                    listarProducto.add(data);
                });
            } catch (Exception e) {
                logger.error("Error al realizar la búsqueda", e);
            }
            return listarProducto;
        }


    }
    ```

- [ ] Y el corazón de la sesión: el servicio de venta con sus dos transacciones:

```java title="src/main/java/pe/edu/upeu/sysventas/service/IVentaService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.model.Venta;


public interface IVentaService extends ICrudGenericoService<Venta, Long> {
    /** Guarda cabecera + detalle y descuenta stock en UNA transacción (todo o nada). */
    Venta registrarVenta(Venta venta);

    /** Marca la venta como ANULADA y devuelve el stock, también en una transacción. */
    void anularVenta(Long idVenta);

}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/VentaServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
}
```

Sigue los comentarios numerados de `registrarVenta`: (1) abrir la transacción, (2) cabecera, (3) cada línea, (4) regla de stock, (5) confirmar. Cualquier excepción en el camino lleva al `rollback()`. El servicio recibe un `DataSource` por constructor (inyección): así puede abrir la conexión que compartirán los tres repositorios.

**Producto del paso:** compila.

### 3.6 Crear la consulta de DNI

- [ ] Crea el paquete `pe.edu.upeu.sysventas.utils`:

```java title="src/main/java/pe/edu/upeu/sysventas/utils/ConsultaDNI.java"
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
```

Si el servicio no responde (sin internet, cambió la página), devuelve `null` y el cajero registra al cliente manualmente: **el sistema no depende de un tercero para vender**.

**Producto del paso:** compila.

### 3.7 Crear los componentes `StageManager` y `AutoCompleteTextField`

```java title="src/main/java/pe/edu/upeu/sysventas/components/StageManager.java"
package pe.edu.upeu.sysventas.components;

import javafx.stage.Stage;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


public class StageManager {
    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

}
```

??? example "Código completo de `AutoCompleteTextField.java` (75 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/AutoCompleteTextField.java"
    package pe.edu.upeu.sysventas.components;

    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;
    import javafx.geometry.Side;
    import javafx.scene.control.ContextMenu;
    import javafx.scene.control.MenuItem;
    import javafx.scene.control.TextField;
    import javafx.scene.input.KeyEvent;
    import javafx.scene.layout.VBox;

    import java.util.SortedSet;

    public class AutoCompleteTextField<T>{

        private TextField autoCompleteTextField;
        private final SortedSet<T> entries;
        private final ContextMenu entryMenu = new ContextMenu();
        VBox vbox = new VBox();
        private T lastSelectedObject;

        public AutoCompleteTextField(SortedSet<T> entries, TextField autTF) {
            this.entries = entries;
            this.autoCompleteTextField=autTF;
            //this.autoCompleteTextField.setOnKeyReleased(this::handleKeyReleased);
            this.autoCompleteTextField.setOnKeyTyped(this::handleKeyReleased);
        }

        public void handleKeyReleased(KeyEvent event) {
            acccion();
        }

        // Método para manejar clics del mouse


        public void acccion(){
            ObservableList<MenuItem> menuItems = FXCollections.observableArrayList();
            String input = this.autoCompleteTextField.getText().toLowerCase();

            // Filtro de elementos que coinciden con la entrada
            entries.stream()
                    .filter(e -> e.toString().toLowerCase().contains(input))
                    .forEach(entry -> {
                        MenuItem item = new MenuItem(entry.toString());
                        //vbox.getChildren().add(new Button(item.getText()));
                        item.setOnAction(e -> {
                            this.autoCompleteTextField.setText(entry.toString());
                            lastSelectedObject = entry;
                            entryMenu.hide();
                        });

                        menuItems.add(item);
                        entryMenu.hide();
                    });
            /*ScrollPane scrollPane = new ScrollPane(vbox);
            scrollPane.setPrefHeight(150); // Altura del área de scroll
            scrollPane.setFitToWidth(true);
            CustomMenuItem scrollableItem = new CustomMenuItem(scrollPane, false);
            entryMenu.getItems().setAll(scrollableItem);*/
            entryMenu.getItems().setAll(menuItems);
            if (!menuItems.isEmpty()) {
                entryMenu.show(this.autoCompleteTextField, Side.BOTTOM, 0, 0);
            } else {
                entryMenu.hide();
            }
        }

        public ContextMenu getEntryMenu() {
            return entryMenu;
        }

        public T getLastSelectedObject() {
            return lastSelectedObject;
        }
    }
    ```

- [ ] Copia `img/background.jpg` del zip de recursos si aún no está en `src/main/resources/img/` (la usa la vista de venta).

**Producto del paso:** compila.

### 3.8 Crear la pantalla de clientes

??? example "Código completo de `main_cliente.fxml` (52 líneas): clic para desplegar"
    ```xml title="src/main/resources/view/main_cliente.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.geometry.Insets?>
    <?import javafx.scene.control.*?>
    <?import javafx.scene.layout.*?>
    <?import javafx.scene.text.Font?>

    <AnchorPane fx:id="miContenedor" xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1"
                fx:controller="pe.edu.upeu.sysventas.controller.ClienteController">
       <children>
          <BorderPane AnchorPane.topAnchor="5.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.bottomAnchor="5.0">
             <top>
                <HBox spacing="10.0" alignment="CENTER_LEFT">
                   <Label text="Gestionar Clientes"><font><Font name="System Bold" size="20.0"/></font></Label>
                   <Pane HBox.hgrow="ALWAYS"/>
                   <Label text="Buscar:"/>
                   <TextField fx:id="txtFiltroDato" promptText="DNI o nombre"/>
                   <padding><Insets bottom="8.0"/></padding>
                </HBox>
             </top>
             <left>
                <GridPane hgap="6.0" vgap="6.0" prefWidth="330.0">
                   <columnConstraints>
                      <ColumnConstraints minWidth="100.0"/>
                      <ColumnConstraints hgrow="ALWAYS"/>
                   </columnConstraints>
                   <children>
                      <Label text="Tipo doc." GridPane.rowIndex="0"/>
                      <ComboBox fx:id="cbxTipoDoc" maxWidth="1.7976931348623157E308" GridPane.columnIndex="1" GridPane.rowIndex="0"/>
                      <Label text="DNI / RUC" GridPane.rowIndex="1"/>
                      <TextField fx:id="txtDniRuc" GridPane.columnIndex="1" GridPane.rowIndex="1"/>
                      <Label text="Nombres" GridPane.rowIndex="2"/>
                      <TextField fx:id="txtNombres" GridPane.columnIndex="1" GridPane.rowIndex="2"/>
                      <Label text="Rep. legal" GridPane.rowIndex="3"/>
                      <TextField fx:id="txtRepLegal" GridPane.columnIndex="1" GridPane.rowIndex="3"/>
                      <Label text="Dirección" GridPane.rowIndex="4"/>
                      <TextField fx:id="txtDireccion" GridPane.columnIndex="1" GridPane.rowIndex="4"/>
                      <HBox spacing="8.0" GridPane.columnIndex="1" GridPane.rowIndex="5">
                         <Button text="Guardar" onAction="#validarFormulario" defaultButton="true"/>
                         <Button text="Cancelar" onAction="#clearForm"/>
                      </HBox>
                      <Label fx:id="lbnMsg" wrapText="true" GridPane.columnSpan="2" GridPane.rowIndex="6"/>
                   </children>
                   <padding><Insets right="10.0"/></padding>
                </GridPane>
             </left>
             <center>
                <TableView fx:id="tableView"/>
             </center>
          </BorderPane>
       </children>
    </AnchorPane>
    ```

```java title="src/main/java/pe/edu/upeu/sysventas/controller/ClienteController.java"
package pe.edu.upeu.sysventas.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.ColumnInfo;
import pe.edu.upeu.sysventas.components.TableViewHelper;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.components.ToltipCustom;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.model.Cliente;
import pe.edu.upeu.sysventas.service.IClienteService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Mantenimiento de clientes: mismo esquema que ProductoController, con clave String (DNI/RUC). */
@RequiredArgsConstructor
public class ClienteController {
    private final IClienteService clienteService;

    @FXML private AnchorPane miContenedor;
    @FXML private ComboBox<TipoDocumento> cbxTipoDoc;
    @FXML private TextField txtDniRuc, txtNombres, txtRepLegal, txtDireccion, txtFiltroDato;
    @FXML private TableView<Cliente> tableView;
    @FXML private Label lbnMsg;

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> filtrados;
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final ToltipCustom ttc = new ToltipCustom();
    private boolean editando = false;

    @FXML
    public void initialize() {
        cbxTipoDoc.getItems().setAll(TipoDocumento.values());

        LinkedHashMap<String, ColumnInfo> columns = new LinkedHashMap<>();
        columns.put("DNI/RUC", new ColumnInfo("dniruc", 110.0));
        columns.put("Nombres", new ColumnInfo("nombres", 230.0));
        columns.put("Tipo", new ColumnInfo("tipoDocumento", 90.0));
        columns.put("Dirección", new ColumnInfo("direccion", 200.0));

        Consumer<Cliente> updateAction = this::editForm;
        Consumer<Cliente> deleteAction = c -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar a " + c.getNombres() + "?", ButtonType.YES, ButtonType.NO);
            if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                try {
                    clienteService.delete(c.getDniruc());
                    mostrarToast("Cliente eliminado");
                    listar();
                } catch (RuntimeException e) {   // p. ej. el cliente ya tiene ventas (FK)
                    lbnMsg.setText("No se puede eliminar: tiene ventas registradas");
                }
            }
        };
        new TableViewHelper<Cliente>().addColumnsInOrderWithSize(tableView, columns, updateAction, deleteAction);

        filtrados = new FilteredList<>(clientes, c -> true);
        tableView.setItems(filtrados);
        txtFiltroDato.textProperty().addListener((obs, viejo, nuevo) -> {
            String t = nuevo == null ? "" : nuevo.toLowerCase();
            filtrados.setPredicate(c -> t.isBlank()
                    || c.getDniruc().contains(t)
                    || c.getNombres().toLowerCase().contains(t));
        });
        listar();
    }

    private void listar() {
        clientes.setAll(clienteService.findAll());
    }

    @FXML
    public void validarFormulario() {
        Cliente c = Cliente.builder()
                .dniruc(txtDniRuc.getText().trim())
                .nombres(txtNombres.getText().trim())
                .repLegal(txtRepLegal.getText().isBlank() ? "-" : txtRepLegal.getText().trim())
                .direccion(txtDireccion.getText().isBlank() ? "-" : txtDireccion.getText().trim())
                .tipoDocumento(cbxTipoDoc.getValue())
                .build();

        limpiarError();
        Set<ConstraintViolation<Cliente>> errores = validator.validate(c);
        if (!errores.isEmpty()) {
            Map<String, Control> campos = Map.of("dniruc", txtDniRuc, "nombres", txtNombres,
                    "tipoDocumento", cbxTipoDoc);
            errores.forEach(v -> {
                Control ctrl = campos.get(v.getPropertyPath().toString());
                if (ctrl != null) ttc.marcarError(ctrl, v.getMessage());
            });
            lbnMsg.setText(errores.iterator().next().getMessage());
            lbnMsg.setStyle("-fx-text-fill: red;");
            return;
        }
        if (editando) {
            clienteService.update(c.getDniruc(), c);
            mostrarToast("Cliente actualizado");
        } else {
            clienteService.save(c);
            mostrarToast("Cliente registrado");
        }
        clearForm();
        listar();
    }

    private void editForm(Cliente c) {
        txtDniRuc.setText(c.getDniruc());
        txtDniRuc.setDisable(true);          // la clave primaria no se edita
        txtNombres.setText(c.getNombres());
        txtRepLegal.setText(c.getRepLegal());
        txtDireccion.setText(c.getDireccion());
        cbxTipoDoc.setValue(c.getTipoDocumento());
        editando = true;
        limpiarError();
    }

    @FXML
    public void clearForm() {
        List.of(txtDniRuc, txtNombres, txtRepLegal, txtDireccion).forEach(TextField::clear);
        cbxTipoDoc.getSelectionModel().clearSelection();
        txtDniRuc.setDisable(false);
        editando = false;
        lbnMsg.setText("");
        limpiarError();
    }

    private void limpiarError() {
        List.of(txtDniRuc, txtNombres, cbxTipoDoc).forEach(ttc::limpiarCampo);
    }

    private void mostrarToast(String msg) {
        Stage stage = (Stage) miContenedor.getScene().getWindow();
        Toast.showToast(stage, msg, 2000, stage.getWidth() / 1.5, stage.getHeight() / 2);
    }
}
```

Esta pantalla reúne **todo** lo de S10 en una entidad nueva: validación por anotaciones (`@Pattern` del DNI/RUC), filtro en vivo con `FilteredList` y confirmación al eliminar. Compárala con `ProductoController`: ¿qué partes son idénticas?

**Producto del paso:** compila.

### 3.9 Crear la pantalla de venta

??? example "Código completo de `main_venta.fxml` (235 líneas): clic para desplegar"
    ```xml title="src/main/resources/view/main_venta.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.geometry.*?>
    <?import javafx.scene.control.*?>
    <?import javafx.scene.layout.*?>

    <AnchorPane fx:id="miContenedor" xmlns="http://javafx.com/javafx/17.0.12" xmlns:fx="http://javafx.com/fxml/1" fx:controller="pe.edu.upeu.sysventas.controller.VentaController">
       <children>
          <AnchorPane AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.topAnchor="5.0">
             <children>
                <GridPane layoutX="14.0" layoutY="14.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
                  <columnConstraints>
                    <ColumnConstraints hgrow="SOMETIMES" maxWidth="130.0" minWidth="10.0" prefWidth="130.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="94.0" minWidth="10.0" prefWidth="70.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="171.0" minWidth="10.0" prefWidth="115.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="220.0" minWidth="10.0" prefWidth="220.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="172.0" minWidth="10.0" prefWidth="172.0" />
                    <ColumnConstraints hgrow="SOMETIMES" maxWidth="116.0" minWidth="10.0" prefWidth="65.0" />
                  </columnConstraints>
                  <rowConstraints>
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                  </rowConstraints>
                   <children>
                      <Label text="DNI/Ruc de Cliente" />
                      <TextField fx:id="autocompCliente" GridPane.rowIndex="1" />
                      <Button fx:id="btnFormCliente" maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#buscarClienteCdni" text="Buscar" GridPane.columnIndex="1" GridPane.rowSpan="2147483647">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Button>
                      <Label text="DNI/RUC" GridPane.columnIndex="2">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="dniRuc" GridPane.columnIndex="2" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Nombre/ Razon Social" GridPane.columnIndex="3">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="razonSocial" GridPane.columnIndex="3" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Direccion" GridPane.columnIndex="4">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="txtDireccion" GridPane.columnIndex="4" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Button fx:id="btnRegCliente" maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#guardarCliente" text="Add" GridPane.columnIndex="5" GridPane.rowSpan="2147483647">
                         <GridPane.margin>
                            <Insets left="5.0" right="5.0" />
                         </GridPane.margin>
                      </Button>
                   </children>
                   <padding>
                      <Insets bottom="5.0" />
                   </padding>
                </GridPane>
             </children>
          </AnchorPane>
          <AnchorPane layoutX="14.0" layoutY="84.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
             <children>
                <GridPane layoutX="14.0" layoutY="14.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
                  <columnConstraints>
                    <ColumnConstraints hgrow="SOMETIMES" maxWidth="144.0" minWidth="10.0" prefWidth="144.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="174.0" minWidth="10.0" prefWidth="130.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="180.0" minWidth="10.0" prefWidth="106.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="167.0" minWidth="10.0" prefWidth="85.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="157.0" minWidth="10.0" prefWidth="86.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="103.0" minWidth="10.0" prefWidth="76.0" />
                      <ColumnConstraints hgrow="SOMETIMES" maxWidth="117.0" minWidth="10.0" prefWidth="102.0" />
                    <ColumnConstraints hgrow="SOMETIMES" maxWidth="95.0" minWidth="10.0" prefWidth="67.0" />
                  </columnConstraints>
                  <rowConstraints>
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                  </rowConstraints>
                   <children>
                      <Label text="Buscar Producto" />
                      <TextField fx:id="autocompProducto" GridPane.rowIndex="1" />
                      <Label text="Producto" GridPane.columnIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="nombreProducto" GridPane.columnIndex="1" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Código" GridPane.columnIndex="2">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="codigoPro" GridPane.columnIndex="2" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Stock" GridPane.columnIndex="3">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="stockPro" GridPane.columnIndex="3" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Cantidad" GridPane.columnIndex="4">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="cantidadPro" onKeyTyped="#calcularPT" GridPane.columnIndex="4" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="P. Unit" GridPane.columnIndex="5">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="punitPro" GridPane.columnIndex="5" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="P. Total" GridPane.columnIndex="6">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="preTPro" GridPane.columnIndex="6" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Button fx:id="btnRegCarrito" maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#registarPCarrito" text="Add" GridPane.columnIndex="7" GridPane.rowSpan="2147483647">
                         <GridPane.margin>
                            <Insets left="5.0" right="5.0" />
                         </GridPane.margin>
                      </Button>
                   </children>
                   <padding>
                      <Insets bottom="5.0" />
                   </padding>
                </GridPane>
             </children>
          </AnchorPane>
          <AnchorPane layoutX="14.0" layoutY="163.0" maxWidth="1.7976931348623157E308" prefHeight="200.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
             <children>
                <TableView fx:id="tableView" layoutX="14.0" layoutY="14.0" AnchorPane.bottomAnchor="5.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.topAnchor="5.0" />
             </children>
          </AnchorPane>
          <AnchorPane layoutX="14.0" layoutY="363.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
             <children>
                <GridPane layoutX="14.0" layoutY="14.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0">
                  <columnConstraints>
                    <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                      <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                      <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                      <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                    <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                  </columnConstraints>
                  <rowConstraints>
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                  </rowConstraints>
                   <children>
                      <Label text="Base. Imponible">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="txtBaseImp" GridPane.rowIndex="1" />
                      <Label text="IGV" GridPane.columnIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="txtIgv" GridPane.columnIndex="1" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Descuento" GridPane.columnIndex="2">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="txtDescuento" GridPane.columnIndex="2" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Label text="Importe Total S/." GridPane.columnIndex="3">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </Label>
                      <TextField fx:id="txtImporteT" GridPane.columnIndex="3" GridPane.rowIndex="1">
                         <GridPane.margin>
                            <Insets left="5.0" />
                         </GridPane.margin>
                      </TextField>
                      <Button fx:id="btnRegVenta" maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#registrarVenta" text="Registrar Venta" GridPane.columnIndex="4" GridPane.rowSpan="2147483647">
                         <GridPane.margin>
                            <Insets left="5.0" right="5.0" />
                         </GridPane.margin>
                      </Button>
                   </children>
                   <padding>
                      <Insets bottom="5.0" />
                   </padding>
                </GridPane>
             </children>
          </AnchorPane>
       </children>
    </AnchorPane>
    ```

Zonas de la vista: **cliente** (arriba: buscar por DNI/RUC o nombre, botón *Add* para registrarlo), **producto** (autocompletar, cantidad, precio total, botón para agregar al carrito), **carrito** (tabla) y **totales** (base imponible, IGV, importe total y botón *Registrar venta*).

```java title="src/main/java/pe/edu/upeu/sysventas/controller/VentaController.java"
package pe.edu.upeu.sysventas.controller;


import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.components.*;
import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
import pe.edu.upeu.sysventas.dto.PersonaDto;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.dto.TotalesVenta;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.exception.ModelNotFoundException;
import pe.edu.upeu.sysventas.model.Cliente;
import pe.edu.upeu.sysventas.model.VentCarrito;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.model.VentaDetalle;
import pe.edu.upeu.sysventas.service.*;
import pe.edu.upeu.sysventas.utils.ConsultaDNI;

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
        Toast.showToast(StageManager.getPrimaryStage(), "Venta " + venta.getSerie() + "-" + venta.getNumDoc()
                + " registrada", 2500, StageManager.getPrimaryStage().getWidth() / 2, 50);
    }
}
```

Lee el controlador siguiendo el flujo del cajero:

1. `autoCompletarCliente()` / `buscarClienteCdni()` / `guardarCliente()`: identificar al cliente (existe → se usa; no existe → consulta DNI → *Add*).
2. `autocompProducto.setOnKeyReleased(...)` en `initialize()`: al elegir un producto se llenan precio, stock y tipo.
3. `calcularPT()` y `registarPCarrito()`: subtotal con `TotalesVenta.subtotal` y alta en el carrito.
4. `listar()`: muestra el carrito y recalcula totales con `TotalesVenta.desdeSubtotales`.
5. `registrarVenta()`: arma la cabecera (serie `B001` boleta o `F001` factura según el largo del documento) y el detalle, y llama al servicio. Si falla, `Alert` y **nada** cambió; si funciona, vacía el carrito y refresca el autocompletado (el stock cambió).

**Producto del paso:** compila.

### 3.10 Registrar todo en el contenedor y el menú; probar

```java title="src/main/java/pe/edu/upeu/sysventas/config/AppContext.java"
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

        registrar(ConsultaDNI.class, new ConsultaDNI());
        DataSource ds = DatabaseConfig.getDataSource();
        registrar(IClienteService.class, new ClienteServiceImp( getBean(ClienteRepository.class)));
        registrar(IVentaCarritoService.class, new VentaCarritoServiceImp(getBean(VentCarritoRepository.class)));
        registrar(IVentaDetalleService.class, new VentaDetalleServiceImp(getBean(VentaDetalleRepository.class)));
        registrar(IVentaService.class, new VentaServiceImp(getBean(VentaRepository.class),
                getBean(VentaDetalleRepository.class), getBean(ProductoRepository.class), ds));
    }

    // CAPA 3 — CONTROLADORES JavaFX
    // Cada controlador recibe los servicios que necesita por constructor.
    // El FXMLLoader los busca aquí a través de setControllerFactory().
    private void registrarControladores() {
        registrar(MainguiController.class, new MainguiController());
        registrar(ProductoController.class,
                new ProductoController(
                        getBean(IMarcaService.class),
                        getBean(ICategoriaService.class),
                        getBean(IProductoService.class),
                        getBean(IUnidadMedidaService.class)));

        registrar(VentaController.class,
                new VentaController(
                        getBean(IProductoService.class),
                        getBean(IClienteService.class),
                        getBean(IVentaCarritoService.class),
                        getBean(IUsuarioService.class),
                        getBean(IVentaService.class),
                        getBean(IVentaDetalleService.class),
                        getBean(ConsultaDNI.class)  ));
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

- [ ] Agrega el menú **Venta** a `maingui.fxml` (después del menú Archivo):

```xml
<Menu text="Venta">
  <items>
    <MenuItem fx:id="menuItem3" text="Clientes" />
    <MenuItem fx:id="menuItem4" text="Registrar venta" />
  </items>
</Menu>
```

??? example "Código completo de `MainguiController.java` (65 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/controller/MainguiController.java"
    package pe.edu.upeu.sysventas.controller;

    import javafx.application.Platform;
    import javafx.event.ActionEvent;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Parent;
    import javafx.scene.control.*;
    import javafx.scene.layout.BorderPane;
    import pe.edu.upeu.sysventas.config.AppContext;

    import java.io.IOException;
    import java.util.Map;

    /** Ventana principal: un menú que abre cada pantalla (FXML) en una pestaña. */
    public class MainguiController {

        @FXML private BorderPane bp;
        @FXML private MenuItem menuItem1, menuItem2, menuItem3, menuItem4;
        @FXML private TabPane tabPane;

        // Configuración del menú: id del MenuItem -> {fxml, título, tipo}
        // tipo "T" = abrir en pestaña · "C" = cerrar la aplicación
        private final Map<String, String[]> menuConfig = Map.of(
                "menuItem1", new String[]{"/view/main_producto.fxml", "Adm. Producto", "T"},
                "menuItem3", new String[]{"/view/main_cliente.fxml", "Clientes", "T"},
                "menuItem4", new String[]{"/view/main_venta.fxml", "Registrar Venta", "T"},
                "menuItem2", new String[]{"", "Salir", "C"}
        );

        @FXML
        public void initialize() {
            menuItem1.setOnAction(this::manejarMenu);   // referencia a método como EventHandler
            menuItem2.setOnAction(this::manejarMenu);
            menuItem3.setOnAction(this::manejarMenu);
            menuItem4.setOnAction(this::manejarMenu);
        }

        private void manejarMenu(ActionEvent e) {
            String id = ((MenuItem) e.getSource()).getId();
            String[] item = menuConfig.get(id);
            if (item == null) return;
            if (item[2].equals("C")) {
                Platform.exit();
            } else {
                abrirTabPaneFXML(item[0], item[1]);
            }
        }

        private void abrirTabPaneFXML(String fxmlPath, String titulo) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                loader.setControllerFactory(AppContext.getInstance()::getBean);   // ¡aquí entra la DI!
                Parent root = loader.load();

                ScrollPane scroll = new ScrollPane(root);
                scroll.setFitToWidth(true);
                scroll.setFitToHeight(true);
                tabPane.getTabs().clear();
                tabPane.getTabs().add(new Tab(titulo, scroll));
            } catch (IOException ex) {
                throw new RuntimeException("No se pudo abrir " + fxmlPath, ex);
            }
        }
    }
    ```

- [ ] Actualiza `SysVentas` (sesión temporal y ventana principal para los *toast*):

```java title="src/main/java/pe/edu/upeu/sysventas/SysVentas.java" hl_lines="17-21 30"
package pe.edu.upeu.sysventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.components.StageManager;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.config.DatabaseConfig;
import pe.edu.upeu.sysventas.dto.SessionManager;

import java.io.IOException;

public class SysVentas extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // S11 · TEMPORAL: aún no hay login (llega en S13). Simulamos que inició sesión
        // el usuario "admin" (id 1) para poder asociarlo a la venta.
        SessionManager.getInstance().setUserId(1L);
        SessionManager.getInstance().setUserName("admin");
        SessionManager.getInstance().setUserPerfil("Root");

        AppContext context = AppContext.getInstance();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
        loader.setControllerFactory(context::getBean);
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("MiMarket · SysVentas");
        stage.setScene(scene);
        StageManager.setPrimaryStage(stage);   // los Toast de la venta usan la ventana principal
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.shutdown();
    }
}
```

!!! warning "Si tu base de datos es de S9"
    El script ya incluía las tablas de venta y la columna `venta.estado`. Si modificaste el script, cierra la app y borra la carpeta `data` para recrearla.

- [ ] Ejecuta `App` y prueba el flujo completo:
    1. *Venta → Clientes*: registra `12345678` con nombre de prueba. Intenta `1234` → error "El DNI tiene 8 dígitos y el RUC 11".
    2. *Venta → Registrar venta*: en cliente escribe `Clie` y elige *Clientes varios*.
    3. Producto: escribe `Lec`, elige *Leche Gloria 1 L*, cantidad `2` → P. Total `9.00` → agregar. Repite con *Arroz Costeño 1 kg*, cantidad `3` (`12.60`).
    4. Totales: **Base 18.31 · IGV 3.29 · Total 21.60**.
    5. *Registrar venta* → *toast* "Venta B001-00000001 registrada"; el carrito queda vacío.
    6. *Archivo → Producto*: Leche bajó de 24 a **22**, Arroz de 50 a **47**.
    7. Agrega al carrito 999 unidades de Coca-Cola y registra → `Alert` "Stock insuficiente de Coca-Cola 500 ml". Revisa Producto: **ningún stock cambió** y no se creó la venta. ✅ Transacción.

**Producto del paso:** las siete pruebas se comportan como se describe.

**Evidencia de aprendizaje:** flujo cabecera–detalle con cálculos exactos, validaciones, estado y consistencia transaccional (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Bean no encontrado: ...VentaController` | No lo registraste en `AppContext`. | Revisa `registrarControladores()`. |
| `Column "ESTADO" not found` | Tu base de datos es anterior al script actual. | Cierra la app, borra `data` y reinicia. |
| `NullPointerException` en `registarPCarrito` (`idUsuario`) | No hay sesión. | `SessionManager.getInstance().setUserId(1L)` en `SysVentas`. |
| Los totales muestran `21.599999999999998` | Sumaste con `double`. | Usa `TotalesVenta.desdeSubtotales(...)`. |
| La venta se guardó pero el stock no bajó | Los repositorios usaron conexiones distintas. | Usa `saveWith(conn, ...)` y `descontarStock(conn, ...)` con la **misma** `conn`. |
| La consulta de DNI siempre dice "no se encuentra" | Sin internet o el sitio cambió. | Es esperado: registra al cliente en *Venta → Clientes*. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Muestra en la pantalla de venta un `Label` con el número de ítems del carrito y la cantidad total de unidades.

    ??? success "Solución"
        En `listar()`: `lblItems.setText(lista.size() + " ítems · " + lista.stream().mapToDouble(VentCarrito::getCantidad).sum() + " unidades");`

=== "🥈 Intermedio"
    El número de comprobante se calcula como `findAll().size() + 1`. Explica por qué puede repetirse (pista: ventas anuladas, dos cajas) y propone una solución por **serie**.

    ??? tip "Pista"
        Consulta `SELECT MAX(CAST(num_doc AS INT)) FROM venta WHERE serie = ?` dentro de la **misma transacción** de la venta, o usa una tabla `correlativo(serie, ultimo)` actualizada con `UPDATE ... SET ultimo = ultimo + 1`.

=== "🥇 Avanzado"
    Agrega a la pantalla de venta un botón **Anular** que pida el id de una venta y llame a `anularVenta`. Comprueba que el stock vuelve, que el estado queda ANULADA y que anular dos veces muestra un error.

    ??? success "Discusión"
        `anularVenta` valida con `EstadoVenta.puedeAnularse()` antes de tocar nada, cambia el estado y repone el stock de cada línea en una transacción. La segunda anulación lanza `IllegalStateException("La venta ya está Anulada")`: el `enum` encapsula la regla de transición de estados.

### ✅ Autoevaluación

??? question "1. ¿Por qué `TotalesVenta` usa `BigDecimal.valueOf(double)` y no `new BigDecimal(double)`?"
    `valueOf` usa la representación decimal del número ("4.5"); el constructor usa el valor binario exacto del `double`, que arrastra el error de representación.

??? question "2. ¿Qué garantiza `AND stock >= ?` en el `UPDATE`?"
    Que la base de datos no descuente si no alcanza: devuelve 0 filas y el servicio hace `rollback`.

??? question "3. ¿Por qué el servicio de venta recibe un `DataSource`?"
    Para abrir una conexión propia, iniciar la transacción y pasarla a todos los repositorios con `saveWith`.

??? question "4. ¿Qué diferencia hay entre el carrito y la venta?"
    El carrito es un estado intermedio editable; la venta es el documento confirmado, creado en una transacción.

??? question "5. Menciona dos principios de la Ley 29733 aplicados en `ConsultaDNI`."
    Finalidad/consentimiento y minimización (además de no registrar el DNI en los logs).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Implementa en tu proyecto un flujo cabecera–detalle de tu dominio (pedido, matrícula, préstamo, reserva...).
2. Calcula los importes con `BigDecimal` y encapsula el cálculo en un `record`.
3. Guarda cabecera, detalle y efecto secundario (stock, cupos, disponibilidad) en **una** transacción.
4. Modela el estado del documento con un `enum` y una regla de transición.
5. Documenta qué datos personales manejas y cómo aplicas la Ley 29733.

### 4.2 Propósito

Cumplir el criterio de la unidad: *desarrolla un flujo de negocio mediante cabecera y detalle, incorporando cálculos, validaciones, actualización de estado y consistencia*.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S11_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
Describe una falla que tu transacción evita. ¿Qué habría quedado mal en la base de datos sin ella?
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
- El flujo cabecera–detalle funciona de punta a punta en la interfaz.
- Los importes usan `BigDecimal` y la operación es transaccional (se evidencia un caso de *rollback*).
- El documento tiene un estado modelado con `enum`.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Provoca en vivo un *rollback* y muestra que nada cambió.
2. ¿Dónde se calcula el IGV y por qué ahí?
3. ¿Qué pasaría si `descontarStock` abriera su propia conexión?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Flujo de negocio cabecera y detalle | 30 | Flujo completo en la GUI, de punta a punta. | Flujo completo con pasos manuales. | Solo cabecera o solo detalle. | Sin flujo. | |
| 2. Cálculos y validaciones | 25 | `BigDecimal` encapsulado, IGV correcto, validaciones por campo. | `BigDecimal` sin encapsular. | `double`. | Cálculos incorrectos. | |
| 3. Actualización de estado y consistencia | 30 | Transacción con *rollback* demostrado y estado con `enum`. | Transacción sin demostración. | Operaciones independientes. | Datos inconsistentes. | |
| 4. Datos personales (Ley 29733)* | 15 | Principios aplicados y documentados. | Documentados sin aplicar. | Mención superficial. | No aborda. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Investiga los **niveles de aislamiento** de transacciones (`READ_COMMITTED`, `SERIALIZABLE`) y qué problema resuelve cada uno cuando dos cajas venden el último producto al mismo tiempo.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** el patrón cabecera–detalle organiza documentos de negocio; `BigDecimal` da exactitud al dinero; una transacción con conexión compartida garantiza *todo o nada*; el `enum` controla los estados; y los datos personales se tratan con finalidad y minimización.

**Dinámica participativa:** "¿Commit o rollback?": el docente narra escenarios de venta y la clase decide.

**Metacognición:** ¿qué parte del flujo te costó conectar y cómo la depuraste?

**Proyección:** **S12** es la evaluación de la Unidad II: sustentarás tu aplicación de escritorio por capas. Prepara la demostración de una venta exitosa y una rechazada.

## Bibliografía

- Oracle. (2024). *BigDecimal (Java SE 21 API)*. https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html
- Oracle. (2024). *Using Transactions (The Java Tutorials)*. https://docs.oracle.com/javase/tutorial/jdbc/basics/transactions.html
- Congreso de la República del Perú. (2011). *Ley N.° 29733, Ley de Protección de Datos Personales*.
- SUNAT. (2024). *Comprobantes de pago: boleta y factura*. https://www.sunat.gob.pe/
- Fowler, M. (2002). *Patterns of enterprise application architecture*. Addison-Wesley. (Unit of Work).
