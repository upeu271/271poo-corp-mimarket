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
