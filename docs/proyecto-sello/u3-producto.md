# Programación Orientada a Objetos - Producto de Unidad 3

**Plantilla-ejemplo del producto final.** La estructura es obligatoria; el contenido se adapta al dominio del equipo. El ejemplo es **SysVentas final**, construido en las sesiones S13–S16.

## Producto

**Sistema funcional orientado a objetos integrado para un proceso de negocio.**

Sistema de escritorio funcional que aplica programación orientada a objetos a un proceso de negocio, incorporando control de acceso, sesión, consultas, modelo de dominio, arquitectura por capas, persistencia, interfaz gráfica, un tema o tópico investigado e implementado por el estudiante, evidencias y sustentación técnica.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Login con contraseña con *hash* + `SessionManager` | Control de acceso y sesión activa | S13 |
| Menú por perfil (Root, Administrador, Reporte) | Autorización | S13 |
| Venta asociada al usuario en sesión | Trazabilidad de operaciones | S13 |
| Idiomas (`ResourceBundle`) y temas CSS | Personalización | S13 |
| Comprobante en PDF (OpenPDF) e impresión | Evidencia del proceso | S14 |
| Reportes con filtros por fecha, cliente y estado | Consultas sobre el flujo principal | S14 |
| Paquete `jpackage` (*app-image* o instalador) | Distribución | S14 |
| Tema o tópico no visto en clase, investigado e implementado | Investigación formativa | S13–S14 |
| Manual de usuario + MkDocs del equipo | Documentación | S14–S15 |

**Figura 1. Producto final completo**

```mermaid
flowchart TB
    L["Login"] --> SM["SessionManager"]
    SM --> M["Menú por perfil"]
    M --> V["Venta · cabecera–detalle"]
    M --> CR["CRUD maestros"]
    M --> RP["Reportes y filtros"]
    V --> PDF["Comprobante PDF"]
    V --> S["Servicios"]
    CR --> S
    RP --> S
    S --> R["Repositorios JDBC"] --> DB[("H2 · ~/mimarket")]
```

## 2. Rúbrica de evaluación

Los criterios se copian literalmente del sílabo. El cuarto criterio es la sustentación y se califica con los subaspectos de la Tabla 3. El quinto criterio (investigación formativa) se evidencia con el tema propuesto en S13, implementado en S14 y documentado con su fuente.

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Implementa control de acceso, sesión activa y asociación del usuario con las operaciones realizadas. | 20 | CE-N1 | Contraseñas con *hash*, menú por perfil y usuario registrado en cada operación. | Login y sesión correctos; perfil sin efecto en el menú. | Login con contraseña en texto plano. | Sin control de acceso. | |
| 2. Construye consultas y filtros sobre el flujo principal y presenta resultados consistentes. | 15 | CE-N1 | Filtros combinados, totales correctos y exportación o PDF. | Consultas correctas con un solo filtro. | Listados sin filtros. | Sin consultas. | |
| 3. Desarrolla un sistema funcional para un caso de negocio. | 25 | CE-N1 | Sistema completo, instalable y estable para un negocio real. | Funcional con fallos menores. | Flujos incompletos. | No ejecuta. | |
| 4. Sustenta técnicamente la arquitectura, decisiones de diseño, aporte individual y funcionamiento del producto final. | 25 | CE-N1 + CG | Cumple los 6 subaspectos. | Cumple 4–5. | Cumple 2–3. | Cumple 0–1. | |
| 5. Investiga temas o tópicos no vistos e implementa en su aplicación funcional. | 15 | CE-N1 + CG | Tema no visto con fuente citada, implementado, integrado al producto y explicado con sus decisiones. | Implementado e integrado, con explicación o fuente parcial. | Investigado y descrito, pero no integrado al producto. | No presenta tema investigado. | |

Nota final = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

**Tabla 3. Subaspectos de la sustentación**

| Subaspecto | Qué observa |
|---|---|
| 1. Aporte individual | Cada integrante demuestra lo que construyó y lo modifica en vivo. |
| 2. Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| 3. Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| 4. Repositorio y estándares | *Topics* académicos, organización y *commits* ([guía](index.md)). |
| 5. MkDocs o equivalente | Documentación publicada, navegable y alineada, con el manual de usuario. |
| 6. Pitch o demo ejecutiva | Introducción breve del producto y su impacto en el negocio beneficiario. |

## 3. Trazabilidad

- **Sílabo:** Unidad III, sesiones 13–16; evaluación del producto 30 % (incluye 10 % del curso articulado de Misión, Extensión Cultural y Proyección Social) y de sesiones 10 % (02/07/2027).
- **Competencia:** específica, dimensión 1.1 *Programación*, nivel 1, y competencia general (ver [matriz](matriz-competencias.md)).
- **Guías:** [S13](../sesiones/S13_Acceso_Sesion_Personalizacion.md) · [S14](../sesiones/S14_Comprobantes_Reportes_Distribucion.md) · [S15](../sesiones/S15_Evaluacion_Unidad_3.md) · [S16](../sesiones/S16_Continuacion_Evaluacion.md).
