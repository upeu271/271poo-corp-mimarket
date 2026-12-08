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
