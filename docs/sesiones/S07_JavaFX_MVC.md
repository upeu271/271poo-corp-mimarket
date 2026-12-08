# S7 - Interfaces gráficas con JavaFX y patrón MVC

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Todo lo que hagáis, hacedlo de corazón, como para el Señor» (Colosenses 3:23, RVR1960).

[🧩 Abrir la explicación interactiva de S7](../interactivo/s07/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Doña Rosa no va a usar un menú de consola con números. Necesita **ventanas**, **formularios** y **tablas**. Hoy nace `SysVentas`, la aplicación de escritorio que construiremos hasta el final del curso. La buena noticia: **el modelo, los repositorios y los servicios de la Unidad I se copian tal cual**. Solo cambia la capa de presentación: el `Scanner` se reemplaza por una vista FXML y un controlador.

### 1.2 Índice

1. JavaFX: `Application`, `Stage`, `Scene` y nodos; ciclo de vida.
2. FXML y Scene Builder; `fx:id`, `onAction` y `@FXML`.
3. El patrón **MVC**: Modelo, Vista, Controlador.
4. Controles: `TextField`, `ComboBox`, `TableView`, `Button`, `Label`, `Alert`.
5. Eventos y *listeners*; `ObservableList`.
6. Módulos de Java (`module-info.java`): `requires`, `opens`, `exports`.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Construir** una ventana JavaFX con FXML que liste y registre productos usando las capas de la Unidad I.
- **Explicar** la responsabilidad de cada parte del patrón MVC en tu código.

### 1.4 Producto de sesión

Proyecto `SysVentas` (JavaFX 21 + Maven + Lombok) con la pantalla **Gestionar Productos**: formulario con combos (tipo, categoría, marca, unidad), tabla de productos, y botones Guardar, Cancelar y Eliminar, funcionando con datos **en memoria**.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Instala Scene Builder y recorre la explicación interactiva (ciclo de vida de JavaFX). | Explicación interactiva de S7. |
| Clase presencial | Migración guiada de consola a GUI, capa por capa. | Pasos 3.1 a 3.8 de esta guía. |
| Evaluación formativa | Demostración: registrar, editar y eliminar un producto en la ventana. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el sistema que nadie quería usar

Un minimarket contrató un sistema "muy completo" pero con pantallas confusas: el cajero tardaba 40 segundos en registrar un producto y terminó volviendo al cuaderno. Una interfaz no es decoración: es la parte del sistema que el usuario **sí** ve.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En `MiMarketConsola`, ¿qué clase conversaba con el usuario? ¿Cuáles nunca imprimían nada?

**Comprensión**

1. Si las capas estaban bien separadas, ¿qué clases deberían cambiar para pasar de consola a ventana?
2. ¿Qué controles usarías para elegir la categoría de un producto? ¿Por qué no un `TextField`?

### 1.7 Ubicación en el curso

- Unidad: U2 - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.
- Avance del producto en esta sesión: primera pantalla gráfica (CRUD de productos en memoria).

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S7 · JavaFX y MVC<br/>(pantalla Producto en memoria)"] --> B["S8 · Capas, DI y componentes<br/>(AppContext, menú, TableViewHelper)"]
    B --> C["S9 · JDBC<br/>(H2 + HikariCP, CRUD persistente)"]
    C --> D["S10 · Validación y búsqueda<br/>(Jakarta Validation, autocompletar)"]
    D --> E["S11 · Cabecera–detalle<br/>(la venta)"]
    E --> F["S12 · Evaluación U2"]
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. MVC sobre las capas de la Unidad I**

```mermaid
flowchart LR
    subgraph Vista
      V["main_producto.fxml<br/>(TextField, ComboBox, TableView)"]
    end
    subgraph Controlador
      C["ProductoController<br/>@FXML · initialize() · eventos"]
    end
    subgraph Modelo
      S["service/*Service"] --> R["repository/*Repository"] --> M["model/Producto..."]
    end
    V -- "onAction=#validarFormulario" --> C
    C -- "tableView.setItems(...)" --> V
    C --> S
```

- **Modelo**: datos y reglas (lo que ya tenías: `model`, `repository`, `service`).
- **Vista**: cómo se ve; un archivo **FXML** (XML) que diseñas con Scene Builder. No contiene lógica.
- **Controlador**: une ambos. Recibe eventos de la vista, llama a los servicios y actualiza la vista.

### 2.2 Ciclo de vida de JavaFX

```mermaid
sequenceDiagram
    participant M as App.main()
    participant L as Application.launch
    participant S as SysVentas
    participant F as FXMLLoader
    participant C as ProductoController
    M->>L: launch(SysVentas.class)
    L->>S: start(Stage)
    S->>F: load("/view/main_producto.fxml")
    F->>C: new ProductoController()
    F->>C: inyecta campos @FXML (fx:id)
    F->>C: initialize()
    S->>S: stage.setScene(...) · show()
```

`Stage` = la ventana; `Scene` = su contenido; los **nodos** (`VBox`, `TableView`, `Button`...) forman un árbol.

!!! info "¿Por qué una clase `App` aparte?"
    Si la clase con `main` extiende `Application`, Java exige que JavaFX esté en el *module path* al arrancar y en algunos entornos falla con *"JavaFX runtime components are missing"*. Un `main` en una clase que **no** extiende `Application` y que llama a `Application.launch(SysVentas.class)` evita ese problema.

### 2.3 FXML: `fx:id`, `onAction` y `@FXML`

| En el FXML | En el controlador |
|---|---|
| `fx:controller="pe.edu.upeu.sysventas.controller.ProductoController"` | La clase que se instancia. |
| `<TextField fx:id="txtStock"/>` | `@FXML private TextField txtStock;` (mismo nombre) |
| `<Button onAction="#clearForm"/>` | `@FXML public void clearForm() {...}` |

### 2.4 `TableView` y `ObservableList`

Una `TableView<Producto>` muestra una `ObservableList<Producto>`: cuando cambias la lista (`setAll`, `add`, `remove`), **la tabla se actualiza sola** (patrón Observer). Cada `TableColumn` dice qué mostrar con una *cell value factory*; `PropertyValueFactory<>("pu")` llama a `getPu()` por reflexión.

### 2.5 Módulos de Java

`module-info.java` declara qué necesita y qué expone tu aplicación:

- `requires javafx.controls;` → uso ese módulo.
- `opens paquete to javafx.fxml;` → permito que FXMLLoader entre **por reflexión** a mis controladores (para los campos privados `@FXML`).
- `opens model to javafx.base;` → permito que `PropertyValueFactory` lea los getters.
- `exports pe.edu.upeu.sysventas;` → el paquete con la clase `Application` es visible para JavaFX.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** crear `SysVentas`, reutilizar las capas de la Unidad I y construir la pantalla de productos (Producto de la sesión en 1.4).

**Propósito de la actividad:** comprobar que una arquitectura por capas permite cambiar la presentación sin reescribir el negocio.

**Orientaciones metodológicas:** ejecuta la aplicación al final de cada paso que lo indique; un error de FXML es más fácil de encontrar cuando acabas de tocar una sola cosa.

**Actividades para realizar:**

- **3.1** Crear el proyecto JavaFX y su `pom.xml`.
- **3.2** Declarar el módulo (`module-info.java`).
- **3.3** Copiar el modelo y las capas de la Unidad I.
- **3.4** Agregar `ComboBoxOption` y los métodos para combos.
- **3.5** Copiar los recursos (CSS e imágenes).
- **3.6** Diseñar la vista `main_producto.fxml`.
- **3.7** Programar el controlador `ProductoController`.
- **3.8** Crear las clases de arranque y ejecutar.

### 3.1 Crear el proyecto JavaFX y su `pom.xml`

- [ ] Crea la rama `s07-javafx`.
- [ ] En IntelliJ: *File → New → Project → JavaFX*, **Build system: Maven**, JDK 21. Name: `SysVentas`, Group: `pe.edu.upeu`, Artifact: `SysVentas`. En la siguiente pantalla **no** marques librerías adicionales.
- [ ] Borra las clases y el FXML de ejemplo que genera el asistente (`HelloApplication`, `HelloController`, `hello-view.fxml`).
- [ ] Reemplaza el `pom.xml`:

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
        <!-- En S9 se agregan aquí: H2, HikariCP y logging -->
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

**Producto del paso:** *Maven → Reload project* sin errores.

### 3.2 Declarar el módulo (`module-info.java`)

- [ ] Reemplaza `src/main/java/module-info.java`:

```java title="src/main/java/module-info.java"
module pe.edu.upeu.sysventas {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // PropertyValueFactory (TableView) lee los getters del modelo por reflexión
    opens pe.edu.upeu.sysventas.model to javafx.base;

    exports pe.edu.upeu.sysventas;
}
```

**Producto del paso:** compila (aunque todavía no haya clases en esos paquetes, IntelliJ puede marcarlos en rojo hasta el paso 3.3).

### 3.3 Copiar el modelo y las capas de la Unidad I

- [ ] Copia de `MiMarketConsola/src/main/java/pe/edu/upeu/sysventas/` a `SysVentas/src/main/java/pe/edu/upeu/sysventas/` estas carpetas **sin cambios**: `enums`, `exception`, `model`, `repository`, `service`.
- [ ] **No** copies `consola` ni `repaso`: eran la presentación de la Unidad I.

```text
SysVentas/src/main/java/pe/edu/upeu/sysventas/
├── enums/        (copiado)
├── exception/    (copiado)
├── model/        (copiado)
├── repository/   (copiado)
└── service/      (copiado; en 3.4 se le agregan métodos)
```

**Producto del paso:** compila. Reutilizaste ~40 clases sin tocarlas.

### 3.4 Agregar `ComboBoxOption` y los métodos para combos

Un `ComboBox` muestra texto pero necesitamos recordar el **id**. `ComboBoxOption` guarda ambos: `key` (id) y `value` (texto); su `toString()` decide lo que se ve.

```java title="src/main/java/pe/edu/upeu/sysventas/dto/ComboBoxOption.java"
package pe.edu.upeu.sysventas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ComboBoxOption {
    String key;
    String value;

    @Override
    public String toString() {
        return value;
    }
}
```

- [ ] Agrega a cada servicio el método que convierte su lista en opciones de combo:

```java title="src/main/java/pe/edu/upeu/sysventas/service/ICategoriaService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.model.Categoria;

import java.util.List;

public interface ICategoriaService extends ICrudGenericoService<Categoria, Long>{
    List<ComboBoxOption> lisCategoria();
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/CategoriaServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.repository.CategoriaRepository;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.service.ICategoriaService;

import java.util.ArrayList;
import java.util.List;

public class CategoriaServiceImp extends CrudGenericoServiceImp<Categoria, Long> implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImp(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    protected ICrudGenericoRepository<Categoria, Long> getRepo() {
        return categoriaRepository;
    }

    @Override
    public List<ComboBoxOption> lisCategoria() {

        List<ComboBoxOption> listar=new ArrayList<>();
        for (Categoria cat:categoriaRepository.findAll()){
            ComboBoxOption cb=new ComboBoxOption();
            cb.setKey(String.valueOf(cat.getIdCategoria()));
            cb.setValue(cat.getNombre());
            listar.add(cb);
        }
        return listar;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/IProductoService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.model.Producto;

import java.util.List;

public interface IProductoService extends ICrudGenericoService<Producto, Long> {
    List<ComboBoxOption> listarTipoProducto();
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/ProductoServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.service.IProductoService;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ProductoServiceImp extends CrudGenericoServiceImp<Producto, Long> implements IProductoService {
    private final ProductoRepository productoRepository;

    @Override
    protected ICrudGenericoRepository<Producto, Long> getRepo() {
        return productoRepository;
    }

    /** Convierte el enum TipoProducto en opciones para un ComboBox. */
    @Override
    public List<ComboBoxOption> listarTipoProducto() {
        List<ComboBoxOption> listar = new ArrayList<>();
        for (TipoProducto tp : TipoProducto.values()) {
            listar.add(new ComboBoxOption(tp.name(), tp.getDescripcion()));
        }
        return listar;
    }
}
```

Marca y unidad de medida siguen el mismo molde (`listarCombobox()`):

??? example "Código completo de `IMarcaService.java` (10 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IMarcaService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.dto.ComboBoxOption;
    import pe.edu.upeu.sysventas.model.Marca;

    import java.util.List;

    public interface IMarcaService extends ICrudGenericoService<Marca, Long>{
        List<ComboBoxOption> listarCombobox();
    }
    ```

??? example "Código completo de `MarcaServiceImp.java` (34 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/MarcaServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import lombok.RequiredArgsConstructor;
    import pe.edu.upeu.sysventas.dto.ComboBoxOption;
    import pe.edu.upeu.sysventas.model.Marca;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.MarcaRepository;
    import pe.edu.upeu.sysventas.service.IMarcaService;

    import java.util.ArrayList;
    import java.util.List;

    @RequiredArgsConstructor
    public class MarcaServiceImp extends CrudGenericoServiceImp<Marca, Long> implements IMarcaService {
        private final MarcaRepository marcaRepository;

        @Override
        protected ICrudGenericoRepository<Marca, Long> getRepo() {
            return marcaRepository;
        }

        @Override
        public List<ComboBoxOption> listarCombobox() {

            List<ComboBoxOption> listar = new ArrayList<>();
            for (Marca m : marcaRepository.findAll()) {
                ComboBoxOption cb = new ComboBoxOption();
                cb.setKey(String.valueOf(m.getIdMarca()));
                cb.setValue(m.getNombre());
                listar.add(cb);
            }
            return listar;
        }
    }
    ```

??? example "Código completo de `IUnidadMedidaService.java` (10 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IUnidadMedidaService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.dto.ComboBoxOption;
    import pe.edu.upeu.sysventas.model.UnidMedida;

    import java.util.List;

    public interface IUnidadMedidaService extends ICrudGenericoService<UnidMedida, Long>{
        List<ComboBoxOption> listarCombobox();
    }
    ```

??? example "Código completo de `UnidadMedidaServiceImp.java` (35 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/UnidadMedidaServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import lombok.RequiredArgsConstructor;
    import pe.edu.upeu.sysventas.dto.ComboBoxOption;
    import pe.edu.upeu.sysventas.model.Marca;
    import pe.edu.upeu.sysventas.model.UnidMedida;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.UnidadMedidaRepository;
    import pe.edu.upeu.sysventas.service.IUnidadMedidaService;

    import java.util.ArrayList;
    import java.util.List;

    @RequiredArgsConstructor
    public class UnidadMedidaServiceImp extends CrudGenericoServiceImp<UnidMedida, Long> implements IUnidadMedidaService {
        private final UnidadMedidaRepository unidadMedidaRepository;
        @Override
        protected ICrudGenericoRepository<UnidMedida, Long> getRepo() {
            return unidadMedidaRepository;
        }

        @Override
        public List<ComboBoxOption> listarCombobox() {

            List<ComboBoxOption> listar = new ArrayList<>();
            for (UnidMedida m : unidadMedidaRepository.findAll()) {
                ComboBoxOption cb = new ComboBoxOption();
                cb.setKey(String.valueOf(m.getIdUnidad()));
                cb.setValue(m.getNombreMedida());
                listar.add(cb);
            }
            return listar;
        }

    }
    ```

**Producto del paso:** compila.

### 3.5 Copiar los recursos (CSS e imágenes)

- [ ] Descarga [sysventas-recursos.zip](../recursos/sysventas-recursos.zip) y copia sus carpetas `img` y `css` a `src/main/resources/`. (La carpeta `i18n` la usarás en S13.)
- [ ] El archivo `css/style.css` define las clases de botones (`btn`, `btn-primary`...) que usarán las vistas:

??? example "Código completo de `style.css` (80 líneas): clic para desplegar"
    ```css title="src/main/resources/css/style.css"
    /* =========================
       BOTON BASE (btn)
       ========================= */

    .btn {
        -fx-font-size: 14px;
        -fx-font-weight: bold;
        -fx-padding: 8 16 8 16;
        -fx-border-radius: 4;
        -fx-background-radius: 4;
        -fx-cursor: hand;
    }

    /* =========================
       PRIMARY
       ========================= */

    .btn-primary {
        -fx-background-color: #0d6efd;
        -fx-text-fill: white;
    }

    .btn-primary:hover {
        -fx-background-color: #0b5ed7;
    }

    .btn-primary:pressed {
        -fx-background-color: #0a58ca;
    }

    /* =========================
       SUCCESS
       ========================= */

    .btn-success {
        -fx-background-color: #198754;
        -fx-text-fill: white;
    }

    .btn-success:hover {
        -fx-background-color: #157347;
    }

    .btn-success:pressed {
        -fx-background-color: #146c43;
    }

    /* =========================
       DANGER
       ========================= */

    .btn-danger {
        -fx-background-color: #dc3545;
        -fx-text-fill: white;
    }

    .btn-danger:hover {
        -fx-background-color: #bb2d3b;
    }

    .btn-danger:pressed {
        -fx-background-color: #b02a37;
    }

    /* =========================
       WARNING
       ========================= */

    .btn-warning {
        -fx-background-color: #ffc107;
        -fx-text-fill: black;
    }

    .btn-warning:hover {
        -fx-background-color: #ffca2c;
    }

    .btn-warning:pressed {
        -fx-background-color: #ffcd39;
    }
    ```

**Producto del paso:** `src/main/resources/img/` y `src/main/resources/css/style.css` existen.

### 3.6 Diseñar la vista `main_producto.fxml`

- [ ] Crea `src/main/resources/view/main_producto.fxml`. Puedes pegar el código o dibujarlo en Scene Builder (clic derecho en el archivo → *Open in SceneBuilder*) respetando los `fx:id`:

??? example "Código completo de `main_producto.fxml` (93 líneas): clic para desplegar"
    ```xml title="src/main/resources/view/main_producto.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.geometry.*?>
    <?import javafx.scene.control.*?>
    <?import javafx.scene.layout.*?>
    <?import javafx.scene.text.*?>

    <AnchorPane fx:id="miContenedor" xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1" fx:controller="pe.edu.upeu.sysventas.controller.ProductoController">
       <children>
          <VBox layoutX="14.0" layoutY="14.0" AnchorPane.bottomAnchor="5.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.topAnchor="5.0">
             <children>
                <AnchorPane>
                   <children>
                      <Label layoutX="14.0" layoutY="14.0" text="Gestionar Productos">
                         <font>
                            <Font name="System Bold" size="20.0" />
                         </font>
                      </Label>
                   </children>
                   <VBox.margin>
                      <Insets />
                   </VBox.margin>
                   <padding>
                      <Insets bottom="5.0" />
                   </padding>
                </AnchorPane>
                <HBox maxHeight="1.7976931348623157E308">
                   <children>
                      <AnchorPane>
                         <children>
                            <GridPane layoutY="5.0" vgap="4.0">
                              <columnConstraints>
                                <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                                  <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                                  <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                                <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                              </columnConstraints>
                              <rowConstraints>
                                <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                                  <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                              </rowConstraints>
                               <children>
                                  <Label alignment="CENTER" maxWidth="1.7976931348623157E308" prefHeight="17.0" prefWidth="385.0" text="Formulario de Registro" GridPane.columnSpan="2147483647" />
                                  <Label text="Tipo Producto" GridPane.rowIndex="1" />
                                  <ComboBox fx:id="cbxTipoProducto" prefWidth="150.0" GridPane.columnIndex="1" GridPane.rowIndex="1" />
                                  <Label text="Nombre Producto" GridPane.rowIndex="2" />
                                  <TextField fx:id="txtNombreProducto" GridPane.columnIndex="1" GridPane.columnSpan="3" GridPane.rowIndex="2" />
                                  <Label text="P. Unit" GridPane.rowIndex="3" />
                                  <Label text="Utilidad" GridPane.rowIndex="4" />
                                  <Label text="Stock" GridPane.rowIndex="5" />
                                  <TextField fx:id="txtPUnit" GridPane.columnIndex="1" GridPane.rowIndex="3" />
                                  <Label text="P. Unit Old" GridPane.columnIndex="2" GridPane.rowIndex="3" />
                                  <TextField fx:id="txtPUnitOld" GridPane.columnIndex="3" GridPane.rowIndex="3" />
                                  <TextField fx:id="txtUtilidad" GridPane.columnIndex="1" GridPane.rowIndex="4" />
                                  <TextField fx:id="txtStock" GridPane.columnIndex="1" GridPane.rowIndex="5" />
                                  <Label text="Stock Old" GridPane.columnIndex="2" GridPane.rowIndex="5" />
                                  <TextField fx:id="txtStockOld" GridPane.columnIndex="3" GridPane.rowIndex="5" />
                                  <Label text="Categoria" GridPane.rowIndex="6" />
                                  <Label text="Marca" GridPane.rowIndex="7" />
                                  <Label text="Unidad Medida" GridPane.rowIndex="8" />
                                  <ComboBox fx:id="cbxCategoria" maxWidth="1.7976931348623157E308" prefWidth="150.0" GridPane.columnIndex="1" GridPane.columnSpan="3" GridPane.rowIndex="6" />
                                  <ComboBox fx:id="cbxMarca" maxWidth="1.7976931348623157E308" prefWidth="150.0" GridPane.columnIndex="1" GridPane.columnSpan="3" GridPane.rowIndex="7" />
                                  <ComboBox fx:id="cbxUnidadMedida" maxWidth="1.7976931348623157E308" prefWidth="150.0" GridPane.columnIndex="1" GridPane.columnSpan="3" GridPane.rowIndex="8" />
                                  <Button mnemonicParsing="false" onAction="#validarFormulario" text="Guardar" GridPane.columnIndex="1" GridPane.rowIndex="9" />
                                  <Button mnemonicParsing="false" onAction="#clearForm" text="Cancelar" GridPane.columnIndex="2" GridPane.rowIndex="9" />
                                  <Button mnemonicParsing="false" onAction="#eliminar" text="Eliminar" GridPane.columnIndex="3" GridPane.rowIndex="9" />
                                  <Label fx:id="lbnMsg" maxWidth="1.7976931348623157E308" text="" GridPane.columnSpan="2147483647" GridPane.rowIndex="10" />
                               </children>
                               <padding>
                                  <Insets left="5.0" />
                               </padding>
                            </GridPane>
                         </children>
                      </AnchorPane>
                      <AnchorPane>
                         <children>
                            <TableView fx:id="tableView" layoutX="6.0" layoutY="30.0" AnchorPane.bottomAnchor="5.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.topAnchor="5.0" />
                         </children></AnchorPane>
                   </children>
                </HBox>
             </children>
          </VBox>
       </children>
    </AnchorPane>
    ```

Estructura del diseño:

```text
AnchorPane (miContenedor)
└── VBox
    ├── Label "Gestionar Productos"
    └── HBox
        ├── GridPane (formulario: cbxTipoProducto, txtNombreProducto, txtPUnit... botones)
        └── TableView (tableView)
```

**Producto del paso:** el FXML abre en Scene Builder sin errores.

**Error frecuente:** si en Scene Builder cambias un `fx:id`, cámbialo también en el controlador; si no, ese campo queda en `null` y obtendrás `NullPointerException` en `initialize()`.

### 3.7 Programar el controlador `ProductoController`

```java title="src/main/java/pe/edu/upeu/sysventas/controller/ProductoController.java"
package pe.edu.upeu.sysventas.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.repository.CategoriaRepository;
import pe.edu.upeu.sysventas.repository.MarcaRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.repository.UnidadMedidaRepository;
import pe.edu.upeu.sysventas.service.ICategoriaService;
import pe.edu.upeu.sysventas.service.IMarcaService;
import pe.edu.upeu.sysventas.service.IProductoService;
import pe.edu.upeu.sysventas.service.IUnidadMedidaService;
import pe.edu.upeu.sysventas.service.impl.CategoriaServiceImp;
import pe.edu.upeu.sysventas.service.impl.MarcaServiceImp;
import pe.edu.upeu.sysventas.service.impl.ProductoServiceImp;
import pe.edu.upeu.sysventas.service.impl.UnidadMedidaServiceImp;

/**
 * S7 · Controlador (la "C" de MVC). Recibe los eventos de la Vista (FXML)
 * y usa el Modelo a través de los servicios.
 *
 * OJO: aquí el controlador CREA sus servicios con "new". Funciona, pero lo acopla
 * a clases concretas. En S8 lo corregiremos con inyección de dependencias.
 */
public class ProductoController {

    private final ICategoriaService cs = new CategoriaServiceImp(new CategoriaRepository());
    private final IMarcaService ms = new MarcaServiceImp(new MarcaRepository());
    private final IUnidadMedidaService ums = new UnidadMedidaServiceImp(new UnidadMedidaRepository());
    private final IProductoService ps = new ProductoServiceImp(new ProductoRepository());

    // Los nombres deben coincidir con los fx:id del FXML
    @FXML private ComboBox<ComboBoxOption> cbxTipoProducto, cbxCategoria, cbxMarca, cbxUnidadMedida;
    @FXML private TextField txtNombreProducto, txtPUnit, txtPUnitOld, txtUtilidad, txtStock, txtStockOld;
    @FXML private TableView<Producto> tableView;
    @FXML private Label lbnMsg;

    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private Long idEnEdicion = null;   // null = registrando uno nuevo

    /** JavaFX llama a initialize() después de inyectar los @FXML. */
    @FXML
    public void initialize() {
        cbxTipoProducto.getItems().addAll(ps.listarTipoProducto());
        cbxCategoria.getItems().addAll(cs.lisCategoria());
        cbxMarca.getItems().addAll(ms.listarCombobox());
        cbxUnidadMedida.getItems().addAll(ums.listarCombobox());

        crearColumnas();
        tableView.setItems(productos);

        // Evento de selección: cuando el usuario elige una fila, la cargamos en el formulario.
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) editForm(actual);
        });
        listar();
    }

    private void crearColumnas() {
        TableColumn<Producto, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));   // llama a getIdProducto()

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(200);

        TableColumn<Producto, Double> colPu = new TableColumn<>("P. Unit.");
        colPu.setCellValueFactory(new PropertyValueFactory<>("pu"));

        TableColumn<Producto, Double> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Columna calculada: PropertyValueFactory no llega a "idCategoria.nombre", usamos una lambda.
        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(cel -> new javafx.beans.property.SimpleStringProperty(
                cel.getValue().getIdCategoria().getNombre()));
        colCategoria.setPrefWidth(120);

        tableView.getColumns().addAll(java.util.List.of(colId, colNombre, colPu, colStock, colCategoria));
    }

    private void listar() {
        productos.setAll(ps.findAll());
    }

    /** onAction="#validarFormulario" del botón Guardar. */
    @FXML
    public void validarFormulario() {
        // 1) Validación manual (en S10 la cambiaremos por anotaciones)
        if (txtNombreProducto.getText().isBlank() || cbxTipoProducto.getValue() == null
                || cbxCategoria.getValue() == null || cbxMarca.getValue() == null
                || cbxUnidadMedida.getValue() == null) {
            alerta(Alert.AlertType.WARNING, "Completa nombre, tipo, categoría, marca y unidad.");
            return;
        }
        double pu, stock;
        try {
            pu = Double.parseDouble(txtPUnit.getText());
            stock = Double.parseDouble(txtStock.getText());
        } catch (NumberFormatException e) {
            alerta(Alert.AlertType.ERROR, "Precio y stock deben ser números (ej. 4.50).");
            return;
        }

        // 2) Armar el objeto del Modelo
        Producto p = Producto.builder()
                .nombre(txtNombreProducto.getText().trim())
                .tipoProducto(TipoProducto.valueOf(cbxTipoProducto.getValue().getKey()))
                .pu(pu).puold(numeroOCero(txtPUnitOld)).utilidad(numeroOCero(txtUtilidad))
                .stock(stock).stockold(numeroOCero(txtStockOld))
                .idCategoria(cs.findById(Long.parseLong(cbxCategoria.getValue().getKey())))
                .idMarca(ms.findById(Long.parseLong(cbxMarca.getValue().getKey())))
                .idUnidad(ums.findById(Long.parseLong(cbxUnidadMedida.getValue().getKey())))
                .build();

        // 3) Guardar o actualizar a través del servicio
        if (idEnEdicion == null) {
            ps.save(p);
            lbnMsg.setText("Producto registrado");
        } else {
            p.setIdProducto(idEnEdicion);
            ps.update(idEnEdicion, p);
            lbnMsg.setText("Producto actualizado");
        }
        clearForm();
        listar();
    }

    @FXML
    public void eliminar() {
        Producto sel = tableView.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.INFORMATION, "Selecciona un producto de la tabla.");
            return;
        }
        ps.delete(sel.getIdProducto());
        clearForm();
        listar();
        lbnMsg.setText("Producto eliminado");
    }

    private void editForm(Producto p) {
        idEnEdicion = p.getIdProducto();
        txtNombreProducto.setText(p.getNombre());
        txtPUnit.setText(String.valueOf(p.getPu()));
        txtPUnitOld.setText(String.valueOf(p.getPuold()));
        txtUtilidad.setText(String.valueOf(p.getUtilidad()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtStockOld.setText(String.valueOf(p.getStockold()));
        seleccionar(cbxTipoProducto, p.getTipoProducto().name());
        seleccionar(cbxCategoria, String.valueOf(p.getIdCategoria().getIdCategoria()));
        seleccionar(cbxMarca, String.valueOf(p.getIdMarca().getIdMarca()));
        seleccionar(cbxUnidadMedida, String.valueOf(p.getIdUnidad().getIdUnidad()));
    }

    @FXML
    public void clearForm() {
        idEnEdicion = null;
        for (TextField t : new TextField[]{txtNombreProducto, txtPUnit, txtPUnitOld, txtUtilidad, txtStock, txtStockOld}) {
            t.clear();
        }
        cbxTipoProducto.getSelectionModel().clearSelection();
        cbxCategoria.getSelectionModel().clearSelection();
        cbxMarca.getSelectionModel().clearSelection();
        cbxUnidadMedida.getSelectionModel().clearSelection();
        tableView.getSelectionModel().clearSelection();
    }

    // ---------- utilitarios ----------
    private void seleccionar(ComboBox<ComboBoxOption> combo, String key) {
        combo.getItems().stream().filter(o -> o.getKey().equals(key)).findFirst()
                .ifPresent(o -> combo.getSelectionModel().select(o));
    }

    private double numeroOCero(TextField t) {
        try {
            return Double.parseDouble(t.getText());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
```

Lee el controlador por bloques:

1. **Atributos `@FXML`**: los mismos nombres que los `fx:id`.
2. **`initialize()`**: llena combos, crea columnas, conecta la lista a la tabla y registra un *listener* de selección.
3. **`validarFormulario()`**: valida, arma el `Producto` con el *builder* y llama al servicio (registrar o actualizar según `idEnEdicion`).
4. **`editForm`/`clearForm`**: pasan datos entre el objeto y el formulario.

!!! warning "Olor de código intencional"
    Las cuatro primeras líneas hacen `new ...ServiceImp(new ...Repository())`. Funciona, pero el controlador queda **atado** a clases concretas y cada pantalla crearía **sus propios** repositorios (cada una con sus propios datos). En S8 lo resolvemos con inyección de dependencias.

**Producto del paso:** compila.

### 3.8 Crear las clases de arranque y ejecutar

```java title="src/main/java/pe/edu/upeu/sysventas/SysVentas.java"
package pe.edu.upeu.sysventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Clase JavaFX: start() recibe la ventana principal (Stage) y le coloca una escena. */
public class SysVentas extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main_producto.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 600);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("MiMarket · SysVentas");
        stage.setScene(scene);
        stage.show();
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/App.java"
package pe.edu.upeu.sysventas;

import javafx.application.Application;

public class App {
    public static void main(String[] args) {
        Application.launch(SysVentas.class, args);
    }
}
```

- [ ] Ejecuta `App` (o `mvn clean javafx:run`).
- [ ] Prueba:
    - La tabla muestra *Leche Gloria 1 L* y *Arroz Costeño 1 kg*.
    - Registra *Yogurt Gloria 1 L* (Producto, 6.90, stock 12, Lácteos, Gloria, Unidad) → aparece en la tabla.
    - Clic en una fila → el formulario se llena; cambia el precio y Guardar → se actualiza.
    - Escribe `abc` en P. Unit y Guardar → alerta de error, la aplicación sigue viva.
    - Selecciona una fila y Eliminar → desaparece.

**Producto del paso:** ventana funcionando con las cinco pruebas.

**Evidencia de aprendizaje:** aplicación JavaFX con MVC que reutiliza las capas de la Unidad I (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `JavaFX runtime components are missing` | Ejecutaste `SysVentas` en vez de `App`. | Ejecuta `App` o `mvn javafx:run`. |
| `Location is not set` | Ruta del FXML incorrecta. | Debe estar en `src/main/resources/view/` y cargarse con `/view/main_producto.fxml`. |
| `IllegalAccessException ... module pe.edu.upeu.sysventas does not open ... controller` | Falta `opens ... controller to javafx.fxml`. | Revisa `module-info.java`. |
| Columnas vacías en la tabla | Falta `opens ... model to javafx.base` o el nombre en `PropertyValueFactory` no coincide con el getter. | `"pu"` → `getPu()`. |
| `NullPointerException` en `initialize` | Un `fx:id` no coincide con el atributo. | Compara nombres letra por letra. |
| `package lombok does not exist` | Falta `annotationProcessorPaths` o `requires static lombok`. | Revisa `pom.xml` y `module-info.java`. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega a la tabla una columna **Marca** usando una lambda como en *Categoría*.

    ??? success "Solución"
        ```java
        TableColumn<Producto, String> colMarca = new TableColumn<>("Marca");
        colMarca.setCellValueFactory(cel -> new SimpleStringProperty(cel.getValue().getIdMarca().getNombre()));
        ```

=== "🥈 Intermedio"
    Pide confirmación antes de eliminar con un `Alert` de tipo `CONFIRMATION`.

    ??? tip "Pista"
        `Optional<ButtonType> r = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + sel.getNombre() + "?").showAndWait(); if (r.isPresent() && r.get() == ButtonType.OK) { ... }`

=== "🥇 Avanzado"
    Crea una segunda ventana `main_categoria.fxml` con su controlador. Registra una categoría nueva: ¿aparece en el combo de la pantalla de productos? Explica por qué no (pista: ¿cuántos `CategoriaRepository` existen?).

    ??? success "Discusión"
        Cada controlador hace `new CategoriaRepository()`: hay **dos listas distintas**. Es el problema que S8 resuelve con un único contenedor de objetos (Singleton + inyección de dependencias).

### ✅ Autoevaluación

??? question "1. ¿Qué parte del MVC es `main_producto.fxml`?"
    La Vista.

??? question "2. ¿Cuándo se ejecuta `initialize()`?"
    Después de que FXMLLoader crea el controlador e inyecta los campos `@FXML`.

??? question "3. ¿Por qué la tabla se actualiza al hacer `productos.setAll(...)`?"
    Porque es una `ObservableList`: notifica sus cambios a la `TableView` (Observer).

??? question "4. ¿Para qué sirve `opens pe.edu.upeu.sysventas.controller to javafx.fxml`?"
    Para que FXMLLoader pueda acceder por reflexión a los campos privados `@FXML` y métodos del controlador.

??? question "5. ¿Qué capas cambiaron respecto de la Unidad I?"
    Solo la presentación (consola → FXML + controlador) y se agregaron métodos para combos en los servicios.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Crea el proyecto JavaFX de tu equipo y copia las capas de tu producto de la Unidad I.
2. Construye la pantalla CRUD de tu entidad principal con al menos un `ComboBox` de una entidad relacionada.
3. Maneja con `Alert` los errores de entrada (números inválidos, campos vacíos).
4. Documenta con un diagrama MVC qué archivos son vista, controlador y modelo.

### 4.2 Propósito

Llevar el producto del equipo a interfaz gráfica sin perder la separación por capas.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S07_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Cuántas clases de tu Unidad I reutilizaste sin cambios y qué te dice eso de tu diseño?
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
- La pantalla registra, lista, edita y elimina; tiene al menos un combo de entidad relacionada.
- Los errores de entrada se muestran con `Alert` y la aplicación no se cierra.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Señala en tu código la Vista, el Controlador y el Modelo.
2. ¿Qué pasa si borras `opens ... to javafx.fxml`? Demuéstralo.
3. ¿Por qué tu controlador no debería crear sus servicios con `new`?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Arquitectura por capas: vista, controlador, servicio, entidades | 30 | Capas separadas; presentación sin lógica de datos. | Capas con alguna mezcla menor. | Lógica de datos en el controlador. | Sin capas. | |
| 2. Interfaz con formularios, tablas y eventos | 30 | CRUD completo en la GUI con combos y selección de fila. | CRUD sin edición por selección. | Solo registra y lista. | Pantalla incompleta. | |
| 3. Validaciones y manejo de errores | 20 | Toda entrada inválida se informa con `Alert`. | Validación parcial. | Solo `try/catch` genérico. | La app se cae. | |
| 4. Documentación MVC* | 20 | Diagrama y explicación precisos. | Diagrama sin explicación. | Mención superficial. | No presenta. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Investiga las **propiedades** de JavaFX (`StringProperty`, `bind`, `bindBidirectional`): permiten enlazar un `TextField` con un atributo sin copiar valores a mano.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** JavaFX organiza la interfaz en `Stage` → `Scene` → nodos; FXML describe la vista y el controlador reacciona a sus eventos; el modelo y los servicios de la Unidad I se reutilizaron sin cambios gracias a la separación por capas.

**Dinámica participativa:** "¿Vista, controlador o modelo?": el docente lee líneas de código y la clase las clasifica.

**Metacognición:** ¿qué error de JavaFX te costó más encontrar y cómo lo encontraste?

**Proyección:** en **S8** eliminamos los `new` del controlador con un contenedor de inyección de dependencias, agregamos un menú principal con pestañas y componentes reutilizables para tablas y mensajes.

## Bibliografía

- Oracle / OpenJFX. (2024). *JavaFX 21 documentation*. https://openjfx.io/
- Sharan, K., & Späth, P. (2022). *Learn JavaFX 17* (2.ª ed.). Apress.
- Krasner, G. E., & Pope, S. T. (1988). A cookbook for using the model-view controller user interface paradigm in Smalltalk-80. *Journal of Object-Oriented Programming, 1*(3), 26–49.
- Oracle. (2023). *Java Platform Module System*. https://openjdk.org/projects/jigsaw/
