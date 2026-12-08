# S4 - Herencia, interfaces y polimorfismo

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Hay diversidad de operaciones, pero Dios, que hace todas las cosas en todos, es el mismo» (1 Corintios 12:6, RVR1960).

[🧩 Abrir la explicación interactiva de S4](../interactivo/s04/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Una **venta** y una **compra** se parecen mucho: ambas tienen serie, número, base imponible, IGV y total. Pero no son iguales: la venta tiene un cliente y la compra un proveedor. ¿Copias el código dos veces? No: lo común va en una clase **padre** y cada hija agrega lo suyo. Y cuando doña Rosa cobre, el cliente podrá pagar en efectivo, con Yape o con tarjeta: tres formas **distintas** de hacer **lo mismo**. Eso es **polimorfismo**.

### 1.2 Índice

1. Generalización y especialización: `extends`, `super`, sobrescritura (`@Override`).
2. Clases abstractas.
3. Interfaces con métodos `default` y `static` (realización).
4. Polimorfismo y enlace dinámico; principio de sustitución de Liskov.
5. Composición frente a herencia; jerarquías selladas (`sealed`) y *pattern matching*.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Identificar** relaciones *es-un* del dominio e **implementar** una jerarquía con clase abstracta.
- **Definir** contratos mediante interfaces y una jerarquía sellada, y **probar** el comportamiento polimórfico.

### 1.4 Producto de sesión

En `MiMarketConsola`: la clase abstracta `DocumentoComercial` con sus hijas `Venta` y `Compra` (cada una con su detalle por **composición**: `VentaDetalle`, `CompraDetalle`), la interfaz sellada `consola.pago.FormaPago` con los records `PagoEfectivo`, `PagoYape` y `PagoTarjeta`, y el programa `consola.DemoVenta` que calcula el total polimórficamente y describe cada pago con `switch` y *pattern matching*.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva (enlace dinámico) y su quiz. | Explicación interactiva de S4. |
| Clase presencial | Detección de relaciones *es-un* en el dominio, codificación guiada y experimento LSP. | Pasos 3.1 a 3.6 de esta guía. |
| Evaluación formativa | Defensa: "¿qué método se ejecuta en esta línea?". | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el método que sabía demasiado

Un programador escribió `cobrar(String tipo, double monto)` con un `if` por cada forma de pago: `if (tipo.equals("efectivo")) ... else if (tipo.equals("yape")) ...`. Cuando el negocio agregó "Plin", tuvo que modificar ese método (y otros cinco parecidos). Se olvidó de uno y el sistema empezó a responder "forma de pago desconocida" en el reporte de caja.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S3, ¿qué relación UML vimos que todavía no implementamos? (pista: generalización).

**Comprensión**

1. ¿Cómo evitarías que agregar "Plin" obligue a modificar código que ya funciona?
2. ¿Qué ventaja tendría que el compilador te avise si olvidaste una forma de pago?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos de la Programación Orientada a Objetos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de consola orientada a objetos con gestión de datos en memoria (`MiMarketConsola`).
- Avance del producto en esta sesión: documentos comerciales (venta, compra) y formas de pago polimórficas.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1 · Entorno y repaso<br/>(listas paralelas)"] --> B["S2 · Clases y objetos<br/>(Producto, Categoria)"]
    B --> C["S3 · Modelo del dominio<br/>(UML, enum, record, Lombok)"]
    C --> D["S4 · Herencia e interfaces<br/>(DocumentoComercial, FormaPago)"]
    D --> E["S5 · Genéricos y CRUD en memoria<br/>(Repositorio + Servicio + Menú)"]
    E --> F["S6 · Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C done;
    class D today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Jerarquías de la sesión**

```mermaid
classDiagram
    class DocumentoComercial {
        <<abstract>>
        -Long id
        -double precioBase
        -double igv
        -double precioTotal
        -String serie
        -String numDoc
        -String tipoDoc
        +calcularTotal()* double
    }
    class Venta {
        -Cliente dniruc
        -Usuario idUsuario
        -LocalDate fechaGener
        -List~VentaDetalle~ detalleVenta
        +calcularTotal() double
    }
    class Compra {
        -Proveedor idProveedor
        -LocalDate fechaComp
        -List~CompraDetalle~ detalleCompra
        +calcularTotal() double
    }
    class FormaPago {
        <<sealed interface>>
        +procesar(double) boolean
        +comprobante(double) String
        +validarMonto(double)$
    }
    class PagoEfectivo { <<record>> }
    class PagoYape { <<record>> }
    class PagoTarjeta { <<record>> }
    DocumentoComercial <|-- Venta
    DocumentoComercial <|-- Compra
    Venta *-- "1..*" VentaDetalle : composición
    Compra *-- "1..*" CompraDetalle
    FormaPago <|.. PagoEfectivo
    FormaPago <|.. PagoYape
    FormaPago <|.. PagoTarjeta
```

Lectura del diagrama: la flecha con triángulo vacío y línea sólida es **herencia** (`extends`); con línea punteada es **realización** (`implements`). `calcularTotal()*` (cursiva en UML) es **abstracto**: cada hija decide cómo calcularlo. El rombo lleno es **composición**: el detalle de una venta no existe sin la venta.

### 2.2 Herencia: `extends`, `super` y `@Override`

- `class Venta extends DocumentoComercial`: `Venta` **es un** `DocumentoComercial` y hereda sus atributos y métodos.
- `super(...)` llama al constructor del padre; `super.metodo()` llama a la versión del padre.
- `@Override` marca que **sobrescribes** un método heredado; si te equivocas en el nombre, el compilador te avisa.
- Con Lombok, `@Builder` no conoce los campos del padre: por eso usamos **`@SuperBuilder`** en el padre y en las hijas. `@ToString(callSuper = true)` y `@EqualsAndHashCode(callSuper = true)` incluyen los campos del padre.

### 2.3 Clases abstractas

Una clase **`abstract`** no se puede instanciar (`new DocumentoComercial()` no compila) y puede tener métodos **abstractos** (sin cuerpo) que las hijas **deben** implementar. Úsala cuando las hijas comparten **estado y código**.

### 2.4 Interfaces, `default` y `static`

Una **interfaz** es un **contrato**: dice *qué* se puede hacer, no *cómo*. Una clase la **realiza** con `implements` y puede realizar varias.

- Método **`default`**: tiene cuerpo; las implementaciones lo heredan o lo sobrescriben (`PagoTarjeta` sobrescribe `comprobante`).
- Método **`static`**: utilidad del contrato, se invoca con el nombre de la interfaz (`FormaPago.validarMonto(m)`).

### 2.5 Polimorfismo, enlace dinámico y Liskov

```java
DocumentoComercial doc = venta;     // tipo de la variable: el padre
double total = doc.calcularTotal(); // se ejecuta Venta.calcularTotal()
```

- **Polimorfismo**: una variable del tipo padre puede referenciar cualquier hija, y la misma llamada hace cosas distintas según el objeto.
- **Enlace dinámico**: la JVM decide **en tiempo de ejecución** qué método ejecutar, mirando el objeto real, no la variable.
- **Principio de sustitución de Liskov (LSP)**: donde el programa espera un padre, debe poder usarse **cualquier** hija sin sorpresas. Si una hija lanza "no soportado" en un método del padre, la jerarquía está mal diseñada.

### 2.6 Composición frente a herencia; `sealed` y *pattern matching*

- **Herencia** = *es-un* (una venta **es un** documento). **Composición** = *tiene-un* (una venta **tiene** detalles). Ante la duda, prefiere composición: es más flexible.
- Una interfaz **`sealed ... permits A, B, C`** limita quién puede implementarla. Ventaja: el compilador **conoce todas** las variantes y puede verificar que un `switch` las cubra todas:

```java
return switch (fp) {
    case PagoEfectivo e -> "Efectivo (recibido S/ " + e.recibido() + ")";
    case PagoYape y     -> "Yape " + y.celular();
    case PagoTarjeta t  -> "Tarjeta " + t.numeroEnmascarado();
};  // sin default: si agregas PagoPlin a "permits", aquí aparece un error de compilación
```

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** implementar la jerarquía de documentos comerciales y la jerarquía sellada de formas de pago, y probar el polimorfismo con `DemoVenta` (Producto de la sesión en 1.4).

**Propósito de la actividad:** reutilizar código con herencia y extender el sistema sin modificar lo que ya funciona.

**Orientaciones metodológicas:** antes de cada archivo, predice en voz alta qué métodos heredará; después compruébalo con *File Structure* (Ctrl+F12).

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Crear la clase abstracta `DocumentoComercial`.
- **3.3** Crear `Venta` y `VentaDetalle` (herencia + composición).
- **3.4** Crear `Compra` y `CompraDetalle`.
- **3.5** Crear la jerarquía sellada `FormaPago`.
- **3.6** Probar el polimorfismo con `DemoVenta`.

### 3.1 Verificar el punto de partida

- [ ] S3 integrado en `main` (modelo con Lombok). Crea la rama `s04-herencia`.

**Producto del paso:** rama creada; el proyecto compila.

### 3.2 Crear la clase abstracta `DocumentoComercial`

```java title="src/main/java/pe/edu/upeu/sysventas/model/DocumentoComercial.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Generalización de Venta y Compra: todo documento comercial tiene serie, número,
 * tipo y montos. No se puede instanciar: es abstracta.
 */
@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class DocumentoComercial {
    private Long id;
    private double precioBase;
    private double igv;
    private double precioTotal;
    private String serie;
    private String numDoc;
    private String tipoDoc;

    /** Cada subclase decide cómo se calcula su total (polimorfismo). */
    public abstract double calcularTotal();
}
```

**Producto del paso:** compila. Intenta `new DocumentoComercial()` en cualquier `main`: el error `is abstract; cannot be instantiated` confirma el diseño.

### 3.3 Crear `Venta` y `VentaDetalle` (herencia + composición)

```java title="src/main/java/pe/edu/upeu/sysventas/model/Venta.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Venta extends DocumentoComercial {
    private Cliente dniruc;                  // asociación con el cliente
    private Usuario idUsuario;               // quién registró la venta
    private LocalDate fechaGener;
    private List<VentaDetalle> detalleVenta; // composición: el detalle vive dentro de la venta

    /** Total de la venta = suma de los subtotales de su detalle. */
    @Override
    public double calcularTotal() {
        if (detalleVenta == null) return 0;
        return detalleVenta.stream().mapToDouble(VentaDetalle::getSubtotal).sum();
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/model/VentaDetalle.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaDetalle {
    private Long idVentaDetalle;
    private Double pu;
    private Double cantidad;
    private Double descuento;
    private Double subtotal;
    @ToString.Exclude            // evita el ciclo Venta -> detalle -> Venta -> ... en toString()
    @EqualsAndHashCode.Exclude   // y en equals()/hashCode()
    private Venta idVenta;
    private Producto idProducto;
}
```

- `calcularTotal()` recorre el detalle con un *stream* (lo profundizarás en S5): suma los subtotales.
- `VentaDetalle` apunta a su `Venta` (`idVenta`) y `Venta` a sus detalles: es una referencia **en los dos sentidos**. Por eso `@ToString.Exclude` y `@EqualsAndHashCode.Exclude` en `idVenta`: sin ellos, `toString()` de la venta imprime el detalle, que imprime la venta, que imprime el detalle... hasta `StackOverflowError`.

**Producto del paso:** ambas clases compilan.

### 3.4 Crear `Compra` y `CompraDetalle`

```java title="src/main/java/pe/edu/upeu/sysventas/model/Compra.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Compra extends DocumentoComercial {
    private Proveedor idProveedor;
    private Usuario idUsuario;
    private LocalDate fechaComp;
    private LocalDate fechaReg;
    private List<CompraDetalle> detalleCompra;

    /** En la compra el total también sale del detalle, pero el costo es el precio del proveedor. */
    @Override
    public double calcularTotal() {
        if (detalleCompra == null) return 0;
        return detalleCompra.stream().mapToDouble(CompraDetalle::getSubtotal).sum();
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/model/CompraDetalle.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraDetalle {
    private Long idCompraDetalle;
    private Double pu;
    private Double cantidad;
    private Double subtotal;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Compra idCompra;
    private Producto idProducto;
}
```

**Producto del paso:** ambas clases compilan. `Venta` y `Compra` comparten 7 atributos sin repetir una sola línea.

### 3.5 Crear la jerarquía sellada `FormaPago`

- [ ] Crea el paquete `pe.edu.upeu.sysventas.consola.pago` con estos archivos:

```java title="src/main/java/pe/edu/upeu/sysventas/consola/pago/FormaPago.java"
package pe.edu.upeu.sysventas.consola.pago;

/**
 * Jerarquía SELLADA: solo las clases listadas en "permits" pueden implementarla.
 * Así el compilador sabe todas las formas de pago posibles.
 */
public sealed interface FormaPago permits PagoEfectivo, PagoYape, PagoTarjeta {

    /** Cada forma de pago procesa el cobro a su manera (polimorfismo). */
    boolean procesar(double monto);

    /** Método default: comportamiento común que las implementaciones pueden reutilizar o sobrescribir. */
    default String comprobante(double monto) {
        return "Pago de S/ %.2f con %s".formatted(monto, getClass().getSimpleName());
    }

    /** Método static: utilidad del contrato, se llama como FormaPago.validarMonto(...). */
    static void validarMonto(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/consola/pago/PagoEfectivo.java"
package pe.edu.upeu.sysventas.consola.pago;

public record PagoEfectivo(double recibido) implements FormaPago {
    @Override
    public boolean procesar(double monto) {
        FormaPago.validarMonto(monto);
        if (recibido < monto) {
            System.out.println("Efectivo insuficiente");
            return false;
        }
        System.out.printf("Recibido S/ %.2f · Vuelto S/ %.2f%n", recibido, recibido - monto);
        return true;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/consola/pago/PagoYape.java"
package pe.edu.upeu.sysventas.consola.pago;

public record PagoYape(String celular) implements FormaPago {
    @Override
    public boolean procesar(double monto) {
        FormaPago.validarMonto(monto);
        System.out.printf("Solicitando S/ %.2f vía Yape al %s%n", monto, celular);
        return true;
    }
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/consola/pago/PagoTarjeta.java"
package pe.edu.upeu.sysventas.consola.pago;

public record PagoTarjeta(String numeroEnmascarado) implements FormaPago {
    @Override
    public boolean procesar(double monto) {
        FormaPago.validarMonto(monto);
        System.out.printf("Autorizando S/ %.2f en la tarjeta %s%n", monto, numeroEnmascarado);
        return true;
    }

    @Override
    public String comprobante(double monto) {   // sobrescribe el método default
        return "Voucher tarjeta " + numeroEnmascarado + " por S/ " + "%.2f".formatted(monto);
    }
}
```

Los `record` son implícitamente `final`: cumplen la regla de que las clases permitidas de una jerarquía sellada sean `final`, `sealed` o `non-sealed`.

**Producto del paso:** el paquete `pago` compila.

**Error frecuente:** `class is not allowed to extend sealed class: FormaPago`: creaste una implementación que no está en `permits`, o está en otro paquete fuera del mismo módulo.

### 3.6 Probar el polimorfismo con `DemoVenta`

```java title="src/main/java/pe/edu/upeu/sysventas/consola/DemoVenta.java"
package pe.edu.upeu.sysventas.consola;

import pe.edu.upeu.sysventas.consola.pago.FormaPago;
import pe.edu.upeu.sysventas.consola.pago.PagoEfectivo;
import pe.edu.upeu.sysventas.consola.pago.PagoTarjeta;
import pe.edu.upeu.sysventas.consola.pago.PagoYape;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** S4: herencia, clase abstracta, polimorfismo y jerarquía sellada en acción. */
public class DemoVenta {

    public static void main(String[] args) {
        Producto leche = Producto.builder().idProducto(1L).nombre("Leche Gloria 1 L")
                .tipoProducto(TipoProducto.PRODUCTO).pu(4.50).stock(24.0).build();
        Producto arroz = Producto.builder().idProducto(2L).nombre("Arroz Costeño 1 kg")
                .tipoProducto(TipoProducto.PRODUCTO).pu(4.20).stock(50.0).build();

        Cliente cliente = Cliente.builder().dniruc("00000000").nombres("Clientes varios")
                .tipoDocumento(TipoDocumento.DNI).build();

        List<VentaDetalle> detalle = new ArrayList<>();
        detalle.add(VentaDetalle.builder().idProducto(leche).cantidad(2.0).pu(leche.getPu())
                .descuento(0.0).subtotal(2 * leche.getPu()).build());
        detalle.add(VentaDetalle.builder().idProducto(arroz).cantidad(3.0).pu(arroz.getPu())
                .descuento(0.0).subtotal(3 * arroz.getPu()).build());

        Venta venta = Venta.builder()            // @SuperBuilder: incluye los campos del padre
                .serie("B001").numDoc("00000001").tipoDoc("Boleta")
                .dniruc(cliente).fechaGener(LocalDate.now())
                .detalleVenta(detalle)
                .build();

        // Polimorfismo: la variable es del tipo padre, el objeto es una Venta.
        DocumentoComercial doc = venta;
        double total = doc.calcularTotal();          // enlace dinámico: se ejecuta Venta.calcularTotal()
        venta.setPrecioTotal(total);
        venta.setPrecioBase(Math.round(total / 1.18 * 100.0) / 100.0);
        venta.setIgv(Math.round((total - venta.getPrecioBase()) * 100.0) / 100.0);
        System.out.printf("Base S/ %.2f · IGV S/ %.2f · Total S/ %.2f%n",
                venta.getPrecioBase(), venta.getIgv(), venta.getPrecioTotal());

        // Una lista del tipo padre puede guardar ventas y compras.
        List<DocumentoComercial> documentos = List.of(venta,
                Compra.builder().serie("F001").numDoc("123").detalleCompra(List.of(
                        CompraDetalle.builder().idProducto(arroz).cantidad(10.0).pu(3.5).subtotal(35.0).build()
                )).build());
        for (DocumentoComercial d : documentos) {
            System.out.println(d.getClass().getSimpleName() + " " + d.getSerie() + " -> S/ " + d.calcularTotal());
        }

        // Jerarquía sellada + pattern matching con switch (Java 21).
        List<FormaPago> pagos = List.of(new PagoEfectivo(50), new PagoYape("987654321"),
                new PagoTarjeta("**** 4321"));
        for (FormaPago fp : pagos) {
            fp.procesar(total);
            System.out.println("  " + describir(fp) + " | " + fp.comprobante(total));
        }
    }

    /** El switch es exhaustivo: si agregas otra forma de pago sellada, el compilador te avisa. */
    static String describir(FormaPago fp) {
        return switch (fp) {
            case PagoEfectivo e -> "Efectivo (recibido S/ " + e.recibido() + ")";
            case PagoYape y -> "Yape " + y.celular();
            case PagoTarjeta t -> "Tarjeta " + t.numeroEnmascarado();
        };
    }
}
```

- [ ] Ejecútalo. Salida esperada:

```text
Base S/ 18.31 · IGV S/ 3.29 · Total S/ 21.60
Venta B001 -> S/ 21.6
Compra F001 -> S/ 35.0
Recibido S/ 50.00 · Vuelto S/ 28.40
  Efectivo (recibido S/ 50.0) | Pago de S/ 21.60 con PagoEfectivo
Solicitando S/ 21.60 vía Yape al 987654321
  Yape 987654321 | Pago de S/ 21.60 con PagoYape
Autorizando S/ 21.60 en la tarjeta **** 4321
  Tarjeta **** 4321 | Voucher tarjeta **** 4321 por S/ 21.60
```

- [ ] **Experimento 1 (enlace dinámico):** pon un *breakpoint* dentro de `Venta.calcularTotal()` y ejecuta en Debug. Aunque la llamada es `doc.calcularTotal()` (variable de tipo padre), el depurador se detiene en `Venta`.
- [ ] **Experimento 2 (sealed):** agrega `PagoPlin` a `permits` **sin** crear el `case` en `describir`. Lee el error de compilación y luego complétalo.

```java
public record PagoPlin(String celular) implements FormaPago {
    @Override
    public boolean procesar(double monto) {
        FormaPago.validarMonto(monto);
        System.out.printf("Solicitando S/ %.2f vía Plin al %s%n", monto, celular);
        return true;
    }
}
```

**Producto del paso:** salida correcta y captura del error de compilación del experimento 2.

**Evidencia de aprendizaje:** jerarquía abstracta con composición, interfaz sellada con `default`/`static` y demostración de polimorfismo (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `cannot find symbol: method serie(String)` en `Venta.builder()` | Usaste `@Builder` en vez de `@SuperBuilder`. | `@SuperBuilder` en `DocumentoComercial`, `Venta` y `Compra`. |
| `Venta is not abstract and does not override abstract method calcularTotal()` | Falta implementar el método abstracto. | Agrega `@Override public double calcularTotal()`. |
| `StackOverflowError` al imprimir una venta | Referencia circular venta ↔ detalle en `toString`. | `@ToString.Exclude` en `VentaDetalle.idVenta`. |
| `the switch expression does not cover all possible input values` | Falta un `case` de la jerarquía sellada. | Agrega el `case` que falta (¡el compilador te ayudó!). |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega la clase `NotaCredito extends DocumentoComercial` cuyo `calcularTotal()` devuelva el `precioTotal` en negativo. Inclúyela en la lista `documentos` de `DemoVenta`.

    ??? success "Solución"
        ```java
        @Data @SuperBuilder @NoArgsConstructor
        @EqualsAndHashCode(callSuper = true) @ToString(callSuper = true)
        public class NotaCredito extends DocumentoComercial {
            private String motivo;
            @Override public double calcularTotal() { return -getPrecioTotal(); }
        }
        ```

=== "🥈 Intermedio"
    Crea la interfaz `Descontable` con un método `double aplicarDescuento(double porcentaje)` y un `default` que limite el porcentaje a 30 %. Haz que `Venta` la implemente además de heredar.

    ??? tip "Pista"
        `public class Venta extends DocumentoComercial implements Descontable`. Una clase hereda de **una** clase pero puede implementar **varias** interfaces.

=== "🥇 Avanzado"
    Rompe Liskov a propósito: crea `VentaGratuita extends Venta` cuyo `calcularTotal()` lance `UnsupportedOperationException`. Ejecuta el bucle de `documentos` y explica por qué el diseño es incorrecto y cómo lo resolverías con composición.

    ??? success "Discusión"
        El bucle espera que **todo** `DocumentoComercial` sepa calcular su total; la subclase rompe esa promesa y el programa falla donde antes funcionaba. Solución: una venta gratuita es una `Venta` normal con un **descuento del 100 %** (un objeto `Descuento` compuesto dentro de la venta), no una subclase con comportamiento roto.

### ✅ Autoevaluación

??? question "1. ¿Qué método se ejecuta en `DocumentoComercial d = compra; d.calcularTotal();`?"
    `Compra.calcularTotal()`: el enlace dinámico mira el objeto real.

??? question "2. ¿Cuándo usar clase abstracta y cuándo interfaz?"
    Clase abstracta: las hijas comparten **estado y código** (atributos comunes). Interfaz: solo un **contrato** de comportamiento que clases no relacionadas pueden cumplir.

??? question "3. ¿Para qué sirve `sealed`?"
    Para cerrar la lista de implementaciones: el compilador puede comprobar que un `switch` cubra todos los casos.

??? question "4. ¿Por qué `VentaDetalle` y `Venta` es composición y no agregación?"
    Porque una línea de detalle no tiene sentido sin su venta: se crea con ella y se borra con ella.

??? question "5. ¿Qué dice el principio de Liskov con tus palabras?"
    Si un método funciona con el padre, debe funcionar con cualquier hija sin cambiar su comportamiento esperado.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Identifica en tu dominio una relación *es-un* real e impleméntala con una clase abstracta y al menos dos hijas con un método abstracto.
2. Define una interfaz con un método `default` y uno `static`, implementada por dos clases.
3. Convierte una jerarquía en `sealed` y úsala en un `switch` con *pattern matching*.
4. Encuentra (o provoca) un caso de herencia inadecuada y **refactorízalo a composición**, explicando la decisión.

### 4.2 Propósito

Aplicar herencia e interfaces solo donde el dominio lo justifica y saber defender cuándo preferir composición.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S04_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué caso de tu dominio resolviste con composición en lugar de herencia y por qué fue mejor?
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
- Hay una jerarquía con clase abstracta y dos hijas, una interfaz con `default` y `static`, y una jerarquía `sealed` usada en un `switch`.
- Se documenta una refactorización de herencia a composición con su justificación.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Señala una línea de tu código donde ocurre enlace dinámico y di qué método se ejecuta.
2. ¿Qué pasaría en tu `switch` si agregas una nueva implementación a la jerarquía sellada?
3. ¿Por qué tu relación es *es-un* y no *tiene-un*?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Jerarquía con clase abstracta justificada por el dominio | 25 | Relación *es-un* real, método abstracto y `super`/`@Override` correctos. | Jerarquía correcta con justificación débil. | Herencia forzada. | Sin jerarquía. | |
| 2. Contratos con interfaces y jerarquía sellada | 25 | Interfaz con `default`/`static` y `sealed` con `switch` exhaustivo. | Falta `default` o `static`. | Interfaz sin `sealed`. | Sin interfaces. | |
| 3. Comportamiento polimórfico probado | 25 | Demo con lista del tipo padre y evidencia del enlace dinámico en el depurador. | Demo sin depurador. | Demo parcial. | Sin demo. | |
| 4. Decisión composición vs. herencia* | 25 | Refactorización realizada y argumentada (incluye LSP). | Argumentada sin refactorizar. | Mención superficial. | No aborda. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Prueba `instanceof` con patrón: `if (doc instanceof Venta v && v.getDniruc() != null) { ... }`. Y una **clase anónima** que implemente una interfaz no sellada en el momento: `Runnable r = new Runnable() { public void run() { System.out.println("Hola"); } };`.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** la herencia reutiliza lo común (`DocumentoComercial`) y las hijas especializan; una clase abstracta obliga a implementar métodos; las interfaces definen contratos con `default` y `static`. El polimorfismo y el enlace dinámico permiten tratar distintos objetos de forma uniforme, y `sealed` + `switch` hacen que el compilador vigile que no olvides un caso.

**Dinámica participativa:** "¿Herencia o composición?": el docente lanza pares (Cliente–Persona, Venta–Detalle, Yape–FormaPago) y la clase vota.

**Metacognición:** ¿cuándo te sentiste tentado a usar herencia solo para no repetir código?

**Proyección:** en **S5** escribirás un repositorio **genérico** que sirva para cualquier entidad, ordenarás con `Comparator` y lambdas, manejarás excepciones y conectarás todo a un menú CRUD: el producto de la Unidad I.

## Bibliografía

- Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley. (Ítem 18: prefiere composición a herencia).
- Liskov, B., & Wing, J. M. (1994). A behavioral notion of subtyping. *ACM Transactions on Programming Languages and Systems, 16*(6), 1811–1841.
- Oracle. (2023). *JEP 409: Sealed classes* y *JEP 441: Pattern matching for switch*. https://openjdk.org/jeps/441
- Horstmann, C. S. (2024). *Core Java, Volume I: Fundamentals* (13.ª ed.). Oracle Press.
