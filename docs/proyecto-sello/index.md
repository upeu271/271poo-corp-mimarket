# Guía del Proyecto Sello de Programación Orientada a Objetos

## 1. Propósito

El Proyecto Sello reúne las 16 sesiones de **Programación Orientada a Objetos** en un solo producto que crece unidad tras unidad. En las guías se construye **SysVentas**, el sistema de ventas de MiMarket, como ejemplo. Cada equipo replica esa arquitectura en **su propio dominio de negocio**: farmacia, ferretería, librería, restaurante, taller, etc.

### Competencia del proyecto

> Desarrolla aplicaciones de tipo escritorio utilizando el paradigma de la programación orientada a objetos para la búsqueda de soluciones innovadoras y eficientes, desenvolviéndose con creatividad y actitud proactiva.
> — Competencia específica del sílabo, dimensión 1.1 *Programación*.

### Competencias relacionadas

| Código | Competencia | Relación con el proyecto |
|---|---|---|
| CE (Programación, N1) | Competencia específica del curso (cita de arriba) | Se evalúa con las rúbricas de los productos U1, U2 y U3. |
| CG | Carácter y aprendizaje autónomo: *cultiva un carácter íntegro y autónomo, guiado por principios bíblicos y adventistas…* | Constancia en los *commits*, cumplimiento de hitos y honestidad en la autoría (10 %). |
| Perfil | Pensamiento de orden superior, ciencias de ingeniería, investigación formativa, gestión y desarrollo de software (nivel 1) | El curso aporta a estas competencias del perfil de egreso. |

## 2. El proyecto

Una **aplicación de escritorio en Java** para un proceso de negocio real de cabecera y detalle: venta, compra, pedido, préstamo o atención. Debe tener:

- un modelo de dominio con al menos 6 entidades relacionadas;
- arquitectura por capas (vista, controlador, servicio, repositorio, entidad) e inyección de dependencias;
- persistencia en base de datos relacional mediante JDBC;
- control de acceso con sesión, consultas y reportes, y un comprobante en PDF;
- un instalador o paquete ejecutable, manual de usuario y sustentación técnica.

No se considera Proyecto Sello:

- una copia de SysVentas cambiando solo nombres y colores: el dominio, las reglas y al menos un flujo deben ser propios;
- un CRUD aislado sin flujo de negocio cabecera–detalle;
- código generado que el estudiante no pueda explicar ni modificar en vivo;
- un producto que el estudiante no pueda defender técnicamente.

## 3. Evolución del proyecto

| Unidad | Temas principales | Evolución del proyecto |
|---|---|---|
| Unidad 1 | Clases, encapsulamiento, relaciones, herencia, interfaces, polimorfismo, genéricos, colecciones | Aplicación de consola orientada a objetos con gestión de datos en memoria. |
| Unidad 2 | JavaFX, MVC, capas, DI, JDBC, validación, cabecera–detalle | Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. |
| Unidad 3 | Login, sesión, i18n, temas, PDF, reportes, empaquetado | Sistema funcional orientado a objetos integrado para un proceso de negocio. |

### Alineamiento por sesiones

| Sesiones | Contenido central | Avance del proyecto |
|---|---|---|
| S1–S5 | Entorno, clases, modelado UML, herencia y polimorfismo, genéricos y CRUD | Modelo del dominio + CRUD en memoria con menú de consola. |
| S6 | Evaluación U1 | Producto U1 sustentado. |
| S7–S11 | JavaFX/MVC, capas/DI, JDBC, validación/búsqueda, venta cabecera–detalle | GUI por capas, CRUD persistente, flujo de negocio transaccional. |
| S12 | Evaluación U2 | Producto U2 sustentado. |
| S13–S14 | Acceso/sesión/personalización; comprobantes, reportes y distribución | Login, perfiles, PDF, reportes e instalador. |
| S15–S16 | Defensa técnica y evaluación final | Sustentación con aporte individual verificable. |

## 4. Cronograma

| Hito | Momento | Producto esperado |
|---|---|---|
| S2 | [Brief técnico](brief.md) | Dominio y alcance declarados. |
| S3 | Diagrama UML | Modelo de clases versionado en el repositorio. |
| S6 (23/04/2027) | Producto U1 | Aplicación de consola orientada a objetos con gestión de datos en memoria. |
| S12 (04/06/2027) | Producto U2 | Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. |
| S15 | Producto final | Sistema funcional orientado a objetos integrado para un proceso de negocio. |
| S16 (02/07/2027) | Cierre individual | Pendientes, versión final e instalador. |

## 5. Repositorio académico y *topics*

```text
campus-<sede>
semestre-2027-1
linea-<linea>
tipo-ps
poo
seccion-g<N>
grupo-<numero>-<nombre-proyecto>
```

Estándar oficial: [topics para repositorios académicos](https://upeuoficial.github.io/planb/anexos/estandar-topics-repositorios/).

## 6. Producto y evaluación por unidad

**Tabla 1. Producto y evaluación por unidad**

| Unidad | Producto | Peso | Evaluación |
|---|---|---:|---|
| Unidad 1 | [`u1-producto.md`](u1-producto.md) | 20 % + 5 % sesiones | [S6](../sesiones/S06_Evaluacion_Unidad_1.md) |
| Unidad 2 | [`u2-producto.md`](u2-producto.md) | 20 % + 5 % sesiones | [S12](../sesiones/S12_Evaluacion_Unidad_2.md) |
| Unidad 3 (Producto final) | [`u3-producto.md`](u3-producto.md) | 30 % + 10 % sesiones | [S15](../sesiones/S15_Evaluacion_Unidad_3.md) |
| Competencia general | Seguimiento del docente | 10 % | S16 |

El curso está articulado con Misión, Extensión Cultural y Proyección Social (10 % dentro de U3): el producto final debe beneficiar a un negocio o institución real de la comunidad.

## 7. Resultado esperado

Al finalizar el curso, el estudiante diseña, implementa y sustenta una aplicación de escritorio basada en objetos. La solución integra modelado del dominio, encapsulamiento, herencia, polimorfismo, colecciones, persistencia, componentes de acceso a datos, interfaz gráfica, control de acceso, sesión, consultas y organización modular del código.
