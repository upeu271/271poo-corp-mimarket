package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.model.Venta;


public interface IVentaService extends ICrudGenericoService<Venta, Long> {
    /** Guarda cabecera + detalle y descuenta stock en UNA transacción (todo o nada). */
    Venta registrarVenta(Venta venta);

    /** Marca la venta como ANULADA y devuelve el stock, también en una transacción. */
    void anularVenta(Long idVenta);

    Comprobante generarComprobante(Venta venta);
}
