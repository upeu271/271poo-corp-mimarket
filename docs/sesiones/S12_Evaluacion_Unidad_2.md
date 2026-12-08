# S12 - Evaluación de la Unidad II

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Cada uno someta a prueba su propia obra» (Gálatas 6:4, RVR1960).

[🧩 Repasar con las explicaciones interactivas S7–S11](../interactivo/s12/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la **Unidad II - Aplicaciones de escritorio con interfaz gráfica y persistencia de datos**. El sílabo (sesión 6 de la unidad, del 31/05 al 05/06/2027) define dos actividades:

1. Resolver el examen teórico-práctico de los temas de la Unidad II (S7–S11).
2. Presentar y sustentar la **Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos**.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad II es:

> Aplicación de escritorio funcional que integra interfaz gráfica, arquitectura por capas, primer listado persistente, CRUD, objetos relacionados y un flujo de negocio mediante cabecera y detalle.

La referencia es `SysVentas` en la rama `main` tras S11; el producto de tu equipo es la misma arquitectura aplicada a tu dominio. La ficha completa está en [`u2-producto.md`](../proyecto-sello/u2-producto.md).

### Lo que acumulaste sesión por sesión

**Tabla 1. De la sesión al producto evaluado**

| Sesión | Qué produjiste en tu proyecto | Dónde queda en el producto |
|---|---|---|
| S7 | Proyecto JavaFX, vista FXML y controlador (MVC) | `view/`, `controller/`, `module-info.java` |
| S8 | Contenedor de dependencias, menú, componentes reutilizables | `config/AppContext`, `components/`, `maingui.fxml` |
| S9 | Persistencia JDBC con H2, pool y script idempotente | `config/DatabaseConfig`, `repository/`, `schema_sv.sql` |
| S10 | Validación declarativa, búsqueda en vivo, autocompletado | `model/` anotado, `ProductoController` |
| S11 | Flujo cabecera–detalle transaccional con `BigDecimal` | `VentaServiceImp`, `VentaController`, `TotalesVenta` |

### Lista de verificación antes de presentarte

- [ ] `git clone` en una carpeta nueva + `mvn clean javafx:run` funciona sin pasos ocultos (la base se crea sola).
- [ ] El `README` explica cómo ejecutar, el modelo relacional y las pantallas.
- [ ] Preparaste una operación de negocio **exitosa** y una **rechazada con rollback**.
- [ ] Cada integrante puede explicar el viaje de un clic: vista → controlador → servicio → repositorio → base de datos.

## 3. Evaluación teórico-práctica (S7–S11)

El docente puede tomarla escrita, oral o mixta.

**Tabla 2. Temario**

| Sesión | Tema | Qué puede evaluar el docente |
|---|---|---|
| S7 | JavaFX y MVC | Ciclo de vida, `fx:id`/`@FXML`/`onAction`, `ObservableList`, `module-info`. |
| S8 | Capas y DI | Inyección por constructor, Singleton, `setControllerFactory`, Strategy con `Consumer<T>`. |
| S9 | JDBC | `PreparedStatement`, pool, transacciones, `mapRow`, `JOIN`, inyección SQL. |
| S10 | Validación y búsqueda | Anotaciones de Bean Validation, `ConstraintViolation`, `FilteredList`, Decorator, integridad referencial. |
| S11 | Cabecera–detalle | `BigDecimal` e IGV, `saveWith` y transacción compartida, `enum` de estados, Ley 29733. |

Preguntas de referencia (cada una se ancla en un paso real de las guías):

1. (S7, 3.2) ¿Qué error aparece si borras `opens pe.edu.upeu.sysventas.controller to javafx.fxml` y por qué?
2. (S8, 3.5) Dibuja el orden en que `AppContext` crea los objetos para la pantalla de venta.
3. (S9, 3.6) Escribe `mapRow` para la tabla `marca`.
4. (S9, 2.3) Reescribe de forma segura: `"SELECT * FROM cliente WHERE nombres = '" + txt + "'"`.
5. (S10, 3.2) Anota un atributo `email` para que sea obligatorio y tenga formato de correo.
6. (S10, 3.5) ¿Qué cambia en la tabla cuando se llama a `filtrados.setPredicate(...)`?
7. (S11, 3.2) Calcula base e IGV de un total de S/ 59.00 con precios que incluyen IGV.
8. (S11, 3.5) ¿Qué ocurre en `registrarVenta` si la segunda línea del detalle no tiene stock?

??? example "Caso práctico de entrenamiento: la compra al proveedor (con solución guiada)"
    La tabla `compra` y `compra_detalle` ya existen en `schema_sv.sql`, y los modelos `Compra`, `CompraDetalle` y `Proveedor` existen desde S4. Implementa `CompraServiceImp.registrarCompra(Compra c)` que, en **una** transacción, inserte la cabecera, cada línea y **aumente** el stock.

    1. `CompraRepository` y `CompraDetalleRepository` extienden `AbstractJpaRepository` (tablas `compra` y `compra_detalle`).
    2. En `ProductoRepository` ya existe `reponerStock(conn, id, cant)`: suma stock.
    3. El servicio sigue exactamente el molde de `VentaServiceImp.registrarVenta`:

    ```java
    try (Connection conn = dataSource.getConnection()) {
        conn.setAutoCommit(false);
        try {
            compraRepository.saveWith(conn, compra);
            for (CompraDetalle d : compra.getDetalleCompra()) {
                d.setIdCompra(compra);
                compraDetalleRepository.saveWith(conn, d);
                productoRepository.reponerStock(conn, d.getIdProducto().getIdProducto(), d.getCantidad());
            }
            conn.commit();
            return compra;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e instanceof RuntimeException re ? re : new IllegalStateException(e.getMessage(), e);
        }
    }
    ```

    Pregunta de reflexión: ¿por qué en la compra **no** hace falta la condición `stock >= ?`?

## 4. Sustentación

**Tabla 3. Distribución de tiempo por integrante**

| Momento | Tiempo | Propósito |
|---|---:|---|
| Presentación técnica | 8 min | Arquitectura por capas, modelo relacional, decisiones y evolución. |
| Demo técnica | 5 min | CRUD persistente + flujo cabecera–detalle, con un caso de éxito y uno con *rollback*. |
| Preguntas individuales | 5 min | Verificar dominio y aporte propio (Tabla 2). |

**Tabla 4. Entregables obligatorios**

| Entregable | Evidencia mínima | Criterio de aceptación |
|---|---|---|
| Producto de unidad | `u2-producto.md` adaptado al dominio del equipo | Coherente con el sílabo y con lo ejecutable. |
| Repositorio y documentación | README, diagrama de capas, diagrama ER, script SQL | Reproducible por otra persona. |
| Sustentación individual | Video pitch (1-3 min) y defensa | Autoría demostrada. |

Criterios mínimos de aceptación:

- La aplicación arranca desde un `git clone` limpio y crea su base de datos.
- Hay al menos un CRUD persistente con validaciones y un flujo cabecera–detalle transaccional.
- Cada integrante tiene commits propios y responde individualmente al menos una pregunta de la Tabla 2.

## 5. Rúbrica de evaluación

La rúbrica (criterios cita literal del sílabo) vive en [`u2-producto.md`](../proyecto-sello/u2-producto.md); no se duplica aquí.

## 6. Reflexión posterior (actividad autónoma)

Escribe de 8 a 12 líneas en la *Bitácora* del `README`: ¿qué capa te resultó más difícil?, ¿qué error de consistencia de datos evitaste?, ¿qué falta para que tu sistema lo use un negocio real?

**Proyección:** en la Unidad III el sistema se vuelve un producto: **S13** agrega inicio de sesión, permisos por perfil y preferencias; **S14** comprobantes PDF, reportes e instalador.
