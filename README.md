<h1 align="center">SysVentas · MiMarket</h1>

<h3 align="center">Sistema de ventas de escritorio<br />para un minimarket</h3>

<p align="center">Proyecto Sello del curso Programación Orientada a Objetos 2027-1<br />Docente: David Mamani Pari</p>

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
  <a href="#descripción-general">Descripción</a> &nbsp;·&nbsp;
  <a href="#módulos-principales">Módulos</a> &nbsp;·&nbsp;
  <a href="#roles-y-permisos">Roles</a> &nbsp;·&nbsp;
  <a href="#arquitectura">Arquitectura</a> &nbsp;·&nbsp;
  <a href="#cómo-usar-la-guía">Guía</a> &nbsp;·&nbsp;
  <a href="#entregables">Entregables</a> &nbsp;·&nbsp;
  <a href="https://upeu271.github.io/271poo-corp-mimarket/">Documentación</a>
</p>

---

## Descripción general

**SysVentas** es el proyecto de referencia del curso: un sistema de escritorio en Java para registrar las ventas de *MiMarket*, un minimarket de barrio. Este repositorio contiene la **guía interactiva** con la que cada estudiante lo construye sesión por sesión (con todo el código dentro de las guías) y, en la rama [`dev-ProdFinal`](https://github.com/upeu271/271poo-corp-mimarket/tree/dev-ProdFinal/proyecto/SysVentas), el **proyecto final terminado** como solución de referencia.

- **Unidad 1:** modelo de dominio orientado a objetos y CRUD en memoria desde consola.
- **Unidad 2:** interfaz JavaFX por capas, inyección de dependencias, JDBC con H2 y venta cabecera–detalle.
- **Unidad 3:** login con sesión y perfiles, idiomas y temas, comprobante PDF, reportes e instalador con `jpackage`.

## Módulos principales

| Módulo | Qué hace | Sesión |
|---|---|---|
| Productos, categorías, marcas, unidades | CRUD persistente con validación y búsqueda | S9–S10 |
| Clientes | CRUD y autocompletado en la venta | S10 |
| Venta | Carrito, IGV con `BigDecimal`, transacción y control de stock | S11 |
| Usuarios y acceso | Login con *hash*, sesión y menú por perfil | S13 |
| Comprobantes | PDF con QR e impresión de ticket | S14 |
| Reportes | Ventas por fecha, cliente y estado | S14 |

## Roles y permisos

| Rol | Puede |
|---|---|
| Root | Todo: productos, clientes, ventas y cierre de sesión. |
| Administrador | Productos y clientes (no registra ventas). |
| Reporte | Consulta de clientes. |

## Arquitectura

```mermaid
flowchart TB
    V["Vista · FXML + CSS"] --> C["Controladores JavaFX"]
    C --> S["Servicios"]
    S --> R["Repositorios JDBC"]
    R --> DB[("H2")]
    CTX["AppContext (DI)"] -.-> C & S & R
```

Patrones: Singleton, Factory (`controllerFactory`), Template Method (repositorios), Builder, Strategy (`Consumer`), Observer (propiedades JavaFX).

## Cómo usar la guía

1. Abre el sitio: <https://upeu271.github.io/271poo-corp-mimarket/>.
2. Crea tu repositorio de equipo (ver [PLANTILLA.md](PLANTILLA.md)) y sigue las guías **S1 → S16** en orden.
3. Antes de cada clase revisa la **explicación interactiva** de la sesión (`docs/interactivo/`).
4. Descarga los recursos gráficos desde `docs/recursos/sysventas-recursos.zip` cuando la guía lo indique (S7 y S13).

Para ver el sitio en local:

```bash
pip install mkdocs mkdocs-material pymdown-extensions
mkdocs serve
```

### Requisitos para construir SysVentas

- JDK 21 LTS, IntelliJ IDEA, Scene Builder 21 y Git.
- Maven descarga el resto: JavaFX 21, Lombok, H2, HikariCP, Hibernate Validator, OpenPDF, entre otras dependencias.

## Proyecto final (solución de referencia)

La rama [`dev-ProdFinal`](https://github.com/upeu271/271poo-corp-mimarket/tree/dev-ProdFinal/proyecto/SysVentas) guarda, en `proyecto/SysVentas`, el sistema completo al terminar S14, el mismo que reconstruyen las guías. Úsalo para comparar tu avance cuando te atasques, no para copiarlo: en la sustentación cada integrante debe explicar y modificar su propio código.

Para obtenerlo:

```powershell
git clone -b dev-ProdFinal https://github.com/upeu271/271poo-corp-mimarket.git
```

Ejecutar desde IntelliJ: abre la carpeta `proyecto/SysVentas`, espera a que Maven descargue las dependencias y ejecuta `pe.edu.upeu.sysventas.App`. Usuario `admin`, clave `admin123`.

Desde la terminal (Windows):

```powershell
cd 271poo-corp-mimarket/proyecto/SysVentas
.\mvnw.cmd javafx:run
```

Para el paquete distribuible: `.\mvnw.cmd -DskipTests package` deja el JAR y sus librerías en `target/dist`, y luego `jpackage` como indica la [guía S14](docs/sesiones/S14_Comprobantes_Reportes_Distribucion.md). La base de datos H2 se crea en `~/mimarket` la primera vez que se ejecuta.

## Entregables

| Unidad | Producto | Ficha |
|---|---|---|
| U1 | Aplicación de consola orientada a objetos con gestión de datos en memoria | [u1-producto](docs/proyecto-sello/u1-producto.md) |
| U2 | Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos | [u2-producto](docs/proyecto-sello/u2-producto.md) |
| U3 | Sistema funcional orientado a objetos integrado para un proceso de negocio | [u3-producto](docs/proyecto-sello/u3-producto.md) |

## Créditos

Código base: [dmamanipar/POO2026-2-G1](https://github.com/dmamanipar/POO2026-2-G1), rama `dev-Sesion16`, reorganizado y ampliado para el sílabo 2027-1.
