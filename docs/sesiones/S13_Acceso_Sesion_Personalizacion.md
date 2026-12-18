# S13 - Control de acceso, sesión y personalización

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Sobre toda cosa guardada, guarda tu corazón; porque de él mana la vida» (Proverbios 4:23, RVR1960).

[🧩 Abrir la explicación interactiva de S13](../interactivo/s13/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Hoy cualquiera que abra `SysVentas` puede vender, cambiar precios o borrar productos, y todas las ventas quedan a nombre de un usuario "simulado". Un sistema real necesita saber **quién** está frente a la pantalla y **qué puede hacer**. En esta sesión agregamos inicio de sesión con contraseñas protegidas por *hash*, una sesión activa que se asocia a cada venta, un menú que cambia según el **perfil** del usuario, y preferencias que el sistema recuerda: tema visual e idioma.

### 1.2 Índice

1. Autenticación y autorización: dos preguntas distintas.
2. Contraseñas: por qué nunca en texto plano; *hash* + sal (SHA-256) y comparación en tiempo constante.
3. Sesión activa con Singleton (`SessionManager`) y cierre de sesión.
4. Menú dinámico por perfil (Root, Administrador, Reporte).
5. Internacionalización (i18n) con archivos `.properties`.
6. Preferencias persistentes con `java.util.prefs` y temas CSS.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** control de acceso, sesión activa y asociación del usuario con las operaciones realizadas.
- **Personalizar** la aplicación según el perfil y las preferencias del usuario.

### 1.4 Producto de sesión

`SysVentas` que arranca en una pantalla de **login** (usuario `admin`, clave `admin123`), construye el menú según el perfil, registra las ventas a nombre del usuario autenticado, permite **cerrar sesión**, y recuerda el tema visual y el idioma (español, inglés, francés) entre ejecuciones.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva: laboratorio de *hash* (misma clave, distinta sal). | Explicación interactiva de S13. |
| Clase presencial | Construcción guiada: seguridad primero, personalización después. | Pasos 3.1 a 3.8 de esta guía. |
| Evaluación formativa | Prueba cruzada: un compañero intenta usar tu sistema sin credenciales. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la tabla de usuarios filtrada

En una filtración real de una red social se publicaron millones de contraseñas guardadas **en texto plano**. Como mucha gente repite su clave, los atacantes entraron también a correos y bancos de esas personas. Si las claves hubieran estado protegidas con *hash* y sal, la base robada habría sido casi inútil.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S11, ¿de dónde salía el usuario que se guardaba en cada venta?

**Comprensión**

1. Si el sistema no guarda tu contraseña, ¿cómo puede saber si la escribiste bien?
2. ¿Por qué un cajero no debería ver la opción de editar precios?

### 1.7 Ubicación en el curso

- Unidad: U3 - Proyecto Integrador de Aplicación de Escritorio.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: sistema funcional orientado a objetos integrado para un proceso de negocio.
- Avance del producto en esta sesión: control de acceso, sesión y personalización.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S13 · Acceso, sesión y personalización<br/>(login, perfiles, i18n, temas)"] --> B["S14 · Comprobantes, reportes y distribución<br/>(PDF, impresión, instalador)"]
    B --> C["S15 · Evaluación U3"]
    C --> D["S16 · Continuación de la evaluación"]
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Del login al menú por perfil**

```mermaid
sequenceDiagram
    actor U as Usuario
    participant L as LoginController
    participant S as UsuarioServiceImp
    participant R as UsuarioRepository
    participant P as PasswordUtil
    participant SM as SessionManager
    participant M as MainguiController
    U->>L: usuario + clave
    L->>S: loginUsuario(usuario, clave)
    S->>R: buscarUsuario(usuario)
    R-->>S: Usuario (clave = "sal$hash")
    S->>P: verificar(clave, "sal$hash")
    P-->>S: true / false
    S-->>L: Optional<Usuario>
    L->>SM: setUserId / setUserName / setUserPerfil
    L->>M: abrir maingui.fxml
    M->>M: graficarMenus() según perfil e idioma
```

### 2.2 Autenticación y autorización

- **Autenticación**: ¿eres quien dices ser? → login.
- **Autorización**: ¿qué puedes hacer? → menú según perfil.

**Tabla 2. Perfiles y accesos**

| Perfil | Producto | Clientes | Venta | Cerrar sesión |
|---|:---:|:---:|:---:|:---:|
| Root | ✅ | ✅ | ✅ | ✅ |
| Administrador | ✅ | ✅ | ❌ | ✅ |
| Reporte | ❌ | ✅ | ❌ | ✅ |

### 2.3 Contraseñas con *hash* y sal

```text
guardar("admin123")
  sal   = 16 bytes aleatorios              → "VUZuLTsV6qF/zWBfSO8F2w=="
  hash  = SHA-256(sal + "admin123")        → "27BAg6Hoe5HVQiKv5Rs..."
  en BD = sal + "$" + hash

verificar("admin123", "sal$hash")
  recalcula SHA-256(sal + "admin123") y compara con hash
```

- Un *hash* es de **una sola vía**: no se puede "desencriptar".
- La **sal** hace que dos usuarios con la misma clave tengan valores distintos en la base.
- `MessageDigest.isEqual` compara en **tiempo constante**: no revela cuántos caracteres coinciden.
- La clave **nunca** viaja en el SQL: se busca por usuario y se verifica en Java.
- El mensaje de error no dice si falló el usuario o la clave.

!!! info "En producción"
    SHA-256 es rápido, y para contraseñas se prefieren algoritmos **lentos a propósito** (bcrypt, scrypt, Argon2). Usamos SHA-256 con sal para entender la idea sin agregar dependencias.

### 2.4 Sesión, i18n y preferencias

- `SessionManager` (Singleton de S11) ahora se llena en el login y se vacía con `cerrarSesion()`. Antes de abrir cualquier pantalla, el menú verifica `haySesion()`.
- **i18n**: los textos del menú no están en el código; se leen de `i18n/idiomas-es.properties`, `-en` o `-fr` según la preferencia.
- **Preferencias**: `Preferences.userRoot()` guarda pares clave–valor en el perfil del usuario del sistema operativo (en Windows, en el registro). `ESTILOX` guarda el tema e `IDIOMAX` el idioma.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** proteger el acceso a `SysVentas` y personalizar la experiencia (Producto de la sesión en 1.4).

**Propósito de la actividad:** asociar cada operación a un usuario autenticado y autorizado.

**Orientaciones metodológicas:** al terminar el paso 3.4, abre la base de datos (consola H2 o un `SELECT` de prueba) y comprueba que la columna `clave` no contiene `admin123`.

**Actividades para realizar:**

- **3.1** Agregar `java.prefs` al módulo y copiar los recursos.
- **3.2** Crear `PasswordUtil`.
- **3.3** Agregar el login al servicio de usuarios.
- **3.4** Crear la pantalla de login.
- **3.5** Crear el menú dinámico por perfil.
- **3.6** Crear la carga de idiomas (`UtilsX`).
- **3.7** Reescribir `MainguiController` y la vista principal.
- **3.8** Registrar en el contenedor, arrancar en el login y probar.

### 3.1 Agregar `java.prefs` al módulo y copiar los recursos

- [ ] Crea la rama `s13-acceso-sesion`.

```java title="src/main/java/module-info.java" hl_lines="18-19"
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

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // El modelo se abre a todos: TableView (javafx.base) y Hibernate Validator lo leen por reflexión
    opens pe.edu.upeu.sysventas.model;

    exports pe.edu.upeu.sysventas;
}
```

- [ ] Del zip de recursos copia a `src/main/resources/`:
    - `css/estilo-oscuro.css`, `estilo-azul.css`, `estilo-verde.css`, `estilo-rosado.css` (temas).
    - La carpeta `i18n/` con `idiomas-es.properties`, `idiomas-en.properties` e `idiomas-fr.properties`.

```properties title="src/main/resources/i18n/idiomas-es.properties"
# Textos del menú en español (UTF-8)
menu.nombre.principal=Principal
menuitem.nombre.salir=Cerrar sesión
menu.nombre.producto=Producto
menuitem.nombre.producto=Adm. Producto
menu.nombre.venta=Venta
menuitem.nombre.cliente=Reg. Cliente
menuitem.nombre.venta=Reg. Venta
menu.nombre.reporte=Reporte
menuitem.nombre.reporte=Reportes
menu.nombre.estilo=Cambiar estilo
menu.nombre.idioma=Idioma
```

??? example "Inglés y francés"
    ```properties title="src/main/resources/i18n/idiomas-en.properties"
    # Menu texts in English
    menu.nombre.principal=Home
    menuitem.nombre.salir=Log out
    menu.nombre.producto=Product
    menuitem.nombre.producto=Product Admin
    menu.nombre.venta=Sale
    menuitem.nombre.cliente=Customers
    menuitem.nombre.venta=New Sale
    menu.nombre.reporte=Report
    menuitem.nombre.reporte=Reports
    menu.nombre.estilo=Change style
    menu.nombre.idioma=Language
    ```

    ```properties title="src/main/resources/i18n/idiomas-fr.properties"
    # Textes du menu en français (UTF-8)
    menu.nombre.principal=Accueil
    menuitem.nombre.salir=Se déconnecter
    menu.nombre.producto=Produit
    menuitem.nombre.producto=Gestion des produits
    menu.nombre.venta=Vente
    menuitem.nombre.cliente=Clients
    menuitem.nombre.venta=Nouvelle vente
    menu.nombre.reporte=Rapport
    menuitem.nombre.reporte=Rapports
    menu.nombre.estilo=Changer le style
    menu.nombre.idioma=Langue
    ```

**Producto del paso:** compila; los recursos están en su lugar.

### 3.2 Crear `PasswordUtil`

```java title="src/main/java/pe/edu/upeu/sysventas/utils/PasswordUtil.java"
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
```

- [ ] Ejecuta su `main` con el argumento `admin123` dos veces: obtendrás **dos valores distintos** (sal aleatoria), y ambos verifican correctamente.
- [ ] El usuario semilla de `schema_sv.sql` ya trae su clave con *hash* (desde S9). Compruébalo:

```sql
MERGE INTO usuario (usuario, clave, estado, id_perfil) KEY (usuario) VALUES
    -- clave: admin123 (guardada como hash "sal$sha256", ver PasswordUtil)
    ('admin', 'VUZuLTsV6qF/zWBfSO8F2w==$27BAg6Hoe5HVQiKv5RsO1ydL7s1B9XTg1U7IqwmZnUI=', 'ACTIVO', ...
```

**Producto del paso:** compila.

### 3.3 Agregar el login al servicio de usuarios

```java title="src/main/java/pe/edu/upeu/sysventas/service/IUsuarioService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.model.Usuario;

import java.util.Optional;

public interface IUsuarioService extends ICrudGenericoService<Usuario, Long>{
    Optional<Usuario> loginUsuario(String usuario, String clave);
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/UsuarioServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import pe.edu.upeu.sysventas.model.Usuario;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.UsuarioRepository;
import pe.edu.upeu.sysventas.service.IUsuarioService;
import pe.edu.upeu.sysventas.utils.PasswordUtil;

import java.util.Optional;

public class UsuarioServiceImp extends CrudGenericoServiceImp<Usuario,Long> implements IUsuarioService {
    private final UsuarioRepository repo;

    public UsuarioServiceImp(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    protected ICrudGenericoRepository<Usuario, Long> getRepo() {
        return repo;
    }

    /** Al registrar un usuario se guarda el hash, no la clave. */
    @Override
    public Usuario save(Usuario u) {
        u.setClave(PasswordUtil.hashear(u.getClave()));
        return super.save(u);
    }

    @Override
    public Optional<Usuario> loginUsuario(String usuario, String clave) {
        // Se busca por nombre de usuario y se verifica el hash en Java (la clave nunca viaja en el SQL).
        return repo.buscarUsuario(usuario)
                .filter(u -> "ACTIVO".equals(u.getEstado()))
                .filter(u -> PasswordUtil.verificar(clave, u.getClave()));
    }


}
```

El repositorio ya tiene `buscarUsuario(usuario)` (con `JOIN` al perfil):

??? example "Código completo de `UsuarioRepository.java` (71 líneas): clic para desplegar"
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

**Producto del paso:** compila.

### 3.4 Crear la pantalla de login

??? example "Código completo de `login.fxml` (109 líneas): clic para desplegar"
    ```xml title="src/main/resources/view/login.fxml"
    <?xml version="1.0" encoding="UTF-8"?>

    <?import javafx.geometry.*?>
    <?import javafx.scene.control.*?>
    <?import javafx.scene.image.*?>
    <?import javafx.scene.layout.*?>
    <?import javafx.scene.shape.*?>
    <?import javafx.scene.text.*?>

    <AnchorPane xmlns="http://javafx.com/javafx/17.0.12" xmlns:fx="http://javafx.com/fxml/1" fx:controller="pe.edu.upeu.sysventas.controller.LoginController">
       <children>
          <VBox layoutX="14.0" layoutY="14.0" AnchorPane.bottomAnchor="5.0" AnchorPane.leftAnchor="5.0" AnchorPane.rightAnchor="5.0" AnchorPane.topAnchor="5.0">
             <children>
                <AnchorPane>
                   <children>
                      <Circle fill="#ff541f" layoutX="42.0" layoutY="28.0" radius="20.0" stroke="BLACK" strokeType="INSIDE" AnchorPane.topAnchor="10.0" />
                      <Circle fill="#1fff33" layoutX="93.0" layoutY="30.0" radius="20.0" stroke="BLACK" strokeType="INSIDE" />
                      <Circle fill="DODGERBLUE" layoutX="142.0" layoutY="30.0" radius="20.0" stroke="BLACK" strokeType="INSIDE" />
                      <Label layoutX="206.0" layoutY="13.0" text="Login SysVentas">
                         <font>
                            <Font name="System Bold" size="18.0" />
                         </font>
                         <padding>
                            <Insets right="10.0" />
                         </padding>
                      </Label>
                   </children>
                   <VBox.margin>
                      <Insets />
                   </VBox.margin>
                   <padding>
                      <Insets bottom="5.0" />
                   </padding>
                </AnchorPane>
                <AnchorPane>
                   <children>
                      <ImageView fitHeight="150.0" fitWidth="200.0" layoutX="102.0" layoutY="16.0" pickOnBounds="true" preserveRatio="true" AnchorPane.bottomAnchor="14.0" AnchorPane.topAnchor="16.0">
                         <image>
                            <Image url="@../img/secrecy-icon.png" />
                         </image>
                      </ImageView>
                   </children>
                </AnchorPane>
                <GridPane vgap="10.0">
                  <columnConstraints>
                    <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                    <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                  </columnConstraints>
                  <rowConstraints>
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                    <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                  </rowConstraints>
                   <children>
                      <AnchorPane maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" style="-fx-border-radius: 3; -fx-border-color: #b5abd1;" GridPane.columnSpan="2147483647">
                         <children>
                            <Label layoutX="77.0" layoutY="8.0" text="Usuario" />
                            <TextField fx:id="usuario" layoutX="140.0" layoutY="4.0" />
                         </children>
                         <padding>
                            <Insets bottom="5.0" />
                         </padding>
                         <GridPane.margin>
                            <Insets left="5.0" right="5.0" />
                         </GridPane.margin>
                      </AnchorPane>
                      <AnchorPane maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" style="-fx-border-radius: 3; -fx-border-color: #b5abd1;" GridPane.columnSpan="2147483647" GridPane.rowIndex="1">
                         <children>
                            <Label layoutX="75.0" layoutY="6.0" text="Clave" />
                            <PasswordField fx:id="clave" layoutX="140.0" layoutY="3.0" prefHeight="22.0" prefWidth="149.0">
                               <padding>
                                  <Insets bottom="5.0" />
                               </padding>
                            </PasswordField>
                         </children>
                         <GridPane.margin>
                            <Insets left="5.0" right="5.0" />
                         </GridPane.margin>
                      </AnchorPane>
                   </children>
                </GridPane>
                <AnchorPane>
                   <children>
                      <GridPane layoutX="14.0" layoutY="14.0" AnchorPane.bottomAnchor="5.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="5.0">
                        <columnConstraints>
                          <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                          <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0" />
                        </columnConstraints>
                        <rowConstraints>
                          <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES" />
                        </rowConstraints>
                         <children>
                            <Button maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#login" text="Ingresar">
                               <GridPane.margin>
                                  <Insets left="5.0" right="5.0" />
                               </GridPane.margin>
                            </Button>
                            <Button maxHeight="1.7976931348623157E308" maxWidth="1.7976931348623157E308" mnemonicParsing="false" onAction="#logout" text="Cerrar" GridPane.columnIndex="1">
                               <GridPane.margin>
                                  <Insets left="5.0" right="5.0" />
                               </GridPane.margin>
                            </Button>
                         </children>
                      </GridPane>
                   </children>
                </AnchorPane>
             </children>
          </VBox>
       </children>
    </AnchorPane>
    ```

```java title="src/main/java/pe/edu/upeu/sysventas/controller/LoginController.java"
package pe.edu.upeu.sysventas.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.StageManager;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.model.Usuario;
import pe.edu.upeu.sysventas.service.IUsuarioService;

import java.io.IOException;

/** S13 · Autentica al usuario, guarda la sesión y abre la ventana principal. */
@RequiredArgsConstructor
public class LoginController {

    private final IUsuarioService us;

    @FXML private TextField usuario;
    @FXML private PasswordField clave;

    @FXML
    public void login(ActionEvent e) {
        us.loginUsuario(usuario.getText(), clave.getText())
                .ifPresentOrElse(
                        usu -> abrirMain(e, usu),
                        () -> mensajeError(e, "Usuario o clave incorrectos"));   // no revela cuál falló
    }

    private void mensajeError(ActionEvent e, String msg) {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        double w = stage.getWidth() / 1.5, h = stage.getHeight() / 2;
        Toast.showToast(stage, msg, "#FEA1B6", 2000, w, h);
    }

    private void abrirMain(ActionEvent event, Usuario usu) {
        // 1) Sesión activa: quién es y qué perfil tiene (lo usan el menú y la venta)
        SessionManager sesion = SessionManager.getInstance();
        sesion.setUserId(usu.getIdUsuario());
        sesion.setUserName(usu.getUsuario());
        sesion.setUserPerfil(usu.getIdPerfil().getNombre());

        // 2) Ventana principal, con sus controladores inyectados
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
            fxmlLoader.setControllerFactory(AppContext.getInstance()::getBean);
            Rectangle2D r2d = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(fxmlLoader.load(), r2d.getWidth(), r2d.getHeight() - 50);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("MiMarket · SysVentas");
            stage.setResizable(true);
            stage.setScene(scene);
            stage.setX(r2d.getMinX());
            stage.setY(r2d.getMinY());
            stage.setWidth(r2d.getWidth());
            stage.setHeight(r2d.getHeight());
            StageManager.setPrimaryStage(stage);
            stage.show();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo abrir la ventana principal", ex);
        }
    }

    /** Botón "Salir" del login. stop() de SysVentas cierra el pool de conexiones. */
    @FXML
    public void logout(ActionEvent e) {
        Platform.exit();
    }
}
```

`login()` usa el `Optional` que devuelve el servicio: `ifPresentOrElse(abrir, error)`. `abrirMain` (1) llena la sesión y (2) reemplaza la escena del login por la ventana principal maximizada.

**Producto del paso:** compila.

### 3.5 Crear el menú dinámico por perfil

Cada opción del menú se describe con un objeto (DTO), y un servicio decide cuáles corresponden a cada perfil:

```java title="src/main/java/pe/edu/upeu/sysventas/dto/MenuMenuItenTO.java"
package pe.edu.upeu.sysventas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MenuMenuItenTO {
    String idNombreObj, rutaFile, menunombre, menuitemnombre;
    String nombreTab, tipoTab;
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/IMenuMenuItemDao.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.MenuMenuItenTO;

import java.util.List;
import java.util.Map;
import java.util.Properties;

public interface IMenuMenuItemDao {
    List<MenuMenuItenTO> listaAccesos(String perfil, Properties idioma);
    Map<String, String[]> accesosAutorizados(List<MenuMenuItenTO> accesos);
    int[] contarMenuMunuItem(List<MenuMenuItenTO> data);
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/MenuMenuItemDaoImp.java"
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

        // S14: aquí se agregará el ítem "mireporte" (/view/main_reporte.fxml)

        List<MenuMenuItenTO> accesoReal = new ArrayList<>();

        accesoReal.add(lista.get(0));
        switch (perfil) {
            case "Administrador":
                accesoReal.add(lista.get(1)); // miproducto
                accesoReal.add(lista.get(2)); // micliente
                break;
            case "Root":
                accesoReal = lista;
                break;
            case "Reporte":
                accesoReal.add(lista.get(2)); // micliente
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

- `listaAccesos` arma todas las opciones (con textos del idioma elegido) y filtra según el perfil con un `switch`. Un perfil desconocido solo puede cerrar sesión (**denegar por defecto**).
- `accesosAutorizados` convierte la lista en el mapa `id → {fxml, título, tipo}` que ya conoces de S8.

**Producto del paso:** compila.

### 3.6 Crear la carga de idiomas (`UtilsX`)

```java title="src/main/java/pe/edu/upeu/sysventas/utils/UtilsX.java"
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
```

Lee el archivo desde el *classpath* (no desde una ruta del disco), así funcionará también dentro del instalador de S14. El `InputStreamReader` en UTF-8 garantiza que "sesión" y "Español" se lean bien.

**Producto del paso:** compila.

### 3.7 Reescribir `MainguiController` y la vista principal

- [ ] Reemplaza `maingui.fxml`: el `MenuBar` queda vacío porque lo construye el controlador.

```xml title="src/main/resources/view/maingui.fxml"
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>

<!-- S13 · El MenuBar se construye en MainguiController según el perfil del usuario y el idioma. -->
<BorderPane fx:id="bp" prefHeight="600.0" prefWidth="1100.0" xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1"
            fx:controller="pe.edu.upeu.sysventas.controller.MainguiController">
   <top>
      <MenuBar fx:id="menuBar" />
   </top>
   <center>
      <TabPane fx:id="tabPane" tabClosingPolicy="UNAVAILABLE">
        <tabs>
          <Tab text="Inicio" closable="false" />
        </tabs>
      </TabPane>
   </center>
</BorderPane>
```

```java title="src/main/java/pe/edu/upeu/sysventas/controller/MainguiController.java"
package pe.edu.upeu.sysventas.controller;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.dto.MenuMenuItenTO;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.service.IMenuMenuItemDao;
import pe.edu.upeu.sysventas.utils.UtilsX;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.prefs.Preferences;

@RequiredArgsConstructor
public class MainguiController {

    @FXML private BorderPane bp;
    @FXML private MenuBar menuBar;      // se reemplaza por uno construido según el perfil
    @FXML private TabPane tabPane;

    private final IMenuMenuItemDao mmiDao;
    private Parent parent;
    Stage stage;
    Preferences userPrefs = Preferences.userRoot();
    UtilsX util = new UtilsX();
    Properties myresources = new Properties();
    List<MenuMenuItenTO> lista;

    private final Menu menuEstilo = new Menu("Cambiar Estilo");
    ComboBox<String> comboBoxEstilo = new ComboBox<>(
            FXCollections.observableArrayList(
                    "Estilo por Defecto", "Estilo Oscuro",
                    "Estilo Azul", "Estilo Verde", "Estilo Rosado"));
    CustomMenuItem customItem = new CustomMenuItem(comboBoxEstilo);

    private final Menu menuIdioma = new Menu("Idioma");
    ComboBox<String> comboBoxIdioma = new ComboBox<>(
            FXCollections.observableArrayList("Español", "Ingles", "Frances"));
    CustomMenuItem customItemIdioma = new CustomMenuItem(comboBoxIdioma);

   @FXML
   public void initialize(){
       PauseTransition pause = new PauseTransition(Duration.millis(300));
       pause.setOnFinished(e -> {
           if (tabPane.getScene() != null && tabPane.getScene().getWindow() != null) {
               stage = (Stage) tabPane.getScene().getWindow();
               aplicarEstilo(userPrefs.get("ESTILOX", "Estilo por Defecto"));   // preferencia guardada
           }
       });
       pause.play();
       graficarMenus();
       bp.setCenter(tabPane);
   }

    private List<MenuMenuItenTO> listaAccesos() {
        myresources = util.detectLanguage(userPrefs.get("IDIOMAX", "es"));
        return mmiDao.listaAccesos(SessionManager.getInstance().getUserPerfil(), myresources);
    }

    // Tema visual: nombre visible -> hoja de estilos
    private static final Map<String, String> ESTILOS = Map.of(
            "Estilo por Defecto", "/css/style.css",
            "Estilo Oscuro", "/css/estilo-oscuro.css",
            "Estilo Azul", "/css/estilo-azul.css",
            "Estilo Verde", "/css/estilo-verde.css",
            "Estilo Rosado", "/css/estilo-rosado.css");

    private void cambiarEstilo() {
        String estilo = comboBoxEstilo.getSelectionModel().getSelectedItem();
        userPrefs.put("ESTILOX", estilo);          // se recuerda para la próxima vez
        aplicarEstilo(estilo);
    }

    private void aplicarEstilo(String estilo) {
        Scene escena = bp.getScene();
        if (escena == null) return;
        escena.getStylesheets().setAll(
                getClass().getResource(ESTILOS.getOrDefault(estilo, "/css/style.css")).toExternalForm());
    }

    private void cambiarIdioma() {
        String idiomaSeleccionado = comboBoxIdioma.getSelectionModel().getSelectedItem();
        switch (idiomaSeleccionado) {
            case "Español": userPrefs.put("IDIOMAX", "es"); break;
            case "Ingles": userPrefs.put("IDIOMAX", "en"); break;
            case "Frances": userPrefs.put("IDIOMAX", "fr"); break;
            default: userPrefs.put("IDIOMAX", "es"); break;
        }
        graficarMenus();
    }

    private void graficarMenus() {
        lista = listaAccesos();
        int[] mmi = mmiDao.contarMenuMunuItem(lista);
        Menu[] menu = new Menu[mmi[0]];
        MenuItem[] menuItem = new MenuItem[mmi[1]];
        menuBar = new MenuBar();
        MenuItemListener d = new MenuItemListener();
        String menuN = "";
        int menui = 0, menuitem = 0;
        char conti = 'N';
        for (MenuMenuItenTO mmix : lista) {
            if (!mmix.getMenunombre().equals(menuN)) {
                menu[menui] = new Menu(mmix.getMenunombre());
                menu[menui].setId("m" + mmix.getIdNombreObj());
                if (!mmix.getMenuitemnombre().equals("")) {
                    menuItem[menuitem] = new MenuItem(mmix.getMenuitemnombre());
                    menuItem[menuitem].setId("mi" + mmix.getIdNombreObj());
                    menuItem[menuitem].setOnAction(d::handle);
                    menu[menui].getItems().add(menuItem[menuitem]);
                    menuitem++;
                }
                menuBar.getMenus().add(menu[menui]);
                menuN = mmix.getMenunombre();
                conti = 'N';
                menui++;
            } else {
                conti = 'S';
            }
            if (!mmix.getMenuitemnombre().equals("") && mmix.getMenunombre().equals(menuN) && conti == 'S') {
                menuItem[menuitem] = new MenuItem(mmix.getMenuitemnombre());
                menuItem[menuitem].setId("mi" + mmix.getIdNombreObj());
                menuItem[menuitem].setOnAction(d::handle);
                menu[menui - 1].getItems().add(menuItem[menuitem]);
                menuitem++;
            }
        }
        menuEstilo.setText(myresources.getProperty("menu.nombre.estilo"));
        menuIdioma.setText(myresources.getProperty("menu.nombre.idioma"));
        comboBoxEstilo.setOnAction(e -> cambiarEstilo());
        customItem.setHideOnClick(false);
        menuEstilo.getItems().clear();
        menuEstilo.getItems().add(customItem);
        menuBar.getMenus().addAll(menuEstilo);
        comboBoxIdioma.setOnAction(e -> cambiarIdioma());
        customItemIdioma.setHideOnClick(false);
        menuIdioma.getItems().clear();
        menuIdioma.getItems().add(customItemIdioma);
        menuBar.getMenus().addAll(menuIdioma);
        bp.setTop(menuBar);
    }


    class MenuItemListener{

        Map<String, String[]> menuConfig;
        MenuItemListener() {
            menuConfig = mmiDao.accesosAutorizados(lista);
        }

        public void handle(ActionEvent e){
            String id=((MenuItem)e.getSource()).getId();
            if (!SessionManager.getInstance().haySesion()) {     // bloqueo de acciones sin sesión
                redireccionar("/view/login.fxml");
                return;
            }
            if(menuConfig.containsKey(id)){
                String[] items=menuConfig.get(id);
                if(items[2].equals("C")){
                    SessionManager.getInstance().cerrarSesion();   // cerrar sesión y volver al login
                    redireccionar(items[0]);
                }else{
                    abrirTabPaneFXML(items[0],items[1]);
                }
            }
        }

        private void redireccionar(String fxmlPath) {
            tabPane.getTabs().clear();
            try {
                AppContext ctx = AppContext.getInstance();
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
                fxmlLoader.setControllerFactory(clazz -> ctx.getBean(clazz));
                parent = fxmlLoader.load();
                Scene scene = new Scene(parent);
                stage.sizeToScene();
                stage.setScene(scene);
                stage.centerOnScreen();
                stage.setTitle("MiMarket · SysVentas");
                stage.setResizable(false);
                stage.show();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }

        private void abrirTabPaneFXML(String fxmlPath, String tittle){
            try {
                AppContext context = AppContext.getInstance();
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
                fxmlLoader.setControllerFactory(context::getBean);
                Parent root = fxmlLoader.load();

                ScrollPane scrollPane = new ScrollPane(root);
                scrollPane.setFitToWidth(true);
                scrollPane.setFitToHeight(true);
                Tab newTab = new Tab(tittle, scrollPane);
                tabPane.getTabs().clear();
                tabPane.getTabs().add(newTab);
            }catch (IOException ex){
                throw new RuntimeException(ex);
            }
        }
    }



}
```

Lee el controlador en tres bloques:

1. **Preferencias** (`userPrefs`): `ESTILOX` se aplica al abrir (`initialize` con una pausa de 300 ms para que la escena exista) y se guarda en `cambiarEstilo()`; `IDIOMAX` se lee en `listaAccesos()` y se guarda en `cambiarIdioma()`, que vuelve a dibujar el menú.
2. **`graficarMenus()`**: recorre la lista autorizada y crea `Menu` y `MenuItem` en tiempo de ejecución; al final agrega los menús de estilo e idioma.
3. **`MenuItemListener.handle()`**: verifica la sesión, cierra sesión (tipo `"C"`: `cerrarSesion()` y vuelve al login) o abre la pantalla en una pestaña.

**Producto del paso:** compila.

### 3.8 Registrar en el contenedor, arrancar en el login y probar

```java title="src/main/java/pe/edu/upeu/sysventas/config/AppContext.java" hl_lines="59 74 82"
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
        registrar(IMenuMenuItemDao.class, new MenuMenuItemDaoImp());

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

- [ ] Reemplaza `SysVentas`: ahora arranca en el login y **ya no** simula la sesión de S11:

```java title="src/main/java/pe/edu/upeu/sysventas/SysVentas.java"
package pe.edu.upeu.sysventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.config.DatabaseConfig;

import java.io.IOException;

/** S13 · La aplicación arranca en el login; la ventana principal se abre tras autenticarse. */
public class SysVentas extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        AppContext context = AppContext.getInstance();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
        fxmlLoader.setControllerFactory(context::getBean);
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("MiMarket · Iniciar sesión");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.shutdown();   // libera las conexiones del pool al cerrar la ventana
    }
}
```

- [ ] Ejecuta `App` y prueba:
    1. Usuario `admin`, clave `123` → "Usuario o clave incorrectos".
    2. `admin` / `admin123` → ventana principal con los menús Principal, Producto, Venta, Cambiar estilo e Idioma (perfil Root).
    3. Registra una venta y comprueba en la base (`SELECT id_usuario FROM venta`) que quedó con el id del usuario autenticado.
    4. *Cambiar estilo → Estilo Oscuro*. Cierra la aplicación, vuelve a entrar: el tema oscuro se mantiene.
    5. *Idioma → Ingles*: los menús cambian a inglés. Reinicia: siguen en inglés.
    6. *Principal → Cerrar sesión*: vuelves al login; la sesión quedó vacía.

**Producto del paso:** las seis pruebas se comportan como se describe.

**Evidencia de aprendizaje:** autenticación con *hash*, sesión asociada a las operaciones, menú por perfil y preferencias persistentes (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `admin123` no entra | Tu base tiene una clave antigua en texto plano. | Cierra la app, borra `data` y reinicia (el script crea el hash). |
| `module ... does not read java.prefs` | Falta `requires java.prefs;`. | Revisa `module-info.java`. |
| `NullPointerException` en `detectLanguage` | No se encontró la carpeta `i18n`. | Debe estar en `src/main/resources/i18n/`. |
| Las tildes salen como `Ã³` | El `.properties` no está en UTF-8 o se leyó sin `InputStreamReader`. | Guarda el archivo en UTF-8 y usa `UtilsX`. |
| El menú sale vacío | El nombre del perfil no coincide con el `switch`. | Usa `Root`, `Administrador` o `Reporte` (columna `perfil.nombre`). |
| `Bean no encontrado: LoginController` | No se registró en `AppContext`. | `registrar(LoginController.class, ...)`. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Muestra en la barra de título el usuario y perfil de la sesión: `MiMarket · SysVentas — admin (Root)`.

    ??? success "Solución"
        En `LoginController.abrirMain`: `stage.setTitle("MiMarket · SysVentas — " + sesion.getUserName() + " (" + sesion.getUserPerfil() + ")");`

=== "🥈 Intermedio"
    Crea el usuario `cajero` con perfil *Administrador*. Genera su hash con `PasswordUtil` y agrégalo al script con `MERGE`. Entra con él y verifica qué menús ve.

    ??? tip "Pista"
        `MERGE INTO usuario (usuario, clave, estado, id_perfil) KEY (usuario) VALUES ('cajero', '<sal$hash>', 'ACTIVO', (SELECT id_perfil FROM perfil WHERE codigo = 'ADM'));` Luego borra `data` y reinicia.

=== "🥇 Avanzado"
    Bloquea un usuario tras 3 intentos fallidos consecutivos (estado `BLOQUEADO`) y registra cada intento en una tabla `auditoria_login(usuario, fecha, exito)`. ¿En qué capa va cada responsabilidad?

    ??? success "Discusión"
        La regla (contar y bloquear) va en `UsuarioServiceImp.loginUsuario`; el conteo y la auditoría se persisten con repositorios; el controlador solo muestra el mensaje. Cuida que el mensaje no revele si el usuario existe.

### ✅ Autoevaluación

??? question "1. ¿Por qué no se puede recuperar la clave a partir del hash?"
    Porque una función hash es de una sola vía: solo se puede recalcular y comparar.

??? question "2. ¿Para qué sirve la sal?"
    Para que la misma clave produzca valores distintos en cada usuario y no sirvan las tablas precalculadas.

??? question "3. ¿Qué diferencia hay entre autenticación y autorización en SysVentas?"
    Autenticación: `LoginController` + `loginUsuario`. Autorización: `MenuMenuItemDaoImp.listaAccesos` según el perfil.

??? question "4. ¿Dónde se guardan el tema y el idioma?"
    En las preferencias del usuario del sistema operativo (`Preferences.userRoot()`), con las claves `ESTILOX` e `IDIOMAX`.

??? question "5. ¿Qué pasa con la sesión al elegir *Cerrar sesión*?"
    `SessionManager.cerrarSesion()` borra los datos y se vuelve a la pantalla de login.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Implementa login con contraseñas protegidas por *hash* y sal en el proyecto de tu equipo.
2. Define al menos dos perfiles con menús distintos y demuestra la diferencia.
3. Asocia el usuario de la sesión a la operación principal de tu negocio.
4. Agrega al menos una preferencia persistente (tema o idioma).
5. Elige un **tema o tópico no visto en clase** (investigación formativa) y propónselo al docente: qué es, para qué lo usarás en tu producto y qué fuente consultarás. Lo implementarás en S14.

### 4.2 Propósito

Cumplir el criterio de la unidad: *implementa control de acceso, sesión activa y asociación del usuario con las operaciones realizadas*.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S13_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
Si alguien copiara tu base de datos, ¿qué podría hacer con la tabla de usuarios? ¿Y antes de esta sesión?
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
- Ninguna clave se guarda en texto plano; el login no revela qué dato falló.
- Hay al menos dos perfiles con menús distintos y la operación principal guarda el usuario.
- Hay al menos una preferencia que se conserva entre ejecuciones.
- Incluye la propuesta del tema no visto: qué es, utilidad para el producto y fuente.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Muestra la columna de claves de tu base y explica qué es cada parte.
2. Entra con dos perfiles distintos y explica dónde se decide qué ve cada uno.
3. ¿Qué pasaría si `loginUsuario` buscara con `WHERE usuario = ? AND clave = ?`?

### 4.6 Rúbrica de evaluación

**Tabla 3. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Control de acceso, sesión activa y asociación del usuario con las operaciones | 40 | Login con hash y sal, sesión usada en las operaciones y cierre de sesión. | Login con hash sin cierre de sesión. | Login con clave en texto plano. | Sin login. | |
| 2. Autorización por perfil | 25 | Dos o más perfiles con menú distinto y denegar por defecto. | Dos perfiles sin denegar por defecto. | Un solo perfil. | Sin perfiles. | |
| 3. Personalización persistente | 20 | Tema e idioma recordados. | Solo uno. | Personalización no persistente. | Sin personalización. | |
| 4. Justificación de seguridad* | 15 | Explica hash, sal y mensajes neutros con ejemplos. | Explica hash. | Mención superficial. | No aborda. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Reemplaza SHA-256 por **PBKDF2** (disponible en el JDK con `SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")`) con 210 000 iteraciones. Mide cuánto tarda un login y explica por qué "lento" es bueno aquí.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** el login autentica comparando hashes con sal; la sesión (Singleton) identifica al usuario en cada operación; el menú por perfil autoriza; i18n y preferencias personalizan la experiencia sin tocar el código.

**Dinámica participativa:** "Hackea el login": por parejas, intenten entrar al sistema del otro sin la clave; anoten qué defensa los detuvo.

**Metacognición:** ¿qué hábito de seguridad cambiarías en tus propias cuentas después de hoy?

**Proyección:** en **S14** la venta emite su **comprobante en PDF** (con vista previa e impresión), agregamos **reportes** con gráficos y empaquetamos `SysVentas` como **aplicación instalable**.

## Bibliografía

- OWASP Foundation. (2023). *Password Storage Cheat Sheet*. https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- OWASP Foundation. (2021). *OWASP Top 10: A07 Identification and Authentication Failures*. https://owasp.org/Top10/
- Oracle. (2024). *Preferences API (java.util.prefs)*. https://docs.oracle.com/en/java/javase/21/docs/api/java.prefs/java/util/prefs/Preferences.html
- Oracle. (2024). *Internationalization (The Java Tutorials)*. https://docs.oracle.com/javase/tutorial/i18n/
