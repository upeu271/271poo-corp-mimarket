# S10 - Validación, objetos relacionados y búsqueda

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Probadlo todo; retened lo bueno. Absteneos de toda especie de mal» (1 Tesalonicenses 5:21-22, RVR1960).

[🧩 Abrir la explicación interactiva de S10](../interactivo/s10/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

La pantalla de productos ya guarda en base de datos, pero se deja engañar: acepta precios negativos, y el único aviso de error es un texto rojo genérico. Además, con 300 productos, encontrar uno en la tabla es imposible, y elegir una de 40 marcas desplazándose por un combo es desesperante. Hoy pasamos de la validación **manual** a la **declarativa** (anotaciones en el modelo), marcamos cada campo con error, agregamos búsqueda en vivo y combos que se filtran al escribir, y protegemos la eliminación de productos que ya tienen ventas.

### 1.2 Índice

1. Bean Validation (Jakarta Validation): `@NotNull`, `@NotBlank`, `@Positive`, `@PositiveOrZero`, `@Pattern`.
2. `Validator` y `ConstraintViolation`: mostrar cada error en su campo.
3. Objetos relacionados: combos con entidades, reglas de asociación e integridad referencial.
4. Búsqueda en vivo con `FilteredList` y *listeners* (Observer).
5. Patrón **Decorator**: autocompletado en un `ComboBox` existente.
6. Confirmaciones y mensajes de error comprensibles.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Validar** entidades con anotaciones y **comunicar** los errores campo por campo.
- **Gestionar** objetos relacionados con búsqueda, autocompletado y reglas de asociación.

### 1.4 Producto de sesión

Pantalla **Gestionar Productos** con: validación por anotaciones (borde rojo + *tooltip* por campo), filtro en vivo por nombre, categoría o marca, combos de categoría y marca con autocompletado, y eliminación con confirmación que informa si el producto tiene movimientos.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva: clasifica reglas en "anotación del modelo" o "regla del servicio". | Explicación interactiva de S10. |
| Clase presencial | Refactorización: de `if` manuales a anotaciones; luego búsqueda y autocompletado. | Pasos 3.1 a 3.6 de esta guía. |
| Evaluación formativa | Prueba de estrés: el docente intenta "romper" el formulario. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el producto a S/ -4.50

Un cajero escribió por error `-4.50` como precio. El sistema lo aceptó. Durante una semana, cada venta de ese producto **restaba** dinero de la caja. Nadie lo notó hasta el cierre del mes. Validar no es desconfiar del usuario: es proteger al negocio de los errores humanos inevitables.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S7 y S8, ¿dónde estaba la validación del producto? ¿Qué pasaba si otra pantalla también creaba productos?

**Comprensión**

1. ¿Dónde debería vivir la regla "el precio debe ser positivo" para que se cumpla en **todas** las pantallas?
2. ¿Qué debería pasar si intentas eliminar una marca que tiene productos?

### 1.7 Ubicación en el curso

- Unidad: U2 - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.
- Avance del producto en esta sesión: CRUD persistente con validaciones, objetos relacionados y búsqueda.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S7 · JavaFX y MVC"] --> B["S8 · Capas, DI y componentes"]
    B --> C["S9 · JDBC"]
    C --> D["S10 · Validación y búsqueda<br/>(Jakarta Validation, autocompletar)"]
    D --> E["S11 · Cabecera–detalle"]
    E --> F["S12 · Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C done;
    class D today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Flujo de validación al pulsar Guardar**

```mermaid
flowchart TD
    G["Clic en Guardar"] --> F["Armar Producto desde el formulario"]
    F --> V{"validator.validate(producto)"}
    V -- "violaciones vacías" --> S["ps.save / ps.update"] --> T["Toast + listar()"]
    V -- "hay violaciones" --> E["Por cada violación:<br/>borde rojo + tooltip en su campo"]
    E --> FOCO["Foco en el primer campo con error"]
```

### 2.2 Validación declarativa

```java
@NotNull(message = "El precio del producto es obligatorio")
@Positive(message = "El precio del producto debe ser positivo")
private Double pu;
```

Las reglas viven **en el modelo**: cualquier pantalla, servicio o prueba que valide un `Producto` aplica las mismas reglas. El `Validator` (implementado por Hibernate Validator) devuelve un `Set<ConstraintViolation<Producto>>`; cada violación dice **qué campo** (`getPropertyPath()`) y **qué mensaje** (`getMessage()`).

| Anotación | Rechaza |
|---|---|
| `@NotNull` | `null` |
| `@NotBlank` | `null`, `""` y `"   "` (solo texto) |
| `@Positive` / `@PositiveOrZero` | ≤ 0 / < 0 |
| `@Size(min, max)` | longitud fuera de rango |
| `@Pattern(regexp = "\\d{8}|\\d{11}")` | texto que no calza (lo usarás en el DNI/RUC del cliente en S11) |

### 2.3 Reglas de asociación e integridad

- **En el formulario**: un producto **debe** tener categoría, marca y unidad (`@NotNull` en las referencias).
- **En la base de datos**: las FK impiden borrar una categoría con productos o un producto que figura en una venta. Nuestro trabajo es **traducir** ese error técnico en un mensaje comprensible.

### 2.4 `FilteredList`: búsqueda sin volver a consultar

```java
filtrados = new FilteredList<>(listaOriginal, p -> true);   // al inicio, todos
tableView.setItems(filtrados);
txtFiltro.textProperty().addListener((obs, viejo, nuevo) ->
        filtrados.setPredicate(p -> p.getNombre().toLowerCase().contains(nuevo.toLowerCase())));
```

La tabla muestra una **vista filtrada** de la lista original. Cuando cambias el predicado, la tabla se actualiza sola (Observer).

### 2.5 Decorator: autocompletado

`new ComboBoxAutoComplete<>(cbxMarca)` **envuelve** un `ComboBox` que ya existe y le agrega comportamiento (filtrar mientras escribes) **sin heredar de él** ni modificar su clase. Eso es un *Decorator*.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** validar productos con anotaciones y agregar búsqueda, autocompletado y eliminación segura (Producto de la sesión en 1.4).

**Propósito de la actividad:** centralizar las reglas en el modelo y mejorar la experiencia de uso.

**Orientaciones metodológicas:** antes de empezar, anota tres formas de "romper" el formulario actual; al final, comprueba que ninguna funciona.

**Actividades para realizar:**

- **3.1** Agregar Bean Validation al proyecto.
- **3.2** Anotar el modelo `Producto`.
- **3.3** Crear los componentes `ToltipCustom` y `ComboBoxAutoComplete`.
- **3.4** Agregar el filtro a la vista.
- **3.5** Reescribir `ProductoController` con validación, búsqueda y eliminación segura.
- **3.6** Probar.

### 3.1 Agregar Bean Validation al proyecto

- [ ] Crea la rama `s10-validacion-busqueda`.
- [ ] En el `pom.xml`, agrega después de logback:

```xml title="pom.xml (fragmento)"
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
```

??? example "`pom.xml` completo tras S10 (puedes reemplazar el tuyo por este)"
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

`expressly` es el intérprete de expresiones que Hibernate Validator usa para construir los mensajes.

- [ ] Reemplaza `module-info.java`:

```java title="src/main/java/module-info.java" hl_lines="12-13 17-18"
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

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // El modelo se abre a todos: TableView (javafx.base) y Hibernate Validator lo leen por reflexión
    opens pe.edu.upeu.sysventas.model;

    exports pe.edu.upeu.sysventas;
}
```

El paquete `model` ahora se abre **a todos** (`opens ... model;` sin `to`), porque además de `javafx.base`, Hibernate Validator necesita leer sus campos por reflexión.

**Producto del paso:** *Maven → Reload project* sin errores.

### 3.2 Anotar el modelo `Producto`

```java title="src/main/java/pe/edu/upeu/sysventas/model/Producto.java"
package pe.edu.upeu.sysventas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.upeu.sysventas.enums.TipoProducto;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    private Long idProducto;
    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @NotNull(message = "El tipo producto es obligatorio")
    private TipoProducto tipoProducto;

    @NotNull(message = "El precio del producto es obligatorio")
    @Positive(message = "El precio del producto debe ser positivo")
    private Double pu;
    @NotNull(message = "El precio anterior del producto es obligatorio")
    @PositiveOrZero(message = "El precio anterior del producto debe ser positivo o cero")
    private Double puold;
    @NotNull(message = "La utilidad es obligatoria")
    @PositiveOrZero(message = "La utilidad debe ser positiva o cero")
    private Double utilidad;
    @NotNull(message = "El stock del producto es obligatorio")
    @PositiveOrZero(message = "El stock del producto debe ser positivo")
    private Double stock;
    @NotNull(message = "El stock anterior del producto es obligatorio")
    @PositiveOrZero(message = "El stock anterior del producto debe ser positivo")
    private Double stockold;

    @NotNull(message = "La categoria del producto es obligatoria")
    private Categoria idCategoria;
    @NotNull(message = "La marca del producto es obligatoria")
    private Marca idMarca;
    @NotNull(message = "La unidad de medida del producto es obligatoria")
    private UnidMedida idUnidad;
}
```

**Producto del paso:** compila.

### 3.3 Crear los componentes `ToltipCustom` y `ComboBoxAutoComplete`

```java title="src/main/java/pe/edu/upeu/sysventas/components/ToltipCustom.java"
package pe.edu.upeu.sysventas.components;

import javafx.scene.control.Control;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

public class ToltipCustom {
    // -----------------------------------------------------------------------
    //  VALIDACIÓN
    // -----------------------------------------------------------------------
    public static final String ESTILO_ERROR  = "-fx-border-color: #e53935; -fx-border-width: 2px; -fx-border-radius: 3px;";
    public static final String ESTILO_NORMAL = "";

    public void marcarError(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        Tooltip tooltip = new Tooltip("⚠  " + mensaje);
        tooltip.setStyle(
                "-fx-background-color: #b71c1c;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 6 10 6 10;" +
                        "-fx-background-radius: 4;"
        );
        tooltip.setShowDelay(Duration.millis(100));
        tooltip.setHideDelay(Duration.millis(200));
        tooltip.setShowDuration(Duration.seconds(10));
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(300);
        Tooltip.install(campo, tooltip);
    }

    public void limpiarCampo(Control campo) {
        campo.setStyle(ESTILO_NORMAL);
        Tooltip.install(campo, null);
    }
}
```

??? example "Código completo de `ComboBoxAutoComplete.java` (79 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/components/ComboBoxAutoComplete.java"
    package pe.edu.upeu.sysventas.components;

    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;
    import javafx.event.Event;
    import javafx.scene.control.ComboBox;
    import javafx.scene.control.Tooltip;
    import javafx.scene.input.KeyCode;
    import javafx.scene.input.KeyEvent;
    import javafx.stage.Window;

    import java.util.stream.Stream;

    /**
     *
     * Uses a combobox tooltip as the suggestion for auto complete and updates the
     * combo box itens accordingly <br />
     * It does not work with space, space and escape cause the combobox to hide and
     * clean the filter ... Send me a PR if you want it to work with all characters
     * -> It should be a custom controller - I KNOW!
     *
     * @author wsiqueir
     *
     * @param <T>
     */
    public class ComboBoxAutoComplete<T> {

        private ComboBox<T> cmb;
        String filter = "";
        private ObservableList<T> originalItems;

        public ComboBoxAutoComplete(ComboBox<T> cmb) {
            this.cmb = cmb;
            originalItems = FXCollections.observableArrayList(cmb.getItems());
            cmb.setTooltip(new Tooltip());
            cmb.setOnKeyPressed(this::handleOnKeyPressed);
            cmb.setOnHidden(this::handleOnHiding);
        }

        public void handleOnKeyPressed(KeyEvent e) {
            ObservableList<T> filteredList = FXCollections.observableArrayList();
            KeyCode code = e.getCode();

            if (code.isLetterKey()) {
                filter += e.getText();
            }
            if (code == KeyCode.BACK_SPACE && filter.length() > 0) {
                filter = filter.substring(0, filter.length() - 1);
                cmb.getItems().setAll(originalItems);
            }
            if (code == KeyCode.ESCAPE) {
                filter = "";
            }
            if (filter.length() == 0) {
                filteredList = originalItems;
                cmb.getTooltip().hide();
            } else {
                Stream<T> itens = cmb.getItems().stream();
                String txtUsr = filter.toString().toLowerCase();
                itens.filter(el -> el.toString().toLowerCase().contains(txtUsr)).forEach(filteredList::add);
                cmb.getTooltip().setText(txtUsr);
                Window stage = cmb.getScene().getWindow();
                double posX = stage.getX() + cmb.getBoundsInParent().getMinX();
                double posY = stage.getY() + cmb.getBoundsInParent().getMinY();
                cmb.getTooltip().show(stage, posX, posY);
                cmb.show();
            }
            cmb.getItems().setAll(filteredList);
        }

        public void handleOnHiding(Event e) {
            filter = "";
            cmb.getTooltip().hide();
            T s = cmb.getSelectionModel().getSelectedItem();
            cmb.getItems().setAll(originalItems);
            cmb.getSelectionModel().select(s);
        }

    }
    ```

`ComboBoxAutoComplete` es un componente de código abierto (autor indicado en su Javadoc) que reutilizamos: escucha las teclas del combo, arma un filtro y muestra la coincidencia como *tooltip*. Límite conocido: no admite espacios.

**Producto del paso:** compila.

### 3.4 Agregar el filtro a la vista

- [ ] En `main_producto.fxml`, dentro del primer `AnchorPane` (el del título), agrega después del `Label` "Gestionar Productos":

```xml
<Label layoutX="295.0" layoutY="44.0" text="Filtrar Productos" />
<TextField fx:id="txtFiltroDato" layoutX="295.0" layoutY="69.0" />
<Button layoutX="457.0" layoutY="69.0" mnemonicParsing="false" onAction="#buscar" text="Buscar" />
```

??? example "`main_producto.fxml` completo tras S10 (para comparar)"
    ```xml title="src/main/resources/view/main_producto.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.geometry.*?>
    <?import javafx.scene.control.*?>
    <?import javafx.scene.layout.*?>
    <?import javafx.scene.text.*?>

    <AnchorPane fx:id="miContenedor" xmlns="http://javafx.com/javafx/17.0.12" xmlns:fx="http://javafx.com/fxml/1" fx:controller="pe.edu.upeu.sysventas.controller.ProductoController">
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
                      <Label layoutX="295.0" layoutY="44.0" text="Filtrar Productos" />
                      <TextField fx:id="txtFiltroDato" layoutX="295.0" layoutY="69.0" />
                      <Button layoutX="457.0" layoutY="69.0" mnemonicParsing="false" onAction="#buscar" text="Buscar" />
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

**Producto del paso:** el FXML abre en Scene Builder con el filtro arriba a la derecha del título.

### 3.5 Reescribir `ProductoController` con validación, búsqueda y eliminación segura

```java title="src/main/java/pe/edu/upeu/sysventas/controller/ProductoController.java"
package pe.edu.upeu.sysventas.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.ColumnInfo;
import pe.edu.upeu.sysventas.components.ComboBoxAutoComplete;
import pe.edu.upeu.sysventas.components.TableViewHelper;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.components.ToltipCustom;
import pe.edu.upeu.sysventas.dto.ComboBoxOption;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.service.ICategoriaService;
import pe.edu.upeu.sysventas.service.IMarcaService;
import pe.edu.upeu.sysventas.service.IProductoService;
import pe.edu.upeu.sysventas.service.IUnidadMedidaService;


import java.util.*;
import java.util.function.Consumer;

@RequiredArgsConstructor
public class ProductoController {
    private final IMarcaService ms;
    private final ICategoriaService cs;
    private final IProductoService ps;
    private final IUnidadMedidaService ums;

    @FXML ComboBox<ComboBoxOption> cbxTipoProducto;
    @FXML ComboBox<ComboBoxOption> cbxCategoria, cbxMarca, cbxUnidadMedida;
    @FXML TextField txtNombreProducto, txtPUnit,
            txtPUnitOld, txtUtilidad, txtStock, txtStockOld, txtFiltroDato;

    @FXML private TableView<Producto> tableView;
    private final ObservableList<Producto> listarProducto = FXCollections.observableArrayList();
    private FilteredList<Producto> filtrados;

    Producto formulario;
    Long idProductoCE = 0L;

    @FXML Label lbnMsg;
    @FXML private AnchorPane miContenedor;
    Stage stage;
    private Validator validator;
    private final ToltipCustom ttc=new ToltipCustom();


    @FXML
    public void initialize(){
        cbxTipoProducto.getItems().addAll(ps.listarTipoProducto());

        cbxCategoria.getItems().addAll(cs.lisCategoria());
        cbxMarca.getItems().addAll(ms.listarCombobox());
        cbxUnidadMedida.getItems().addAll(ums.listarCombobox());
        // Decorator: agrega búsqueda por teclado a un ComboBox existente sin heredar de él
        new ComboBoxAutoComplete<>(cbxCategoria);
        new ComboBoxAutoComplete<>(cbxMarca);

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        TableViewHelper<Producto> tableViewHelper=new TableViewHelper<>();
        LinkedHashMap<String, ColumnInfo> columns=new LinkedHashMap<>();
        columns.put("ID Prod.", new ColumnInfo("idProducto", 60.0));
        columns.put("Tipo Producto", new ColumnInfo("tipoProducto", 150.0));
        columns.put("Nombre", new ColumnInfo("nombre", 200.0));
        columns.put("P. Unitario", new ColumnInfo("pu", 150.0));
        columns.put("Utilidad", new ColumnInfo("utilidad", 100.0));
        columns.put("Marca", new ColumnInfo("idMarca.nombre", 200.0));
        columns.put("Categoria", new ColumnInfo("idCategoria.nombre", 200.0));

        Consumer<Producto> updateAction= p->{
            editForm(p);
            idProductoCE=p.getIdProducto();
        };
        Consumer<Producto> deleteAction= p->{
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar el producto " + p.getNombre() + "?", ButtonType.YES, ButtonType.NO);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
            try {
                ps.delete(p.getIdProducto());
            } catch (RuntimeException e) {          // p. ej. el producto ya figura en una venta (FK)
                lbnMsg.setText("No se puede eliminar: el producto tiene movimientos");
                return;
            }
            Stage stage = (Stage) miContenedor.getScene().getWindow();
            double w = stage.getWidth() / 1.5, h = stage.getHeight() / 2;
            Toast.showToast(stage, "Se eliminó correctamente!!", 2000, w, h);
            listar();
        };

        tableViewHelper.addColumnsInOrderWithSize(tableView, columns,
                updateAction, deleteAction);
        tableView.setTableMenuButtonVisible(true);

        // Búsqueda en vivo: la tabla muestra una vista filtrada de la lista original.
        filtrados = new FilteredList<>(listarProducto, p -> true);
        tableView.setItems(filtrados);
        txtFiltroDato.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));
        listar();
    }

    public void listar(){
        listarProducto.setAll(ps.findAll());   // la FilteredList se actualiza sola (Observer)
    }

    private void filtrar(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(p -> t.isEmpty()
                || p.getNombre().toLowerCase().contains(t)
                || p.getIdCategoria().getNombre().toLowerCase().contains(t)
                || p.getIdMarca().getNombre().toLowerCase().contains(t));
    }

    @FXML
    public void buscar() {
        filtrar(txtFiltroDato.getText());
    }
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void validarFormulario() {
        formulario = new Producto();
        formulario.setNombre(txtNombreProducto.getText());
        formulario.setPu(parseDoubleSafe(txtPUnit.getText()));
        formulario.setPuold(parseDoubleSafe(txtPUnitOld.getText()));
        formulario.setUtilidad(parseDoubleSafe(txtUtilidad.getText()));
        formulario.setStock(parseDoubleSafe(txtStock.getText()));
        formulario.setStockold(parseDoubleSafe(txtStockOld.getText()));

        String idxTP = cbxTipoProducto.getSelectionModel().getSelectedItem() == null ? ""
                : cbxTipoProducto.getSelectionModel().getSelectedItem().getKey();
        formulario.setTipoProducto(idxTP.equals("") ? null : TipoProducto.valueOf(idxTP));

        String idxM = cbxMarca.getSelectionModel().getSelectedItem() == null ? "0"
                : cbxMarca.getSelectionModel().getSelectedItem().getKey();
        formulario.setIdMarca(idxM.equals("0") ? null : ms.findById(Long.parseLong(idxM)));

        String idxC = cbxCategoria.getSelectionModel().getSelectedItem() == null ? "0"
                : cbxCategoria.getSelectionModel().getSelectedItem().getKey();
        formulario.setIdCategoria(idxC.equals("0") ? null : cs.findById(Long.parseLong(idxC)));

        String idxUM = cbxUnidadMedida.getSelectionModel().getSelectedItem() == null ? "0"
                : cbxUnidadMedida.getSelectionModel().getSelectedItem().getKey();
        formulario.setIdUnidad(idxUM.equals("0") ? null : ums.findById(Long.parseLong(idxUM)));

        Set<ConstraintViolation<Producto>> violaciones = validator.validate(formulario);
        List<ConstraintViolation<Producto>> violacionesOrdenadas = violaciones.stream()
                .sorted(Comparator.comparing(v -> v.getPropertyPath().toString())).toList();

        if (violacionesOrdenadas.isEmpty()) {
            procesarFormulario();

        } else {
            mostrarErroresValidacion(violacionesOrdenadas);
        }

    }

    private void mostrarErroresValidacion(List<ConstraintViolation<Producto>> violaciones) {
        limpiarError();
        Map<String, Control> campos = new LinkedHashMap<>();
        campos.put("nombre", txtNombreProducto);
        campos.put("tipoProducto", cbxTipoProducto);
        campos.put("pu", txtPUnit);
        campos.put("puold", txtPUnitOld);
        campos.put("utilidad", txtUtilidad);
        campos.put("stock", txtStock);
        campos.put("stockold", txtStockOld);
        campos.put("idMarca", cbxMarca);
        campos.put("idCategoria", cbxCategoria);
        campos.put("idUnidad", cbxUnidadMedida);

        LinkedHashMap<String, String> erroresOrdenados = new LinkedHashMap<>();
        final Control[] primerCtrl = {null};
        for (String campo : campos.keySet()) {
            violaciones.stream()
                    .filter(v -> v.getPropertyPath().toString().equals(campo))
                    .findFirst().ifPresent(v -> {

                        erroresOrdenados.put(campo, v.getMessage());

                        Control c = campos.get(campo);
                        if (c != null && !c.getStyleClass().contains("text-field-error")){
                            //c.getStyleClass().add("text-field-error");
                            if (c != null) ttc.marcarError(c, v.getMessage().trim());
                        }
                        if (primerCtrl[0] == null) primerCtrl[0] = c;
                    });
        }
        if (!erroresOrdenados.isEmpty()) {
            lbnMsg.setText(erroresOrdenados.entrySet().iterator().next().getValue());
            lbnMsg.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
            if (primerCtrl[0] != null) Platform.runLater(primerCtrl[0]::requestFocus);
        }
    }

    private void procesarFormulario() {
        lbnMsg.setText("Formulario válido");
        lbnMsg.setStyle("-fx-text-fill: green; -fx-font-size: 16px;");
        Stage stage = (Stage) miContenedor.getScene().getWindow();

        limpiarError();
        double w = stage.getWidth() / 1.5, h = stage.getHeight() / 2;
        if (idProductoCE > 0L) {
            formulario.setIdProducto(idProductoCE);
            ps.update(idProductoCE, formulario);
            Toast.showToast(stage, "Se actualizó correctamente!!", 2000, w, h);
        } else {
            ps.save(formulario);
            Toast.showToast(stage, "Se guardó correctamente!!", 2000, w, h);
        }
        clearForm(); listar();
    }

    private double parseDoubleSafe(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try { return Double.parseDouble(value.trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }


    public void editForm(Producto producto) {
        txtNombreProducto.setText(producto.getNombre());

        txtPUnit.setText(producto.getPu().toString());
        txtPUnitOld.setText(producto.getPuold().toString());
        txtUtilidad.setText(producto.getUtilidad().toString());
        txtStock.setText(producto.getStock().toString());
        txtStockOld.setText(producto.getStockold().toString());

        cbxTipoProducto.getSelectionModel().select(
                cbxTipoProducto.getItems().stream()
                        .filter(m -> m.getKey().equals(producto.getTipoProducto().name()))
                        .findFirst().orElse(null));

        cbxMarca.getSelectionModel().select(
                cbxMarca.getItems().stream()
                        .filter(m -> Long.parseLong(m.getKey()) == producto.getIdMarca().getIdMarca())
                        .findFirst().orElse(null));
        cbxCategoria.getSelectionModel().select(
                cbxCategoria.getItems().stream()
                        .filter(c -> Long.parseLong(c.getKey()) == producto.getIdCategoria().getIdCategoria())
                        .findFirst().orElse(null));
        cbxUnidadMedida.getSelectionModel().select(
                cbxUnidadMedida.getItems().stream()
                        .filter(u -> Long.parseLong(u.getKey()) == producto.getIdUnidad().getIdUnidad())
                        .findFirst().orElse(null));
        idProductoCE = producto.getIdProducto();
        limpiarError();
    }

    public void limpiarError() {
        List.of(txtNombreProducto,
                        cbxTipoProducto,
                        txtPUnit, txtPUnitOld, txtUtilidad,
                        txtStock, txtStockOld, cbxMarca, cbxCategoria, cbxUnidadMedida)
                .forEach(c -> {c.getStyleClass().remove("text-field-error");
                    ttc.limpiarCampo(c);
                });
    }

    @FXML
    public void clearForm() {
        txtNombreProducto.clear();
        cbxTipoProducto.getSelectionModel().clearSelection();
        txtPUnit.clear(); txtPUnitOld.clear();
        txtUtilidad.clear(); txtStock.clear(); txtStockOld.clear();
        cbxMarca.getSelectionModel().clearSelection();
        cbxCategoria.getSelectionModel().clearSelection();
        cbxUnidadMedida.getSelectionModel().clearSelection();
        idProductoCE = 0L;
        limpiarError();
    }


}
```

Lee el controlador en cuatro bloques:

1. **`initialize()`**: combos + decoradores de autocompletado, crea el `Validator`, configura la tabla (con confirmación y `try/catch` en `deleteAction`) y conecta la `FilteredList` al campo de filtro.
2. **`filtrar()` / `buscar()`**: cambian el predicado de la `FilteredList`.
3. **`validarFormulario()`**: arma el `Producto`, lo valida y decide entre `procesarFormulario()` (guardar) o `mostrarErroresValidacion()`.
4. **`mostrarErroresValidacion()`**: un mapa `nombre de atributo → control` permite marcar el campo exacto de cada violación, en el orden del formulario, y poner el foco en el primero.

**Producto del paso:** compila.

### 3.6 Probar

- [ ] Ejecuta `App` → *Archivo → Producto* y prueba:
    1. Guardar con el formulario vacío → varios campos con borde rojo; al pasar el mouse, el *tooltip* explica el error; el foco va al primero.
    2. Precio `-4.50` → "El precio del producto debe ser positivo".
    3. Completa bien todo → "Formulario válido" y *toast* de guardado; los bordes rojos desaparecen.
    4. Escribe `glo` en el filtro → solo productos cuyo nombre, categoría o marca contienen "glo".
    5. En el combo Marca, con el foco en él, escribe `cos` → se filtra a *Costeño*.
    6. Elimina un producto → aparece la confirmación; con *No* no pasa nada; con *Sí* se elimina.

**Producto del paso:** las seis pruebas se comportan como se describe.

**Evidencia de aprendizaje:** validación declarativa por campo, búsqueda en vivo, autocompletado y eliminación segura (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `HV000183: Unable to initialize 'jakarta.el.ExpressionFactory'` | Falta `expressly`. | Agrega la dependencia. |
| `module ... does not open pe.edu.upeu.sysventas.model to module org.hibernate.validator` | El `opens` sigue restringido a `javafx.base`. | `opens pe.edu.upeu.sysventas.model;` |
| No se valida nada | Validas un objeto distinto al que armaste, o falta la anotación. | Revisa `validator.validate(formulario)`. |
| El filtro no hace nada | La tabla sigue enlazada a la lista original. | `tableView.setItems(filtrados)`. |
| El borde rojo no se quita | No se llamó a `limpiarError()`. | Llámalo al inicio de `mostrarErroresValidacion` y en `procesarFormulario`. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega `@Size(max = 40)` al nombre del producto (la columna en la base es `VARCHAR(40)`) y prueba con un nombre largo.

    ??? success "Solución"
        ```java
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 40, message = "El nombre admite como máximo 40 caracteres")
        private String nombre;
        ```

=== "🥈 Intermedio"
    Agrega una regla **entre campos**: el stock anterior no puede ser mayor que el stock actual al registrar. ¿Puede expresarse con una anotación de campo? ¿Dónde la pondrías?

    ??? tip "Pista"
        No con anotaciones de campo (cada una ve un solo atributo). Opciones: un método anotado con `@AssertTrue` en el modelo (`public boolean isStockCoherente()`) o una validación en el servicio.

=== "🥇 Avanzado"
    Haz que el servicio (no el controlador) traduzca el error de integridad referencial: crea `ReglaNegocioException` y lánzala desde `ProductoServiceImp.delete` cuando la causa sea una violación de FK (SQLState `23503`).

    ??? success "Discusión"
        Recorre la cadena `e.getCause()` hasta encontrar una `SQLException` y compara `getSQLState()`. Así **cualquier** pantalla que elimine productos recibe el mismo mensaje de negocio, y el controlador solo muestra `e.getMessage()`.

### ✅ Autoevaluación

??? question "1. ¿Qué ventaja tiene validar con anotaciones en el modelo?"
    Las reglas se definen una vez y se aplican en cualquier capa o pantalla que valide el objeto.

??? question "2. ¿Qué información trae una `ConstraintViolation`?"
    El campo (`getPropertyPath()`), el mensaje (`getMessage()`) y el valor inválido (`getInvalidValue()`).

??? question "3. ¿Por qué la `FilteredList` no vuelve a consultar la base de datos?"
    Porque filtra en memoria una vista de la lista ya cargada; solo cambia el predicado.

??? question "4. ¿Por qué `ComboBoxAutoComplete` es un Decorator?"
    Porque agrega comportamiento a un objeto existente envolviéndolo, sin heredar ni modificar su clase.

??? question "5. ¿Qué protege la base de datos cuando eliminas un producto con ventas?"
    La FK de `venta_detalle` hacia `producto`: la operación falla y el controlador muestra un mensaje comprensible.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Anota con Bean Validation las entidades de tu proyecto (al menos 6 reglas distintas, una con `@Pattern`).
2. Muestra los errores campo por campo en tus formularios.
3. Agrega búsqueda en vivo con `FilteredList` en tu pantalla principal y autocompletado en al menos un combo.
4. Protege la eliminación de una entidad relacionada y muestra un mensaje de negocio.

### 4.2 Propósito

Cumplir el criterio de la unidad: *implementa un CRUD persistente con formularios, tablas, eventos, validaciones y manejo de errores; gestiona objetos relacionados y sus reglas de asociación*.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S10_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué reglas de tu dominio pusiste en anotaciones y cuáles tuvieron que ir en el servicio? ¿Por qué?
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
- Hay al menos 6 reglas declarativas y los errores se muestran por campo.
- Hay búsqueda en vivo y un combo con autocompletado.
- Eliminar una entidad relacionada muestra un mensaje de negocio, no una traza técnica.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Agrega en vivo una regla nueva a una entidad: ¿cuántos archivos tocaste?
2. ¿Qué pasa con la `FilteredList` cuando llamas a `listar()`?
3. Muestra el mensaje que ve el usuario al eliminar una entidad con dependencias y el error técnico que lo origina.

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. CRUD persistente con formularios, tablas, eventos, validaciones y manejo de errores | 35 | Validación declarativa con errores por campo y mensajes comprensibles. | Validación declarativa con mensaje general. | Validación manual. | Sin validación. | |
| 2. Objetos relacionados y reglas de asociación | 30 | Combos de entidades, reglas de asociación y protección de integridad. | Combos sin protección al eliminar. | Relación por id escrito a mano. | Sin relaciones. | |
| 3. Búsqueda y experiencia de uso | 20 | Filtro en vivo y autocompletado. | Solo uno de los dos. | Búsqueda con botón que recarga todo. | Sin búsqueda. | |
| 4. Justificación de reglas (modelo vs. servicio)* | 15 | Argumentada con ejemplos. | Mencionada. | Confusa. | No presenta. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Crea una **anotación de validación propia** (`@RucValido`) con su `ConstraintValidator` que verifique el dígito de control del RUC.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** las anotaciones de Bean Validation llevan las reglas al modelo; el `Validator` entrega violaciones que mostramos por campo; `FilteredList` filtra en vivo; el Decorator agrega autocompletado sin herencia; las FK protegen la integridad y el controlador traduce sus errores.

**Dinámica participativa:** "Rompe el formulario": un voluntario intenta guardar datos inválidos en la app de un compañero.

**Metacognición:** ¿qué regla de tu dominio no habías considerado hasta hoy?

**Proyección:** en **S11** construimos el corazón del sistema: **la venta**, con cabecera (cliente, comprobante, totales) y detalle (productos del carrito), cálculo de IGV con `BigDecimal` y una transacción que descuenta stock.

## Bibliografía

- Jakarta EE. (2022). *Jakarta Validation 3.0 Specification*. https://jakarta.ee/specifications/bean-validation/
- Hibernate. (2024). *Hibernate Validator 8 Reference Guide*. https://hibernate.org/validator/documentation/
- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns*. Addison-Wesley. (Decorator, Observer).
- Nielsen, J. (1994). *10 usability heuristics for user interface design*. Nielsen Norman Group.
