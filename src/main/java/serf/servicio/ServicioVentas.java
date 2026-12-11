package serf.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import serf.config.ConfiguracionGlobal;
import serf.modelo.MetodoPago;
import serf.modelo.Producto;
import serf.modelo.Venta;

/** Módulo 2: Ventas. Actualiza stock y convierte a la moneda corporativa. */
public class ServicioVentas {

    private final List<Venta> ventas = new ArrayList<>();
    private final RegistroProductos registro;
    private final Inventario inventario;
    private final ConfiguracionGlobal config = ConfiguracionGlobal.getInstancia();

    public ServicioVentas(RegistroProductos registro, Inventario inventario) {
        this.registro = registro;
        this.inventario = inventario;
    }

    public synchronized Venta registrar(String numeroFactura, LocalDate fecha, String pais, String codigoProducto,
                           int cantidad, BigDecimal precioUnitarioLocal, String cliente, String vendedor,
                           MetodoPago metodoPago) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        if (ventas.stream().anyMatch(v -> v.numeroFactura().equals(numeroFactura))) {
            throw new IllegalArgumentException("Factura duplicada: " + numeroFactura);
        }
        Producto producto = registro.buscar(codigoProducto);
        String monedaLocal = config.monedaDeFilial(pais);

        inventario.descontar(pais, codigoProducto, cantidad);            // actualización automática de stock
        BigDecimal precioEur = config.convertirAEur(precioUnitarioLocal, monedaLocal); // conversión a EUR

        Venta v = new Venta(numeroFactura, fecha, pais, producto, cantidad, precioUnitarioLocal,
                monedaLocal, precioEur, cliente, vendedor, metodoPago);
        ventas.add(v);
        return v;
    }

    public synchronized List<Venta> listar() {
        return List.copyOf(ventas);
    }
}
