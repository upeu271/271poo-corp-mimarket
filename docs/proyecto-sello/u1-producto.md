# Programación Orientada a Objetos - Producto de Unidad 1

**Plantilla-ejemplo del producto.** La estructura es obligatoria; el contenido se adapta al dominio del equipo. El ejemplo es **MiMarketConsola** (sesiones S1–S5).

## Producto

**Aplicación de consola orientada a objetos con gestión de datos en memoria.**

Aplicación de consola funcional, desarrollada bajo el paradigma orientado a objetos. Modela las entidades del dominio con clases encapsuladas y relacionadas, aplica herencia, interfaces y polimorfismo cuando el diseño lo justifica, y gestiona los datos en memoria (registro, consulta, actualización y eliminación) con colecciones y genéricos, validando las entradas.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Proyecto Maven + repositorio GitHub | Estructura, ramas `sNN-*` y *pull requests* | S1 |
| Entidades encapsuladas (`Producto`, `Categoria`…) | Estado válido, invariantes y validación en *setters* | S2 |
| Diagrama UML + relaciones, `enum`, `record`, Lombok | Modelo del dominio completo | S3 |
| Jerarquía `DocumentoComercial` → `Venta` / `Compra`; `FormaPago` sellada | Herencia, clases abstractas, interfaces y polimorfismo | S4 |
| `Repositorio<T, ID>` genérico + servicios | CRUD en memoria con colecciones y excepciones propias | S5 |
| Menú de consola (`App`) | Demostración del CRUD y de una venta | S5 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    M["App · menú de consola"] --> S["Servicios · reglas y validaciones"]
    S --> R["RepositorioMemoria&lt;T, ID&gt; · List / Map"]
    R --> E["Entidades · Producto, Categoria, Cliente, Venta…"]
    E --> H["DocumentoComercial (abstracta)"]
    H --> V["Venta"]
    H --> C["Compra"]
```

## 2. Rúbrica de evaluación

Los criterios se copian literalmente del sílabo.

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Modela las entidades del dominio mediante clases con atributos, constructores y métodos coherentes con sus responsabilidades. | 20 | CE-N1 | ≥6 entidades con responsabilidades claras, constructores útiles y métodos de negocio. | Entidades completas con algún método de negocio débil. | Entidades como "bolsas de datos", sin comportamiento. | Menos de 3 entidades o incoherentes. | |
| 2. Aplica el encapsulamiento y una separación clara de responsabilidades entre las clases que componen la solución. | 15 | CE-N1 | Atributos privados, invariantes validadas y clases cohesivas. | Encapsulamiento correcto con alguna validación faltante. | *Getters*/*setters* sin validar; lógica mezclada en `main`. | Atributos públicos. | |
| 3. Representa las relaciones entre entidades (asociación, agregación o composición) y emplea herencia, interfaces o polimorfismo cuando el diseño del dominio lo justifica. | 20 | CE-N1 | UML coherente con el código; herencia e interfaces justificadas y usadas polimórficamente. | Relaciones correctas; herencia o polimorfismo poco aprovechado. | Relaciones por ID sueltas; herencia forzada. | Sin relaciones ni jerarquías. | |
| 4. Implementa las operaciones principales de gestión de datos en memoria (registro, consulta, actualización y eliminación) usando estructuras de datos dinámicas y validaciones de entrada. | 20 | CE-N1 | CRUD genérico reutilizado, excepciones propias y validación de entradas. | CRUD completo para las entidades principales. | CRUD parcial o sin validaciones. | Solo registro y listado. | |
| 5. Ejecuta y demuestra el funcionamiento de la aplicación desde la consola, y presenta evidencias verificables del producto. | 10 | CE-N1 | Demo fluida, README con capturas y *commits* por sesión. | Demo correcta con evidencias incompletas. | La demo falla en algún flujo. | No ejecuta. | |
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

- **Sílabo:** Unidad I, sesiones 1–6; evaluación del producto 20 % y de sesiones 5 % (23/04/2027).
- **Competencia:** específica, dimensión 1.1 *Programación*, nivel 1 (ver [matriz](matriz-competencias.md)).
- **Guías:** [S1](../sesiones/S01_Entorno_Repaso_Fundamentos.md) · [S2](../sesiones/S02_Clases_Objetos_Encapsulamiento.md) · [S3](../sesiones/S03_Modelado_Dominio_Relaciones.md) · [S4](../sesiones/S04_Herencia_Interfaces_Polimorfismo.md) · [S5](../sesiones/S05_Genericos_Colecciones_CRUD.md) · [S6](../sesiones/S06_Evaluacion_Unidad_1.md).
