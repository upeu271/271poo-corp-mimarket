package pe.edu.upeu.sysventas.enums;

/** Estados posibles de una venta. Solo una venta REGISTRADA puede anularse. */
public enum EstadoVenta {
    REGISTRADA("Registrada"),
    ANULADA("Anulada");

    private final String descripcion;

    EstadoVenta(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean puedeAnularse() {
        return this == REGISTRADA;
    }
}
