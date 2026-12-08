package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import pe.edu.upeu.sysventas.enums.EstadoVenta;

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
    @Builder.Default
    private EstadoVenta estado = EstadoVenta.REGISTRADA;

    /** Total de la venta = suma de los subtotales de su detalle. */
    @Override
    public double calcularTotal() {
        if (detalleVenta == null) return 0;
        return detalleVenta.stream().mapToDouble(VentaDetalle::getSubtotal).sum();
    }
}
