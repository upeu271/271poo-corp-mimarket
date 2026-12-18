# S15 - Evaluación de la Unidad III

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Procura con diligencia presentarte a Dios aprobado, como obrero que no tiene de qué avergonzarse» (2 Timoteo 2:15, RVR1960).

[🧩 Repasar con las explicaciones interactivas S13–S14](../interactivo/s15/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la **Unidad III - Proyecto Integrador de Aplicación de Escritorio** y el curso. El sílabo (del 21/06 al 26/06/2027) define dos actividades:

1. Resolver la evaluación teórico-práctica de los temas tratados en la materia.
2. Presentar y sustentar el **Sistema funcional orientado a objetos integrado para un proceso de negocio**.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad III es:

> Sistema de escritorio funcional que aplica programación orientada a objetos a un proceso de negocio, incorporando control de acceso, sesión, consultas, modelo de dominio, arquitectura por capas, persistencia, interfaz gráfica, evidencias y sustentación técnica.

La referencia es `SysVentas` completo (rama `main` tras S14). El producto de tu equipo es **tu** sistema, construido con la misma arquitectura. La ficha completa está en [`u3-producto.md`](../proyecto-sello/u3-producto.md).

### Lo que acumulaste en todo el curso

**Tabla 1. Del curso al producto final**

| Unidad | Sesiones | Qué aporta al sistema final |
|---|---|---|
| I | S1–S5 | Modelo de dominio, encapsulamiento, jerarquías, genéricos, excepciones. |
| II | S7–S11 | Interfaz JavaFX, capas con DI, persistencia JDBC, validación, flujo cabecera–detalle transaccional. |
| III | S13–S14 | Control de acceso, sesión, perfiles, preferencias, comprobantes, reportes y distribución. |

### Lista de verificación antes de presentarte

- [ ] El ejecutable (`jpackage`) abre en una computadora que **no** es la del equipo.
- [ ] El **manual de usuario** tiene una captura y los pasos de cada pantalla.
- [ ] El `README` describe arquitectura, modelo ER, cómo compilar y cómo ejecutar.
- [ ] Cada integrante documentó su **aporte individual** con enlaces a sus commits.
- [ ] El **tema o tópico no visto** que investigaste está integrado en el sistema y puedes explicar su fuente y tus decisiones.
- [ ] Preparaste el guion de demostración: login → operación principal → comprobante → reporte → cerrar sesión.

## 3. Evaluación teórico-práctica (todo el curso)

El docente puede tomarla escrita, oral o mixta.

**Tabla 2. Temario**

| Bloque | Qué puede evaluar el docente |
|---|---|
| Fundamentos (S1–S5) | Encapsulamiento, relaciones UML, herencia vs. composición, polimorfismo, `sealed`, genéricos, Streams, excepciones. |
| Escritorio y persistencia (S7–S11) | MVC, inyección de dependencias, JDBC seguro, transacciones, validación declarativa, `BigDecimal`. |
| Proyecto integrador (S13–S14) | Hash con sal, sesión, autorización por perfil, i18n, concurrencia con `Task`, reportes consistentes, distribución. |
| Patrones de diseño | Singleton, Template Method, Builder, Strategy, Decorator, Observer: dónde está cada uno en el sistema. |

Preguntas de referencia:

1. (S4, S11) ¿Por qué `Venta` hereda de `DocumentoComercial` pero **contiene** sus `VentaDetalle`?
2. (S5, S9) Explica cómo `AbstractJpaRepository` pasó de memoria a JDBC sin cambiar los servicios.
3. (S8) Señala en el código los seis patrones de diseño de la Tabla 2.
4. (S11) Narra paso a paso qué pasa en la base de datos si falla la tercera línea de una venta.
5. (S13) ¿Qué ve un atacante que roba la tabla `usuario`? ¿Qué no puede hacer con ello?
6. (S14) ¿Por qué el reporte de ventas no cuenta las ventas anuladas? Muéstralo en el SQL.
7. (S14) ¿Qué ocurre si generas un reporte grande en el hilo de JavaFX?

## 4. Sustentación

**Tabla 3. Distribución de tiempo por equipo**

| Momento | Tiempo | Propósito |
|---|---:|---|
| Presentación técnica | 10 min | Problema de negocio, arquitectura, modelo de dominio, decisiones de diseño. |
| Demo técnica | 8 min | Guion completo con un caso de éxito y uno de error controlado. |
| Preguntas individuales | 5 min por integrante | Dominio técnico y aporte propio (Tabla 2). |

**Tabla 4. Entregables obligatorios**

| Entregable | Evidencia mínima | Criterio de aceptación |
|---|---|---|
| Producto final | `u3-producto.md` adaptado, ejecutable `jpackage` | Funciona fuera del entorno de desarrollo. |
| Documentación | README, manual de usuario, diagramas de clases, capas y ER | Publicada y navegable. |
| Aporte individual | Tabla de aportes con commits enlazados | Coherente con el historial de Git. |
| Sustentación individual | Video pitch (1-3 min) y defensa | Autoría demostrada. |

Criterios mínimos de aceptación:

- El sistema incluye control de acceso, sesión asociada a las operaciones, CRUD, flujo cabecera–detalle, consultas con filtros y persistencia.
- El ejecutable abre en otra computadora.
- El sistema integra un tema o tópico no visto en clase, investigado e implementado por el equipo.
- Cada integrante responde individualmente al menos una pregunta de la Tabla 2.

## 5. Rúbrica de evaluación

La rúbrica (criterios cita literal del sílabo) vive en [`u3-producto.md`](../proyecto-sello/u3-producto.md); no se duplica aquí.

## 6. Actividad autónoma

Registra las observaciones del jurado y actualiza las evidencias, el manual de usuario y la entrega final del producto. Los equipos que no sustentaron hoy lo harán en [S16](S16_Continuacion_Evaluacion.md).
