# Programación Orientada a Objetos 2027-1

Guía práctica e interactiva del curso **Programación Orientada a Objetos** (EP Ingeniería de Sistemas, ciclo 2). Sesión a sesión construirás **SysVentas**, el sistema de ventas del minimarket *MiMarket*: empieza como una aplicación de consola y termina como una aplicación de escritorio por capas, con base de datos, inicio de sesión, comprobantes en PDF, reportes e instalador.

**Repositorio:** [upeu271/271poo-corp-mimarket](https://github.com/upeu271/271poo-corp-mimarket) · **Sitio:** [upeu271.github.io/271poo-corp-mimarket](https://upeu271.github.io/271poo-corp-mimarket)

[🧩 Explicaciones interactivas](interactivo/index.html){ .md-button .md-button--primary target=_blank } [📦 Recursos (imágenes, CSS, idiomas)](recursos/sysventas-recursos.zip){ .md-button }

## ¿Cómo usar esta guía?

1. **Antes de clase**, abre la explicación interactiva de la sesión: recorrido paso a paso, laboratorio y quiz.
2. **En clase**, sigue la sección *3. Aplica*: cada paso dice qué archivo crear o modificar y trae el **código completo** (copiado del proyecto que compila). Marca las casillas ✅ a medida que avanzas.
3. Al final de cada paso hay un **Producto del paso** para verificar que vas bien; si algo falla, revisa *¿Te atascaste?*.
4. **Después de clase**, resuelve los *Retos por niveles* y la actividad autónoma sobre el proyecto de tu equipo.

!!! tip "Flujo de trabajo con Git"
    Repositorio del equipo `mimarket-equipoNN`; por cada sesión una rama `sNN-tema` (por ejemplo `s09-jdbc`) y un *pull request* hacia `main` al terminar. Así el historial muestra la evolución del sistema y el aporte de cada integrante.

## Producto del curso

```text
Aplicación de escritorio funcional con arquitectura en capas, persistencia de datos
y gestión de un proceso de negocio.
```

Resultado esperado del curso: *al finalizar el curso, el estudiante diseña, implementa y sustenta una aplicación de escritorio basada en objetos. La solución integra modelado del dominio, encapsulamiento, herencia, polimorfismo, colecciones, persistencia, componentes de acceso a datos, interfaz gráfica, control de acceso, sesión, consultas y organización modular del código.*

**Figura 1. Evolución de SysVentas**

```mermaid
flowchart LR
    U1["U1 · MiMarketConsola<br/>modelo + CRUD en memoria"] --> U2["U2 · SysVentas JavaFX<br/>capas + JDBC + venta"]
    U2 --> U3["U3 · SysVentas final<br/>login + PDF + reportes + instalador"]
```

## Contenido

### U1: Fundamentos de la Programación Orientada a Objetos

Producto U1: **Aplicación de consola orientada a objetos con gestión de datos en memoria** ([ficha](proyecto-sello/u1-producto.md)).

| Sesión | Fechas | Tema | Trabajo principal |
|---|---|---|---|
| [S1](sesiones/S01_Entorno_Repaso_Fundamentos.md) | 15–20/03 | Entorno Java y repaso de fundamentos | Proyecto Maven + Git; inventario con listas paralelas |
| [S2](sesiones/S02_Clases_Objetos_Encapsulamiento.md) | 22–27/03 | Clases, objetos y encapsulamiento | `Producto` y `Categoria` con invariantes |
| [S3](sesiones/S03_Modelado_Dominio_Relaciones.md) | 29/03–03/04 | Modelado del dominio y relaciones | Modelo completo con UML, `enum`, `record` y Lombok |
| [S4](sesiones/S04_Herencia_Interfaces_Polimorfismo.md) | 05–10/04 | Herencia, interfaces y polimorfismo | `DocumentoComercial`, `FormaPago` sellada |
| [S5](sesiones/S05_Genericos_Colecciones_CRUD.md) | 12–17/04 | Genéricos, colecciones y CRUD en memoria | Repositorio y servicio genéricos + menú |
| [S6](sesiones/S06_Evaluacion_Unidad_1.md) | 19–24/04 | Evaluación de la Unidad I | Examen y sustentación |

### U2: Aplicaciones de escritorio con interfaz gráfica y persistencia de datos

Producto U2: **Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos** ([ficha](proyecto-sello/u2-producto.md)).

| Sesión | Fechas | Tema | Trabajo principal |
|---|---|---|---|
| [S7](sesiones/S07_JavaFX_MVC.md) | 26/04–01/05 | JavaFX y patrón MVC | Pantalla de productos en memoria |
| [S8](sesiones/S08_Capas_DI_Componentes.md) | 03–08/05 | Capas, inyección de dependencias y componentes | `AppContext`, menú, `TableViewHelper` |
| [S9](sesiones/S09_JDBC_CRUD_Persistente.md) | 10–15/05 | JDBC y CRUD persistente | H2 + HikariCP, repositorios JDBC |
| [S10](sesiones/S10_Validacion_Relaciones_Busqueda.md) | 17–22/05 | Validación, objetos relacionados y búsqueda | Jakarta Validation, filtro, autocompletado |
| [S11](sesiones/S11_Flujo_Cabecera_Detalle.md) | 24–29/05 | Flujo cabecera–detalle | Venta con carrito, `BigDecimal` y transacción |
| [S12](sesiones/S12_Evaluacion_Unidad_2.md) | 31/05–05/06 | Evaluación de la Unidad II | Examen y sustentación |

### U3: Proyecto Integrador de Aplicación de Escritorio

Producto U3: **Sistema funcional orientado a objetos integrado para un proceso de negocio** ([ficha](proyecto-sello/u3-producto.md)).

| Sesión | Fechas | Tema | Trabajo principal |
|---|---|---|---|
| [S13](sesiones/S13_Acceso_Sesion_Personalizacion.md) | 07–12/06 | Acceso, sesión y personalización | Login con hash, menú por perfil, i18n y temas |
| [S14](sesiones/S14_Comprobantes_Reportes_Distribucion.md) | 14–19/06 | Comprobantes, reportes y distribución | PDF, reportes, `jpackage` |
| [S15](sesiones/S15_Evaluacion_Unidad_3.md) | 21–26/06 | Evaluación de la Unidad III | Examen y sustentación |
| [S16](sesiones/S16_Continuacion_Evaluacion.md) | 28/06–03/07 | Continuación de la evaluación | Sustentaciones pendientes y entrega final |

!!! info "Todo se construye desde cero"
    Cada guía trae, en su sección *3. Aplica*, el **código completo** de cada archivo que creas o modificas, listo para copiar, en el orden en que lo necesitas. No hay que descargar ningún proyecto: solo los **recursos gráficos** (imágenes, hojas de estilo e idiomas) vienen en el [zip de recursos](recursos/sysventas-recursos.zip), y la guía indica en qué paso descargarlo. Todo el código mostrado **compila** tal cual.

## Arquitectura final

**Figura 2. Capas de SysVentas**

```mermaid
flowchart TB
    U(["Usuario"]) --> V["Vista · FXML + CSS"]
    V --> C["Controladores · JavaFX"]
    C --> S["Servicios · reglas de negocio, transacciones"]
    S --> R["Repositorios · JDBC (Template Method)"]
    R --> DB[("H2 · sysventas.mv.db")]
    CTX["AppContext · inyección de dependencias"] -.-> C
    CTX -.-> S
    CTX -.-> R
    SES["SessionManager · sesión activa"] -.-> C
```

## Requisitos de software

| Herramienta | Versión |
|---|---|
| JDK | 21 LTS |
| IntelliJ IDEA (Community o Ultimate) | 2024.3 o superior |
| Maven | el incluido en IntelliJ (3.9+) |
| Scene Builder | 21 o superior |
| Git | 2.40+ y cuenta de GitHub |

## Enlaces

- [Guía de Proyecto Sello](proyecto-sello/index.md)
- [Explicaciones interactivas](interactivo/index.html)
