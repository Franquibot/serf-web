package serf.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Categoria;
import serf.modelo.Producto;

/** Módulo 1: Registro de Productos importados. */
public class RegistroProductos {

    private final Map<String, Producto> productos = new LinkedHashMap<>();
    private final Inventario inventario;
    private final ConfiguracionGlobal config = ConfiguracionGlobal.getInstancia();

    public RegistroProductos(Inventario inventario) {
        this.inventario = inventario;
    }

    public synchronized Producto registrar(String codigo, String nombre, String descripcionTecnica, Categoria categoria,
                              BigDecimal costoImportacion, String monedaOrigen, BigDecimal precioSugeridoLocal,
                              String proveedor, LocalDate fechaImportacion, int stockInicial, String paisDestino) {
        if (productos.containsKey(codigo)) {
            throw new IllegalArgumentException("Código de producto duplicado: " + codigo);
        }
        if (stockInicial <= 0) {
            throw new IllegalArgumentException("El stock inicial debe ser mayor que cero");
        }
        String monedaLocal = config.monedaDeFilial(paisDestino);
        // Conversión automática CNY (u otra) -> moneda corporativa
        BigDecimal costoEur = config.convertirAEur(costoImportacion, monedaOrigen);

        Producto p = new Producto(codigo, nombre, descripcionTecnica, categoria, costoImportacion,
                monedaOrigen.toUpperCase(), costoEur, precioSugeridoLocal, monedaLocal, proveedor,
                fechaImportacion, stockInicial, paisDestino);
        productos.put(codigo, p);
        inventario.agregar(paisDestino, codigo, stockInicial);
        return p;
    }

    public synchronized Producto buscar(String codigo) {
        Producto p = productos.get(codigo);
        if (p == null) {
            throw new IllegalArgumentException("Producto no encontrado: " + codigo);
        }
        return p;
    }

    public synchronized List<Producto> listar() {
        return new ArrayList<>(productos.values());
    }
}
