package pe.edu.upeu.sysventas.service.impl;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.model.VentaDetalle;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.repository.VentaDetalleRepository;
import pe.edu.upeu.sysventas.repository.VentaRepository;
import pe.edu.upeu.sysventas.enums.EstadoVenta;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.service.IVentaService;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class VentaServiceImp extends CrudGenericoServiceImp<Venta, Long>
        implements IVentaService {

    private static final Logger logger = LoggerFactory.getLogger(VentaServiceImp.class);

    private final VentaRepository ventaRepository;
    private final VentaDetalleRepository ventaDetalleRepository;
    private final ProductoRepository productoRepository;
    private final DataSource dataSource;

    public VentaServiceImp(VentaRepository ventaRepository, VentaDetalleRepository ventaDetalleRepository,
                           ProductoRepository productoRepository, DataSource dataSource) {
        this.ventaRepository = ventaRepository;
        this.ventaDetalleRepository = ventaDetalleRepository;
        this.productoRepository = productoRepository;
        this.dataSource = dataSource;
    }

    @Override
    public Venta registrarVenta(Venta venta) {
        if (venta.getDetalleVenta() == null || venta.getDetalleVenta().isEmpty()) {
            throw new IllegalArgumentException("La venta no tiene productos");
        }
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);                       // 1) abrimos la transacción
            try {
                ventaRepository.saveWith(conn, venta);       // 2) cabecera -> genera id_venta
                for (VentaDetalle d : venta.getDetalleVenta()) {
                    d.setIdVenta(venta);
                    ventaDetalleRepository.saveWith(conn, d); // 3) cada línea del detalle
                    if (d.getIdProducto().getTipoProducto() == TipoProducto.PRODUCTO) {
                        int filas = productoRepository.descontarStock(conn,
                                d.getIdProducto().getIdProducto(), d.getCantidad());
                        if (filas == 0) {                     // 4) regla de negocio violada
                            throw new IllegalStateException(
                                    "Stock insuficiente de " + d.getIdProducto().getNombre());
                        }
                    }
                }
                conn.commit();                                // 5) todo bien: se confirma
                logger.info("Venta {} registrada con {} ítems", venta.getId(), venta.getDetalleVenta().size());
                return venta;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();                              // algo falló: se deshace TODO
                logger.warn("Venta revertida: {}", e.getMessage());
                throw e instanceof RuntimeException re ? re : new IllegalStateException(e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void anularVenta(Long idVenta) {
        Venta venta = findById(idVenta);
        if (!venta.getEstado().puedeAnularse()) {
            throw new IllegalStateException("La venta ya está " + venta.getEstado().getDescripcion());
        }
        List<VentaDetalle> detalle = venta.getDetalleVenta();   // findById ya trae el detalle
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ventaRepository.cambiarEstado(conn, idVenta, EstadoVenta.ANULADA.name());
                for (VentaDetalle d : detalle) {
                    productoRepository.reponerStock(conn, d.getIdProducto().getIdProducto(), d.getCantidad());
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e instanceof RuntimeException re ? re : new IllegalStateException(e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    protected ICrudGenericoRepository<Venta, Long> getRepo() {
        return ventaRepository;
    }

    @Override
    public Comprobante generarComprobante(Venta venta){
        Comprobante b = new Comprobante();
        b.setRucEmisor("20123456789");                 // datos ficticios del emisor
        b.setRazonSocial("MiMarket E.I.R.L.");
        b.setDireccion("Av. Principal 123");
        b.setUbigeo("Lima, Lima, Cercado");
        b.setTelefono("(01) 000-0000");

        b.setTipoDocumento("Factura".equals(venta.getTipoDoc()) ? "FACTURA ELECTRÓNICA" : "BOLETA DE VENTA ELECTRÓNICA");
        b.setSerie(venta.getSerie());
        b.setNumero(venta.getNumDoc());
        b.setFechaEmision(venta.getFechaGener().toString());
        b.setMoneda("PEN");

        b.setTipoDocCliente(venta.getDniruc().getTipoDocumento().name());
        b.setNroDocCliente(venta.getDniruc().getDniruc());
        b.setNombreCliente(venta.getDniruc().getNombres());
        b.setDireccionCliente(venta.getDniruc().getDireccion());

        List<ItemComprobante> items = new ArrayList<>();

        for (VentaDetalle vd : venta.getDetalleVenta()) {
            items.add(new ItemComprobante(vd.getIdProducto().getNombre(), vd.getCantidad(), BigDecimal.valueOf(vd.getPu())));
        }
        b.setItems(items);
        // Calcular totales
        BigDecimal total = items.stream()
                .map(ItemComprobante::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        b.setOpGravadas(total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP));
        b.setIgv(total.subtract(b.getOpGravadas()).setScale(2, RoundingMode.HALF_UP));
        b.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        return b;
    }


}
