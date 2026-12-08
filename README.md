<h1 align="center">Programación Orientada a Objetos · SysVentas</h1>

<h3 align="center">Construye desde cero un sistema de ventas de escritorio en Java:<br />modela el dominio con objetos, dale interfaz JavaFX y persistencia, y entrégalo como producto</h3>

<p align="center">UPeU · EP Ingeniería de Sistemas · Ciclo 2 · Semestre 2027-1 · Docente: David Mamani Pari</p>

<p align="center">
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@v2.16.0/icons/java/java-original.svg" alt="Java" height="40" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@v2.16.0/icons/maven/maven-original.svg" alt="Maven" height="40" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@v2.16.0/icons/intellij/intellij-original.svg" alt="IntelliJ IDEA" height="40" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@v2.16.0/icons/git/git-original.svg" alt="Git" height="40" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/JavaFX-21-3C78D8?style=flat-square" alt="JavaFX 21" />
  <img src="https://img.shields.io/badge/H2-2.4-1F6FB2?style=flat-square" alt="H2 2.4" />
  <img src="https://img.shields.io/badge/Lombok-1.18-BC4521?style=flat-square" alt="Lombok" />
  <a href="https://github.com/upeu271/271poo-corp-mimarket/actions/workflows/deploy.yml"><img src="https://github.com/upeu271/271poo-corp-mimarket/actions/workflows/deploy.yml/badge.svg" alt="Publicación del sitio" /></a>
</p>

<p align="center">
  <a href="https://upeu271.github.io/271poo-corp-mimarket/interactivo/"><img src="https://img.shields.io/badge/%E2%96%B6%20Abrir%20las%20explicaciones%20interactivas-526CFE?style=for-the-badge" alt="▶ Abrir las explicaciones interactivas" /></a>
</p>

<p align="center">
  <a href="#el-recorrido">Recorrido</a> &nbsp;·&nbsp;
  <a href="#cómo-trabajar">Cómo trabajar</a> &nbsp;·&nbsp;
  <a href="#las-16-sesiones">16 sesiones</a> &nbsp;·&nbsp;
  <a href="#evaluación">Evaluación</a> &nbsp;·&nbsp;
  <a href="https://upeu271.github.io/271poo-corp-mimarket/">Sitio del curso</a> &nbsp;·&nbsp;
  <a href="docs/proyecto-sello/index.md">Proyecto Sello</a> &nbsp;·&nbsp;
  <a href="https://github.com/upeu271/271poo-corp-mimarket/tree/dev-ProdFinal">Proyecto final</a>
</p>

---

## Propósito

En este curso programas **un solo sistema durante todo el semestre**: **SysVentas**, la aplicación de escritorio con la que
*MiMarket*, un minimarket de barrio, registra sus productos, clientes y ventas. No partes de un proyecto terminado:
cada guía trae, listo para copiar, el código de esa sesión, y al final de la S14 tu sistema es igual al de referencia.

Lo que evoluciona sesión a sesión es **tu código**: primero un modelo de dominio orientado a objetos en consola, luego
una aplicación JavaFX por capas con base de datos H2 y, al final, un producto con login, perfiles, comprobantes PDF,
reportes e instalador.

> [!NOTE]
> **Resultado de aprendizaje de la asignatura.** Al finalizar el curso diseñas, implementas y sustentas una aplicación de
> escritorio basada en objetos que integra modelado del dominio, encapsulamiento, herencia, polimorfismo, colecciones,
> persistencia, componentes de acceso a datos, interfaz gráfica, control de acceso, sesión, consultas y organización
> modular del código.

**Producto del curso:** una **aplicación de escritorio funcional con arquitectura en capas, persistencia de datos y gestión
de un proceso de negocio** (la venta cabecera–detalle), con manual de usuario y sustentación técnica.
Las fichas y rúbricas están en el [Proyecto Sello](docs/proyecto-sello/index.md).

## El recorrido

<p align="center">
  <img src="docs/assets/recorrido.svg" width="100%" alt="Animación: una ficha recorre cinco estaciones —POO en consola, JavaFX y capas, persistencia, acceso y comprobantes, y sustentación— y en cada una se ilumina lo que el estudiante construye." />
</p>

<details>
<summary><b>El mismo recorrido en Mermaid (alternativa accesible)</b></summary>
<br />

```mermaid
flowchart LR
    subgraph U1["Unidad 1 · Fundamentos de la POO"]
        A["☕ POO en consola<br/>S1–S6<br/>clases · relaciones · herencia<br/>genéricos · CRUD en memoria"]
    end
    subgraph U2["Unidad 2 · Escritorio, GUI y persistencia"]
        B["🖥️ JavaFX y capas<br/>S7–S8<br/>FXML · MVC · DI"] --> C["🗄️ Persistencia<br/>S9–S12<br/>JDBC · H2 · validación<br/>venta cabecera–detalle"]
    end
    subgraph U3["Unidad 3 · Proyecto integrador"]
        D["🔐 Acceso y comprobantes<br/>S13–S14<br/>login · perfiles · PDF<br/>reportes · jpackage"] --> E["🎤 Sustentación<br/>S15–S16<br/>SysVentas final"]
    end
    A --> B
    C --> D
```

</details>

## Cómo trabajar

**Requisitos:** JDK 21 LTS, IntelliJ IDEA, Scene Builder 21 y Git. Maven descarga el resto (JavaFX, Lombok, H2, HikariCP,
Hibernate Validator, OpenPDF, entre otras dependencias).

- [ ] **1. Abre el sitio del curso** en <https://upeu271.github.io/271poo-corp-mimarket/> y ubica la sesión de la semana
- [ ] **2. Crea el repositorio de tu equipo** siguiendo [PLANTILLA.md](PLANTILLA.md) y clónalo

  ```bash
  git clone https://github.com/<tu-usuario>/<tu-repositorio>.git
  ```

- [ ] **3. Antes de clase, revisa la explicación interactiva** de la sesión: recorrido guiado, laboratorio y mini-quiz
- [ ] **4. Sigue la guía paso a paso** y copia el código de cada bloque en la ruta que indica su título
- [ ] **5. Descarga los recursos gráficos** (imágenes, hojas de estilo e idiomas) desde
  [`sysventas-recursos.zip`](docs/recursos/sysventas-recursos.zip) cuando la guía lo pida (S7 y S13)
- [ ] **6. Compila y prueba al cerrar cada sesión**, y haz *commit* de tu avance

  ```bash
  mvn -q compile          # o Build > Build Project en IntelliJ
  git add . && git commit -m "S07: vista principal JavaFX"
  ```

> [!TIP]
> Para ver el sitio en tu equipo: `pip install mkdocs mkdocs-material pymdown-extensions` y luego `mkdocs serve`.

## Las 16 sesiones

| Ses | Fechas | Unidad | Tema | Guía | Interactiva |
|:---:|---|:---:|---|---|---|
| 1 | 15/03–20/03/2027 | 1 | Entorno Java y repaso de fundamentos | [Guía](docs/sesiones/S01_Entorno_Repaso_Fundamentos.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s01/) |
| 2 | 22/03–27/03/2027 | 1 | Clases, objetos y encapsulamiento | [Guía](docs/sesiones/S02_Clases_Objetos_Encapsulamiento.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s02/) |
| 3 | 29/03–03/04/2027 | 1 | Modelado del dominio y relaciones | [Guía](docs/sesiones/S03_Modelado_Dominio_Relaciones.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s03/) |
| 4 | 05/04–10/04/2027 | 1 | Herencia, interfaces y polimorfismo | [Guía](docs/sesiones/S04_Herencia_Interfaces_Polimorfismo.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s04/) |
| 5 | 12/04–17/04/2027 | 1 | Genéricos, colecciones y CRUD en memoria | [Guía](docs/sesiones/S05_Genericos_Colecciones_CRUD.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s05/) |
| 6 | 19/04–24/04/2027 | 1 | **Evaluación de la Unidad I** | [Guía](docs/sesiones/S06_Evaluacion_Unidad_1.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s06/) |
| 7 | 26/04–01/05/2027 | 2 | JavaFX y patrón MVC | [Guía](docs/sesiones/S07_JavaFX_MVC.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s07/) |
| 8 | 03/05–08/05/2027 | 2 | Capas, inyección de dependencias y componentes | [Guía](docs/sesiones/S08_Capas_DI_Componentes.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s08/) |
| 9 | 10/05–15/05/2027 | 2 | JDBC y CRUD persistente | [Guía](docs/sesiones/S09_JDBC_CRUD_Persistente.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s09/) |
| 10 | 17/05–22/05/2027 | 2 | Validación, objetos relacionados y búsqueda | [Guía](docs/sesiones/S10_Validacion_Relaciones_Busqueda.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s10/) |
| 11 | 24/05–29/05/2027 | 2 | Flujo cabecera–detalle: la venta | [Guía](docs/sesiones/S11_Flujo_Cabecera_Detalle.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s11/) |
| 12 | 31/05–05/06/2027 | 2 | **Evaluación de la Unidad II** | [Guía](docs/sesiones/S12_Evaluacion_Unidad_2.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s12/) |
| 13 | 07/06–12/06/2027 | 3 | Acceso, sesión y personalización | [Guía](docs/sesiones/S13_Acceso_Sesion_Personalizacion.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s13/) |
| 14 | 14/06–19/06/2027 | 3 | Comprobantes, reportes y distribución | [Guía](docs/sesiones/S14_Comprobantes_Reportes_Distribucion.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s14/) |
| 15 | 21/06–26/06/2027 | 3 | **Evaluación de la Unidad III** | [Guía](docs/sesiones/S15_Evaluacion_Unidad_3.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s15/) |
| 16 | 28/06–03/07/2027 | 3 | **Continuación de la evaluación** | [Guía](docs/sesiones/S16_Continuacion_Evaluacion.md) | [▶ Abrir](https://upeu271.github.io/271poo-corp-mimarket/interactivo/s16/) |

## Evaluación

| Componente | Producto de la unidad | Sesiones | Total |
|---|:---:|:---:|:---:|
| Unidad 1 · Fundamentos de la POO: **aplicación de consola orientada a objetos con datos en memoria** | 20 % | 5 % | 25 % |
| Unidad 2 · Escritorio con GUI y persistencia: **aplicación por capas con interfaz gráfica y base de datos** | 20 % | 5 % | 25 % |
| Unidad 3 · Proyecto integrador: **sistema funcional orientado a objetos para un proceso de negocio** | 30 % | 10 % | 40 % |
| Competencia general: Carácter y aprendizaje autónomo | — | — | 10 % |
| **Total** | | | **100 %** |

Nota mínima aprobatoria: **13**. Las evaluaciones de unidad son en las sesiones **6**, **12** y **15** (con continuación en la **16**).

## Proyecto final (solución de referencia)

La rama [`dev-ProdFinal`](https://github.com/upeu271/271poo-corp-mimarket/tree/dev-ProdFinal/proyecto/SysVentas) guarda,
en `proyecto/SysVentas`, el sistema completo al terminar la S14: el mismo que reconstruyen las guías. Úsalo para comparar
tu avance cuando te atasques, no para copiarlo: en la sustentación cada integrante explica y modifica su propio código.

```bash
git clone -b dev-ProdFinal https://github.com/upeu271/271poo-corp-mimarket.git
cd 271poo-corp-mimarket/proyecto/SysVentas
./mvnw javafx:run        # en Windows: .\mvnw.cmd javafx:run
```

Usuario `admin`, clave `admin123`. Los perfiles son **Root** (productos, clientes y ventas), **Administrador**
(productos y clientes) y **Reporte** (consulta de clientes).

## Estructura del repositorio

```text
271poo-corp-mimarket/
├── docs/                     # sitio MkDocs (una sola fuente para GitHub y Pages)
│   ├── index.md              # portada: calendario por unidad
│   ├── sesiones/             # una guía por sesión, con todo el código listo para copiar
│   ├── interactivo/          # explicaciones interactivas en HTML (abren con doble clic)
│   ├── proyecto-sello/       # brief, fichas de producto por unidad, rúbricas y matriz de competencias
│   ├── recursos/             # sysventas-recursos.zip (imágenes, CSS, idiomas) y estilos del sitio
│   └── assets/               # recorrido.svg
├── mkdocs.yml · overrides/   # configuración del sitio
├── PLANTILLA.md              # cómo crear y nombrar el repositorio de cada equipo
└── .github/                  # publicación en GitHub Pages
```

El proyecto terminado vive aparte, en la rama [`dev-ProdFinal`](https://github.com/upeu271/271poo-corp-mimarket/tree/dev-ProdFinal).

## Créditos

Curso de la Universidad Peruana Unión, EP Ingeniería de Sistemas. El código base proviene de
[dmamanipar/POO2026-2-G1](https://github.com/dmamanipar/POO2026-2-G1) (rama `dev-Sesion16`), reorganizado y ampliado
para el sílabo 2027-1. *MiMarket* es una organización ficticia.
