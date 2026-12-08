# Programación Orientada a Objetos - Producto de Unidad 2

**Plantilla-ejemplo del producto.** La estructura es obligatoria; el contenido se adapta al dominio del equipo. El ejemplo es **SysVentas** en JavaFX (sesiones S7–S11).

## Producto

**Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos.**

Aplicación de escritorio funcional que integra interfaz gráfica, arquitectura por capas, primer listado persistente, CRUD, objetos relacionados y un flujo de negocio mediante cabecera y detalle.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Proyecto JavaFX modular (`module-info`, FXML, CSS) | Vista y controlador (MVC) | S7 |
| `AppContext` + `controllerFactory` | Contenedor de dependencias (Singleton + Factory) | S8 |
| `TableViewHelper` genérico + menú principal | Componente reutilizable y navegación | S8 |
| `DatabaseConfig` (H2 + HikariCP) + `RepositoryJdbc<T>` | Persistencia con *Template Method* | S9 |
| CRUD persistente de productos y maestros | Formularios, tablas y eventos | S9 |
| Jakarta Validation + filtro en vivo + autocompletado | Validación, objetos relacionados y búsqueda | S10 |
| `Venta` + `VentaDetalle` con `TotalesVenta` (`BigDecimal`) | Flujo cabecera–detalle transaccional con control de stock | S11 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    V["FXML + CSS"] --> C["Controladores"]
    C --> S["Servicios · validación, totales, transacción"]
    S --> R["Repositorios JDBC"]
    R --> DB[("H2")]
    CTX["AppContext"] -.inyecta.-> C
    CTX -.inyecta.-> S
    CTX -.inyecta.-> R
```

## 2. Rúbrica de evaluación

Los criterios se copian literalmente del sílabo.

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Diseña e implementa una arquitectura por capas separando vista, controlador, servicio, entidades y acceso a datos. | 20 | CE-N1 | Capas limpias con interfaces e inyección por constructor desde un contenedor. | Capas correctas con alguna dependencia cruzada. | Controladores con SQL o lógica de negocio. | Todo en una clase. | |
| 2. Demuestra el flujo completo de persistencia mediante un primer listado presentado en la interfaz gráfica. | 10 | CE-N1 | Listado desde la BD con *pool* de conexiones y datos iniciales. | Listado persistente funcional. | Listado con datos en memoria. | Sin listado. | |
| 3. Implementa un CRUD persistente con formularios, tablas, eventos, validaciones y manejo de errores. | 20 | CE-N1 | CRUD completo en ≥3 maestros, validación declarativa y mensajes claros. | CRUD completo en 1–2 maestros. | CRUD parcial o sin validación. | Solo inserción. | |
| 4. Gestiona objetos relacionados y sus reglas de asociación. | 15 | CE-N1 | Combos y autocompletado con objetos; integridad referencial protegida. | Relaciones correctas con alguna regla faltante. | Relaciones por ID escrito a mano. | Sin relaciones. | |
| 5. Desarrolla un flujo de negocio mediante cabecera y detalle, incorporando cálculos, validaciones, actualización de estado y consistencia. | 20 | CE-N1 | Transacción atómica, `BigDecimal`, control de stock y estados. | Flujo completo sin transacción o con cálculos en `double`. | Solo cabecera o detalle sin cálculos. | No implementado. | |
| 6. Sustentación | 15 | CG | Cumple los 6 subaspectos. | Cumple 4–5. | Cumple 2–3. | Cumple 0–1. | |

Nota final = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

**Tabla 3. Subaspectos de la sustentación**

| Subaspecto | Qué observa |
|---|---|
| 1. Aporte individual | Cada integrante demuestra lo que construyó y lo modifica en vivo. |
| 2. Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| 3. Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| 4. Repositorio y estándares | *Topics* académicos, organización y *commits* ([guía](index.md)). |
| 5. MkDocs o equivalente | Documentación publicada, navegable y alineada. |
| 6. Pitch o demo ejecutiva | Introducción breve del producto y su avance. |

## 3. Trazabilidad

- **Sílabo:** Unidad II, sesiones 7–12; evaluación del producto 20 % y de sesiones 5 % (04/06/2027).
- **Competencia:** específica, dimensión 1.1 *Programación*, nivel 1 (ver [matriz](matriz-competencias.md)).
- **Guías:** [S7](../sesiones/S07_JavaFX_MVC.md) · [S8](../sesiones/S08_Capas_DI_Componentes.md) · [S9](../sesiones/S09_JDBC_CRUD_Persistente.md) · [S10](../sesiones/S10_Validacion_Relaciones_Busqueda.md) · [S11](../sesiones/S11_Flujo_Cabecera_Detalle.md) · [S12](../sesiones/S12_Evaluacion_Unidad_2.md).
