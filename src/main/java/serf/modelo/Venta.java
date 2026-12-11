package serf.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Venta(
        String numeroFactura,
        LocalDate fecha,
        String pais,
        Producto producto,
        int cantidad,
        BigDecimal precioUnitarioLocal,
        String monedaLocal,
        BigDecimal precioUnitarioEur,
        String cliente,
        String vendedor,
        MetodoPago metodoPago) {

    public BigDecimal totalEur() {
        return precioUnitarioEur.multiply(BigDecimal.valueOf(cantidad));
    }

    /** Costo de importación de lo vendido, en EUR. */
    public BigDecimal costoEur() {
        return producto.costoImportacionEur().multiply(BigDecimal.valueOf(cantidad));
    }
}
