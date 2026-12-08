# S8 - Arquitectura por capas, inyección de dependencias y componentes reutilizables

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Porque así como el cuerpo es uno, y tiene muchos miembros [...] así también Cristo» (1 Corintios 12:12, RVR1960).

[🧩 Abrir la explicación interactiva de S8](../interactivo/s08/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

En S7 el controlador **fabricaba** sus propios servicios con `new`. Si mañana hay cinco pantallas, habrá cinco `CategoriaRepository` distintos, cada uno con sus propios datos: registras una categoría en una pantalla y no aparece en otra. Hoy separamos **quién crea** los objetos (un contenedor) de **quién los usa** (los controladores). Además agregamos el menú principal con pestañas y dos componentes que reutilizaremos en todas las pantallas: una tabla configurable con botones por fila y un mensaje emergente (*toast*).

### 1.2 Índice

1. Acoplamiento y el principio de inversión de dependencias (la "D" de SOLID).
2. Inyección de dependencias por constructor.
3. Patrón **Singleton** y un contenedor de objetos propio (`AppContext`).
4. `FXMLLoader.setControllerFactory`: cómo JavaFX pide los controladores al contenedor.
5. Componentes reutilizables: `TableViewHelper<T>` (genéricos + Strategy con `Consumer<T>`) y `Toast`.
6. Navegación: menú y `TabPane`.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Aplicar** inyección de dependencias por constructor con un contenedor Singleton.
- **Construir** y reutilizar componentes genéricos de interfaz.

### 1.4 Producto de sesión

`SysVentas` con ventana principal (`maingui.fxml`) y menú que abre **Adm. Producto** en una pestaña; `ProductoController` sin ningún `new` de servicios; tabla con botones Editar/Eliminar por fila y mensajes *toast*.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva: simulador "¿quién crea a quién?". | Explicación interactiva de S8. |
| Clase presencial | Refactorización guiada: del `new` a la inyección. | Pasos 3.1 a 3.6 de esta guía. |
| Evaluación formativa | Defensa: dibujar el grafo de objetos que arma `AppContext`. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el enchufe soldado

Imagina una lámpara con el cable **soldado** a la pared: para cambiarla de habitación hay que romper la pared. Un controlador que hace `new ProductoServiceImp(new ProductoRepository())` está "soldado" a esas clases. En S9 cambiaremos los repositorios por versiones con base de datos: ¿cuántos archivos tendrías que tocar si cada pantalla hace sus propios `new`?

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En el reto avanzado de S7, ¿por qué la categoría registrada en una pantalla no aparecía en otra?

**Comprensión**

1. ¿Qué ventaja tiene que el controlador reciba `IProductoService` (interfaz) y no `ProductoServiceImp`?
2. ¿Cuántas instancias de `ProductoRepository` debería haber en toda la aplicación?

### 1.7 Ubicación en el curso

- Unidad: U2 - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.
- Avance del producto en esta sesión: arquitectura con contenedor de dependencias, navegación y componentes.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S7 · JavaFX y MVC"] --> B["S8 · Capas, DI y componentes<br/>(AppContext, menú, TableViewHelper)"]
    B --> C["S9 · JDBC"]
    C --> D["S10 · Validación y búsqueda"]
    D --> E["S11 · Cabecera–detalle"]
    E --> F["S12 · Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Grafo de objetos que arma `AppContext`**

```mermaid
flowchart LR
    subgraph AppContext ["AppContext (Singleton)"]
      direction LR
      R1[CategoriaRepository] --> S1[CategoriaServiceImp]
      R2[MarcaRepository] --> S2[MarcaServiceImp]
      R3[UnidadMedidaRepository] --> S3[UnidadMedidaServiceImp]
      R4[ProductoRepository] --> S4[ProductoServiceImp]
      S1 & S2 & S3 & S4 --> PC[ProductoController]
      MC[MainguiController]
    end
    FX["FXMLLoader<br/>setControllerFactory(getBean)"] -. pide .-> PC
    FX -. pide .-> MC
```

Cada objeto existe **una sola vez** y se entrega a quien lo necesite.

### 2.2 Inyección de dependencias por constructor

```java
// Antes (S7): el controlador crea lo que usa
private final IProductoService ps = new ProductoServiceImp(new ProductoRepository());

// Ahora (S8): el controlador declara lo que necesita; alguien más se lo entrega
@RequiredArgsConstructor
public class ProductoController {
    private final IProductoService ps;   // Lombok genera el constructor con este parámetro
}
```

**Principio de inversión de dependencias:** los módulos de alto nivel (controladores) dependen de **abstracciones** (interfaces), no de detalles (implementaciones). En S9 cambiaremos los repositorios y el controlador no lo notará.

### 2.3 Singleton

Garantiza una única instancia: constructor `private`, atributo `static` con la instancia y un método `getInstance()` que la crea la primera vez. `AppContext` es Singleton para que toda la aplicación comparta el mismo grafo de objetos.

!!! info "Esto es lo que hace Spring"
    Frameworks como Spring o Jakarta CDI hacen esto automáticamente (con anotaciones como `@Component` y `@Autowired`). Construirlo a mano en ~80 líneas te permite **entender** qué hacen por dentro.

### 2.4 `setControllerFactory`

Por defecto FXMLLoader hace `new ProductoController()` (constructor vacío). Pero nuestro controlador ya no tiene constructor vacío: necesita sus servicios. Con `loader.setControllerFactory(AppContext.getInstance()::getBean)` le decimos: "cuando necesites un controlador de la clase X, pídeselo al contenedor".

### 2.5 Componentes reutilizables y Strategy

`TableViewHelper<T>` es **genérico** (sirve para `Producto`, `Cliente`, `Venta`...) y recibe dos **estrategias** como `Consumer<T>`: qué hacer al pulsar *Editar* y qué hacer al pulsar *Eliminar*. El componente no sabe nada de productos; el controlador le **pasa el comportamiento** como lambda.

```java
Consumer<Producto> updateAction = this::editForm;
Consumer<Producto> deleteAction = p -> { ps.delete(p.getIdProducto()); listar(); };
```

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** refactorizar `SysVentas` hacia inyección de dependencias, agregar el menú principal y los componentes (Producto de la sesión en 1.4).

**Propósito de la actividad:** desacoplar la creación de objetos de su uso.

**Orientaciones metodológicas:** al terminar, busca `new ` en la carpeta `controller` (Ctrl+Shift+F): no debe aparecer ningún `new ...ServiceImp` ni `new ...Repository`.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Crear los componentes `ColumnInfo`, `TableViewHelper` y `Toast`.
- **3.3** Refactorizar `ProductoController` a inyección por constructor.
- **3.4** Crear la ventana principal (`maingui.fxml` y `MainguiController`).
- **3.5** Crear el contenedor `AppContext`.
- **3.6** Arrancar desde la ventana principal y probar.

### 3.1 Verificar el punto de partida

- [ ] S7 integrado en `main`. Crea la rama `s08-di-componentes`.
- [ ] Confirma que `src/main/resources/img/` tiene `document-edit-icon.png` y `del-icon.png` (vienen en el zip de recursos de S7): los usa la tabla.

**Producto del paso:** rama creada.

### 3.2 Crear los componentes `ColumnInfo`, `TableViewHelper` y `Toast`

- [ ] Crea el paquete `pe.edu.upeu.sysventas.components`:

```java title="src/main/java/pe/edu/upeu/sysventas/components/ColumnInfo.java"
package pe.edu.upeu.sysventas.components;

public class ColumnInfo {
    private String field;  // El nombre del campo en el modelo
    private Double width;  // El ancho deseado para la columna

    public ColumnInfo(String field, Double width) {
        this.field = field;
        this.width = width;
    }

    public String getField() {
        return field;
    }

    public Double getWidth() {
        return width;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/components/TableViewHelper.java"
package pe.edu.upeu.sysventas.components;

import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class TableViewHelper<T> {

    public void addColumnsInOrderWithSize(TableView<T> tableView, LinkedHashMap<String, ColumnInfo> columns, Consumer<T> updateAction, Consumer<T> deleteAction) {
        for (Map.Entry<String, ColumnInfo> entry : columns.entrySet()) {
            TableColumn<T, Object> column = new TableColumn<>(entry.getKey());
            String field = entry.getValue().getField();

            // Detectar si el campo es un objeto complejo o una propiedad básica
            if (field.contains(".")) {

                column.setCellValueFactory(cellData -> {

                    T item = cellData.getValue();
                    String[] fieldPath = field.split("\\.");

                    try {
                        Object value = item.getClass().getMethod("get" + capitalize(fieldPath[0])).invoke(item);
                        if (value != null) {
                            Object nestedValue = value.getClass().getMethod("get" + capitalize(fieldPath[1])).invoke(value);
                            return new SimpleObjectProperty<>(nestedValue != null ? nestedValue : "N/A");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    return new SimpleObjectProperty("N/A");
                });
            } else {
                column.setCellValueFactory(new PropertyValueFactory<>(field));
            }

            if (entry.getValue().getWidth() != null) {
                column.setPrefWidth(entry.getValue().getWidth());
            }

            tableView.getColumns().add(column);
        }

        addActionColumn(tableView, updateAction, deleteAction);
        // Ajustar el ancho del TableView según el contenido
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
    }

    private void addActionColumn(TableView<T> tableView, Consumer<T> updateAction, Consumer<T> deleteAction) {
        TableColumn<T, Void> actionColumn = new TableColumn<>("Acciones");

        Callback<TableColumn<T, Void>, TableCell<T, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<T, Void> call(final TableColumn<T, Void> param) {
                final TableCell<T, Void> cell = new TableCell<>() {

                    // Crear las imágenes
                    Image updateImage = new Image(getClass().getResource("/img/document-edit-icon.png").toExternalForm());
                    Image deleteImage = new Image(getClass().getResource("/img/del-icon.png").toExternalForm());

                    // Crear ImageView para los botones
                    ImageView updateImageView = new ImageView(updateImage);
                    ImageView deleteImageView = new ImageView(deleteImage);

                    // Crear botones con los íconos en lugar de texto
                    private final Button btnUpdate = new Button("", updateImageView);
                    private final Button btnDelete = new Button("", deleteImageView);


                    {
                        btnUpdate.setOnAction(event -> {
                            T data = getTableView().getItems().get(getIndex());
                            updateAction.accept(data);  // Llama a la función pasada como parámetro para actualizar
                        });

                        btnDelete.setOnAction(event -> {
                            T data = getTableView().getItems().get(getIndex());
                            deleteAction.accept(data);  // Llama a la función pasada como parámetro para eliminar
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            HBox buttons = new HBox(btnUpdate, btnDelete);
                            buttons.setSpacing(10);
                            setGraphic(buttons);
                        }
                    }
                };
                return cell;
            }
        };

        actionColumn.setCellFactory(cellFactory);
        actionColumn.setPrefWidth(150);
        tableView.getColumns().add(actionColumn);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

}
```

Puntos clave de `TableViewHelper`:

- Recorre el `LinkedHashMap` (conserva el orden de inserción) y crea una columna por entrada.
- Si el campo tiene punto (`"idMarca.nombre"`), navega por reflexión al objeto relacionado.
- `addActionColumn` crea una columna con dos botones por fila que ejecutan `updateAction.accept(fila)` y `deleteAction.accept(fila)`.

??? example "Código completo de `Toast.java` (55 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/Toast.java"
    package pe.edu.upeu.sysventas.components;

    import javafx.animation.KeyFrame;
    import javafx.animation.KeyValue;
    import javafx.animation.Timeline;
    import javafx.geometry.Insets;
    import javafx.geometry.Pos;
    import javafx.scene.control.Label;
    import javafx.scene.layout.StackPane;
    import javafx.stage.Popup;
    import javafx.stage.Stage;
    import javafx.util.Duration;

    public class Toast {


        public static void showToast(Stage ownerStage, String message, String colorFondo, int durationInMillis, double x, double y){
            showToastMain(ownerStage,message, colorFondo, durationInMillis, x,y );
        }

        public static void showToastMain(Stage ownerStage, String message, String colorFondo, int durationInMillis, double x, double y){
            // Crear una etiqueta con el mensaje del toast
            if(colorFondo.isEmpty()){ colorFondo="#00FF99"; }
            Label label = new Label(message);
            label.setStyle("-fx-background-color: "+colorFondo+"; -fx-text-fill: black; "
                    + "-fx-padding: 10px; -fx-border-radius: 5px; -fx-background-radius: 5px;");
            label.setOpacity(0);  // Inicialmente invisible
            // Crear un Popup para mostrar el toast
            Popup popup = new Popup();
            popup.setAutoFix(true);
            popup.setAutoHide(true);
            popup.setHideOnEscape(true);
            // Añadir la etiqueta al Popup
            StackPane pane = new StackPane(label);
            pane.setPadding(new Insets(10));
            pane.setAlignment(Pos.CENTER);
            popup.getContent().add(pane);
            // Mostrar el Popup en la posición personalizada (x, y)
            popup.show(ownerStage, x, y);
            // Crear una animación para el toast (fade in -> esperar -> fade out)
            Timeline fadeIn = new Timeline(new KeyFrame(Duration.millis(300), new KeyValue(label.opacityProperty(), 1)));
            Timeline fadeOut = new Timeline(new KeyFrame(Duration.millis(300), new KeyValue(label.opacityProperty(), 0)));
            // Programar el tiempo que el toast será visible
            Timeline delay = new Timeline(new KeyFrame(Duration.millis(durationInMillis)));
            delay.setOnFinished(event -> fadeOut.play());
            // Ejecutar la animación (fade in -> delay -> fade out)
            fadeIn.play();
            fadeIn.setOnFinished(event -> delay.play());
            fadeOut.setOnFinished(event -> popup.hide());  // Ocultar popup al finalizar fade out
        }

        public static void showToast(Stage ownerStage, String message, int durationInMillis, double x, double y) {
            showToastMain(ownerStage,message, "", durationInMillis, x,y );
        }
    }
    ```

**Producto del paso:** el paquete `components` compila.

### 3.3 Refactorizar `ProductoController` a inyección por constructor

- [ ] Reemplaza el controlador completo:

```java title="src/main/java/pe/edu/upeu/sysventas/controller/ProductoController.java" hl_lines="29-34"
package pe.edu.upeu.sysventas.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.ColumnInfo;
import pe.edu.upeu.sysventas.components.TableViewHelper;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.service.ICategoriaService;
import pe.edu.upeu.sysventas.service.IMarcaService;
import pe.edu.upeu.sysventas.service.IProductoService;
import pe.edu.upeu.sysventas.service.IUnidadMedidaService;

import java.util.LinkedHashMap;
import java.util.function.Consumer;

/**
 * S8 · El controlador ya NO crea sus dependencias: las recibe por constructor
 * (inyección de dependencias). @RequiredArgsConstructor genera ese constructor
 * con todos los atributos "final". Depende de INTERFACES (principio D de SOLID).
 */
@RequiredArgsConstructor
public class ProductoController {
    private final IMarcaService ms;
    private final ICategoriaService cs;
    private final IProductoService ps;
    private final IUnidadMedidaService ums;

    @FXML private AnchorPane miContenedor;
    @FXML private ComboBox<ComboBoxOption> cbxTipoProducto, cbxCategoria, cbxMarca, cbxUnidadMedida;
    @FXML private TextField txtNombreProducto, txtPUnit, txtPUnitOld, txtUtilidad, txtStock, txtStockOld;
    @FXML private TableView<Producto> tableView;
    @FXML private Label lbnMsg;

    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private Long idProductoCE = 0L;    // 0 = nuevo · >0 = editando ese id

    @FXML
    public void initialize() {
        cbxTipoProducto.getItems().setAll(ps.listarTipoProducto());
        cbxCategoria.getItems().setAll(cs.lisCategoria());
        cbxMarca.getItems().setAll(ms.listarCombobox());
        cbxUnidadMedida.getItems().setAll(ums.listarCombobox());

        // Componente reutilizable: columnas por configuración (título -> campo, ancho)
        LinkedHashMap<String, ColumnInfo> columns = new LinkedHashMap<>();
        columns.put("ID Prod.", new ColumnInfo("idProducto", 60.0));
        columns.put("Tipo", new ColumnInfo("tipoProducto", 110.0));
        columns.put("Nombre", new ColumnInfo("nombre", 200.0));
        columns.put("P. Unitario", new ColumnInfo("pu", 100.0));
        columns.put("Stock", new ColumnInfo("stock", 80.0));
        columns.put("Marca", new ColumnInfo("idMarca.nombre", 120.0));       // campo anidado
        columns.put("Categoría", new ColumnInfo("idCategoria.nombre", 120.0));

        // Estrategias que la tabla ejecutará al pulsar los botones de cada fila
        Consumer<Producto> updateAction = this::editForm;
        Consumer<Producto> deleteAction = p -> {
            ps.delete(p.getIdProducto());
            toast("Se eliminó correctamente");
            listar();
        };
        new TableViewHelper<Producto>().addColumnsInOrderWithSize(tableView, columns, updateAction, deleteAction);
        tableView.setItems(productos);
        listar();
    }

    private void listar() {
        productos.setAll(ps.findAll());
    }

    @FXML
    public void validarFormulario() {
        if (txtNombreProducto.getText().isBlank() || cbxTipoProducto.getValue() == null
                || cbxCategoria.getValue() == null || cbxMarca.getValue() == null
                || cbxUnidadMedida.getValue() == null) {
            lbnMsg.setText("Completa nombre, tipo, categoría, marca y unidad");
            lbnMsg.setStyle("-fx-text-fill: red;");
            return;
        }
        Producto p = Producto.builder()
                .nombre(txtNombreProducto.getText().trim())
                .tipoProducto(TipoProducto.valueOf(cbxTipoProducto.getValue().getKey()))
                .pu(parseDoubleSafe(txtPUnit.getText())).puold(parseDoubleSafe(txtPUnitOld.getText()))
                .utilidad(parseDoubleSafe(txtUtilidad.getText()))
                .stock(parseDoubleSafe(txtStock.getText())).stockold(parseDoubleSafe(txtStockOld.getText()))
                .idCategoria(cs.findById(Long.parseLong(cbxCategoria.getValue().getKey())))
                .idMarca(ms.findById(Long.parseLong(cbxMarca.getValue().getKey())))
                .idUnidad(ums.findById(Long.parseLong(cbxUnidadMedida.getValue().getKey())))
                .build();

        if (idProductoCE > 0L) {
            p.setIdProducto(idProductoCE);
            ps.update(idProductoCE, p);
            toast("Se actualizó correctamente");
        } else {
            ps.save(p);
            toast("Se guardó correctamente");
        }
        clearForm();
        listar();
    }

    private void editForm(Producto p) {
        idProductoCE = p.getIdProducto();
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
        idProductoCE = 0L;
        txtNombreProducto.clear(); txtPUnit.clear(); txtPUnitOld.clear();
        txtUtilidad.clear(); txtStock.clear(); txtStockOld.clear();
        cbxTipoProducto.getSelectionModel().clearSelection();
        cbxCategoria.getSelectionModel().clearSelection();
        cbxMarca.getSelectionModel().clearSelection();
        cbxUnidadMedida.getSelectionModel().clearSelection();
        lbnMsg.setText("");
    }

    private void seleccionar(ComboBox<ComboBoxOption> combo, String key) {
        combo.getItems().stream().filter(o -> o.getKey().equals(key)).findFirst()
                .ifPresent(combo.getSelectionModel()::select);
    }

    private double parseDoubleSafe(String value) {
        if (value == null || value.isBlank()) return 0.0;
        try { return Double.parseDouble(value.trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }

    private void toast(String msg) {
        Stage stage = (Stage) miContenedor.getScene().getWindow();
        Toast.showToast(stage, msg, 2000, stage.getWidth() / 1.5, stage.getHeight() / 2);
    }
}
```

Qué cambió respecto de S7:

| S7 | S8 |
|---|---|
| `new CategoriaServiceImp(new CategoriaRepository())` | `private final ICategoriaService cs;` + `@RequiredArgsConstructor` |
| Columnas creadas a mano (~25 líneas) | `LinkedHashMap` de `ColumnInfo` + `TableViewHelper` |
| Botón Eliminar en el formulario | Botones Editar/Eliminar en cada fila (Strategy) |
| `Alert` para confirmar operaciones | `Toast` no intrusivo |

- [ ] En `main_producto.fxml` quita el botón **Eliminar** del formulario (ahora está en cada fila):

```xml
<!-- Elimina esta línea -->
<Button mnemonicParsing="false" onAction="#eliminar" text="Eliminar" GridPane.columnIndex="3" GridPane.rowIndex="9" />
```

**Producto del paso:** compila. Si ejecutas ahora, falla con `NoSuchMethodException: ProductoController.<init>()`: FXMLLoader todavía intenta usar un constructor vacío. Lo resuelve el paso 3.5.

### 3.4 Crear la ventana principal (`maingui.fxml` y `MainguiController`)

```xml title="src/main/resources/view/maingui.fxml"
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>

<BorderPane fx:id="bp" prefHeight="600.0" prefWidth="1100.0" xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1"
            fx:controller="pe.edu.upeu.sysventas.controller.MainguiController">
   <top>
      <MenuBar fx:id="menuBar">
        <menus>
          <Menu text="Archivo">
            <items>
              <MenuItem fx:id="menuItem1" text="Producto" />
              <SeparatorMenuItem />
              <MenuItem fx:id="menuItem2" text="Salir" />
            </items>
          </Menu>
          <Menu text="Ayuda">
            <items>
              <MenuItem text="Acerca de" />
            </items>
          </Menu>
        </menus>
      </MenuBar>
   </top>
   <center>
      <TabPane fx:id="tabPane" tabClosingPolicy="ALL_TABS">
        <tabs>
          <Tab text="Inicio" closable="false" />
        </tabs>
      </TabPane>
   </center>
</BorderPane>
```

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
    @FXML private MenuItem menuItem1, menuItem2;
    @FXML private TabPane tabPane;

    // Configuración del menú: id del MenuItem -> {fxml, título, tipo}
    // tipo "T" = abrir en pestaña · "C" = cerrar la aplicación
    private final Map<String, String[]> menuConfig = Map.of(
            "menuItem1", new String[]{"/view/main_producto.fxml", "Adm. Producto", "T"},
            "menuItem2", new String[]{"", "Salir", "C"}
    );

    @FXML
    public void initialize() {
        menuItem1.setOnAction(this::manejarMenu);   // referencia a método como EventHandler
        menuItem2.setOnAction(this::manejarMenu);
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

- `menuConfig` es una tabla de configuración: agregar una pantalla nueva = una línea en el mapa + un `MenuItem` en el FXML.
- `abrirTabPaneFXML` **también** usa `setControllerFactory`: cada pantalla que se abra recibirá sus dependencias.

**Producto del paso:** compila.

### 3.5 Crear el contenedor `AppContext`

- [ ] Crea el paquete `pe.edu.upeu.sysventas.config`:

```java title="src/main/java/pe/edu/upeu/sysventas/config/AppContext.java"
package pe.edu.upeu.sysventas.config;

import pe.edu.upeu.sysventas.controller.MainguiController;
import pe.edu.upeu.sysventas.controller.ProductoController;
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

import java.util.HashMap;
import java.util.Map;

/**
 * Contenedor de dependencias "hecho a mano" (lo que Spring hace por nosotros).
 *  - Singleton: existe UNA sola instancia en toda la aplicación.
 *  - Arma los objetos en orden: repositorios -> servicios -> controladores.
 *  - Entrega cada objeto por su tipo con getBean(Tipo.class).
 */
public class AppContext {

    private static AppContext instance;

    public static synchronized AppContext getInstance() {
        if (instance == null) instance = new AppContext();
        return instance;
    }

    // El "directorio": Clase -> Objeto
    private final Map<Class<?>, Object> contenedor = new HashMap<>();

    private AppContext() {             // constructor privado: nadie más puede hacer new AppContext()
        registrarRepositorios();
        registrarServicios();
        registrarControladores();
    }

    // CAPA 1 — REPOSITORIOS (acceso a datos)
    private void registrarRepositorios() {
        registrar(CategoriaRepository.class, new CategoriaRepository());
        registrar(MarcaRepository.class, new MarcaRepository());
        registrar(UnidadMedidaRepository.class, new UnidadMedidaRepository());
        registrar(ProductoRepository.class, new ProductoRepository());
    }

    // CAPA 2 — SERVICIOS (reglas de negocio). Reciben su repositorio por constructor.
    private void registrarServicios() {
        registrar(ICategoriaService.class, new CategoriaServiceImp(getBean(CategoriaRepository.class)));
        registrar(IMarcaService.class, new MarcaServiceImp(getBean(MarcaRepository.class)));
        registrar(IProductoService.class, new ProductoServiceImp(getBean(ProductoRepository.class)));
        registrar(IUnidadMedidaService.class, new UnidadMedidaServiceImp(getBean(UnidadMedidaRepository.class)));
    }

    // CAPA 3 — CONTROLADORES. Reciben las INTERFACES de los servicios.
    private void registrarControladores() {
        registrar(MainguiController.class, new MainguiController());
        registrar(ProductoController.class, new ProductoController(
                getBean(IMarcaService.class),
                getBean(ICategoriaService.class),
                getBean(IProductoService.class),
                getBean(IUnidadMedidaService.class)));
    }

    private void registrar(Class<?> tipo, Object bean) {
        contenedor.put(tipo, bean);
    }

    /** Devuelve el objeto registrado para ese tipo (o una implementación compatible). */
    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> tipo) {
        Object bean = contenedor.get(tipo);
        if (bean == null) {
            bean = contenedor.values().stream()
                    .filter(b -> tipo.isAssignableFrom(b.getClass()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException(
                            "Bean no encontrado: " + tipo.getName() + "\n→ ¿Lo registraste en AppContext?"));
        }
        return (T) bean;
    }
}
```

Lee el constructor: registra **en orden** repositorios → servicios → controladores, porque cada capa necesita la anterior ya creada. `getBean` busca primero por el tipo exacto y, si no lo encuentra, por un tipo compatible (`isAssignableFrom`).

**Producto del paso:** compila.

### 3.6 Arrancar desde la ventana principal y probar

```java title="src/main/java/pe/edu/upeu/sysventas/SysVentas.java" hl_lines="17"
package pe.edu.upeu.sysventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.config.AppContext;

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
}
```

- [ ] Ejecuta `App`. Prueba:
    - *Archivo → Producto* abre la pestaña **Adm. Producto** con la tabla y su columna de botones.
    - Registra un producto → aparece un *toast* "Se guardó correctamente".
    - Botón ✏ de una fila → carga el formulario; Guardar → "Se actualizó correctamente".
    - Botón 🗑 → la fila desaparece.
    - Cierra la pestaña y ábrela de nuevo: **los datos siguen ahí** (el repositorio es el mismo objeto).
    - *Archivo → Salir* cierra la aplicación.

**Producto del paso:** las seis pruebas funcionan y no queda ningún `new` de servicios en `controller`.

**Evidencia de aprendizaje:** contenedor de dependencias Singleton, controladores inyectados por constructor y componentes reutilizables (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NoSuchMethodException: ...Controller.<init>()` | El FXMLLoader no tiene `setControllerFactory`. | Agrégalo en `SysVentas` **y** en `abrirTabPaneFXML`. |
| `Bean no encontrado: ...` | No registraste esa clase en `AppContext`. | Agrega la línea `registrar(...)` en la capa correcta. |
| `NullPointerException` en `registrarServicios` | Registraste un servicio antes que su repositorio. | Respeta el orden repositorios → servicios → controladores. |
| Los botones de la fila no tienen ícono | Faltan las imágenes en `/img`. | Copia `img` del zip de recursos. |
| La columna `Marca` sale vacía | El campo anidado está mal escrito. | `"idMarca.nombre"` (atributo, no getter). |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega al menú *Ayuda → Acerca de* un `Alert` con el nombre del sistema y del equipo.

    ??? success "Solución"
        En el FXML: `<MenuItem fx:id="menuItemAcerca" text="Acerca de" />`. En `initialize()`: `menuItemAcerca.setOnAction(e -> new Alert(Alert.AlertType.INFORMATION, "MiMarket · SysVentas\nEquipo NN").showAndWait());`

=== "🥈 Intermedio"
    Crea la pantalla **Adm. Categoría** (FXML + controlador inyectado) y agrégala al menú. Registra una categoría y comprueba que **sí** aparece en el combo de productos (al reabrir la pestaña).

    ??? tip "Pista"
        Registra `CategoriaController` en `registrarControladores()` con `getBean(ICategoriaService.class)`; en `menuConfig` agrega `"menuItem3", new String[]{"/view/main_categoria.fxml", "Adm. Categoría", "T"}`.

=== "🥇 Avanzado"
    Haz que `MainguiController` **no** borre las pestañas abiertas (`tabPane.getTabs().clear()`), sino que si la pestaña ya existe la seleccione, y si no, la agregue.

    ??? success "Solución"
        ```java
        tabPane.getTabs().stream().filter(t -> t.getText().equals(titulo)).findFirst()
            .ifPresentOrElse(t -> tabPane.getSelectionModel().select(t), () -> {
                Tab tab = new Tab(titulo, scroll);
                tabPane.getTabs().add(tab);
                tabPane.getSelectionModel().select(tab);
            });
        ```

### ✅ Autoevaluación

??? question "1. ¿Qué problema resuelve `AppContext`?"
    Centraliza la creación de objetos: una sola instancia de cada uno, armada en orden y entregada a quien la necesite.

??? question "2. ¿Por qué el controlador depende de `IProductoService` y no de `ProductoServiceImp`?"
    Para poder cambiar la implementación sin tocar el controlador (inversión de dependencias).

??? question "3. ¿Qué hace `loader.setControllerFactory(context::getBean)`?"
    Reemplaza el `new Controlador()` de FXMLLoader por una petición al contenedor.

??? question "4. ¿Qué patrón aplica `TableViewHelper` al recibir `Consumer<T>`?"
    Strategy: el comportamiento de los botones se pasa como parámetro.

??? question "5. ¿Cómo se garantiza que `AppContext` sea único?"
    Constructor privado, instancia estática y `getInstance()` sincronizado que la crea solo la primera vez.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Aplica en el proyecto de tu equipo un contenedor de dependencias y elimina los `new` de servicios en los controladores.
2. Agrega la ventana principal con menú y al menos **dos** pantallas en pestañas.
3. Reutiliza `TableViewHelper` en ambas pantallas.
4. Dibuja el grafo de objetos que arma tu contenedor.

### 4.2 Propósito

Dejar lista la arquitectura en la que en S9 se conectará la base de datos sin tocar los controladores.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S08_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué cambiarías en tu código si mañana los datos vinieran de una base de datos? ¿Y antes de esta sesión?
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
- No hay `new` de servicios ni repositorios en los controladores.
- Hay menú con al menos dos pantallas y un componente reutilizado.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Agrega en vivo una pantalla nueva: ¿qué tres lugares debes tocar?
2. ¿Qué pasaría si `AppContext` no fuera Singleton?
3. Explica cómo llega `IProductoService` hasta el constructor de `ProductoController`.

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Arquitectura por capas con inyección de dependencias | 35 | Contenedor único, inyección por constructor contra interfaces. | Inyección contra clases concretas. | DI parcial (quedan `new`). | Sin DI. | |
| 2. Navegación y pantallas | 25 | Menú con dos o más pantallas en pestañas. | Una pantalla desde el menú. | Pantallas sin menú. | Sin navegación. | |
| 3. Componentes reutilizables | 25 | Componente genérico reutilizado en dos pantallas con Strategy. | Componente usado en una pantalla. | Código duplicado. | Sin componentes. | |
| 4. Documentación del grafo de objetos* | 15 | Grafo correcto y explicado. | Grafo sin explicación. | Grafo incorrecto. | No presenta. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Lee sobre los cinco principios **SOLID**. Identifica en `SysVentas` un ejemplo de S (responsabilidad única), O (abierto/cerrado: `menuConfig`) y D (inversión de dependencias).

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** la inyección de dependencias separa crear de usar; `AppContext` (Singleton) arma el grafo de objetos una vez; `setControllerFactory` conecta JavaFX con el contenedor; los componentes genéricos con Strategy evitan duplicar código de interfaz.

**Dinámica participativa:** "Arma el grafo": por equipos, ordenan tarjetas (repositorios, servicios, controladores) en el orden en que `AppContext` debe crearlas.

**Metacognición:** ¿en qué otra situación de tu vida "separar quién fabrica de quién usa" simplifica las cosas?

**Proyección:** en **S9** reemplazamos el interior de `AbstractJpaRepository` por JDBC con una base de datos H2: los datos sobrevivirán al cerrar la aplicación. Gracias a esta sesión, los controladores **no cambiarán**.

## Bibliografía

- Fowler, M. (2004). *Inversion of control containers and the dependency injection pattern*. https://martinfowler.com/articles/injection.html
- Martin, R. C. (2017). *Clean architecture*. Prentice Hall.
- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns*. Addison-Wesley. (Singleton, Strategy).
- OpenJFX. (2024). *FXMLLoader API (setControllerFactory)*. https://openjfx.io/javadoc/21/
