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
