package pe.edu.upeu.sysventas.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Totales de una venta calculados con BigDecimal (dinero exacto, sin errores de double).
 * Los precios del minimarket YA incluyen IGV: total = base + igv, con base = total / 1.18.
 */
public record TotalesVenta(BigDecimal base, BigDecimal igv, BigDecimal total) {

    public static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    /** Suma los subtotales (cantidad × precio) y separa base imponible e IGV. */
    public static TotalesVenta desdeSubtotales(Collection<Double> subtotales) {
        BigDecimal total = subtotales.stream()
                .map(BigDecimal::valueOf)              // valueOf(double) usa el texto "4.5", no el binario
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal base = total.divide(BigDecimal.ONE.add(TASA_IGV), 2, RoundingMode.HALF_UP);
        return new TotalesVenta(base, total.subtract(base), total);
    }

    /** Subtotal de una línea: cantidad × precio unitario, redondeado a céntimos. */
    public static BigDecimal subtotal(double cantidad, double precioUnitario) {
        return BigDecimal.valueOf(cantidad)
                .multiply(BigDecimal.valueOf(precioUnitario))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
