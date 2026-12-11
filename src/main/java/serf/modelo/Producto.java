package serf.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Producto importado. El costo se guarda en la moneda de origen y también en EUR
 * (convertido al registrarse); el precio sugerido está en la moneda local de la filial destino.
 */
public record Producto(
        String codigo,
        String nombre,
        String descripcionTecnica,
        Categoria categoria,
        BigDecimal costoImportacion,
        String monedaOrigen,
        BigDecimal costoImportacionEur,
        BigDecimal precioVentaSugerido,
        String monedaLocal,
        String proveedor,
        LocalDate fechaImportacion,
        int stockInicial,
        String paisDestino) {

    /** Gasto total de importación del lote, en EUR. */
    public BigDecimal gastoTotalEur() {
        return costoImportacionEur.multiply(BigDecimal.valueOf(stockInicial));
    }
}
