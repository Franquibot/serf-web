package serf.reporte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Producto;
import serf.modelo.Venta;

/**
 * PATRÓN BUILDER: ensambla paso a paso el reporte (encabezado, tablas de ventas,
 * gráficos comparativos, conclusiones) sobre un clon de plantilla. Usa Composite
 * para estructurar las secciones y subsecciones.
 */
public class ReporteBuilder {

    private final Reporte reporte;
    private final List<Venta> ventas;
    private final List<Producto> importaciones;
    private final Map<String, Map<String, Integer>> inventario;
    private final ConfiguracionGlobal cfg = ConfiguracionGlobal.getInstancia();

    public ReporteBuilder(Reporte plantillaClonada, List<Venta> ventas, List<Producto> importaciones,
                          Map<String, Map<String, Integer>> inventario) {
        this.reporte = plantillaClonada;
        this.ventas = ventas;
        this.importaciones = importaciones;
        this.inventario = inventario;
    }

    public ReporteBuilder conEncabezado(String periodo, LocalDate generado) {
        reporte.setEncabezado("Período: " + periodo + " | Moneda corporativa: " + cfg.getMonedaCorporativa()
                + " | Generado: " + generado.format(cfg.getFormatoFecha())
                + " | Filiales: " + String.join(", ", cfg.getFiliales().keySet()));
        return this;
    }

    public ReporteBuilder conTablaVentas() {
        Seccion s = new Seccion("Detalle de ventas consolidadas");
        Tabla t = new Tabla(List.of("Factura", "Fecha", "País", "Producto", "Cant.", "P.Unit EUR", "Total EUR"));
        ventas.stream().sorted(Comparator.comparing(Venta::fecha).thenComparing(Venta::numeroFactura)).forEach(v ->
                t.fila(List.of(v.numeroFactura(), v.fecha().format(cfg.getFormatoFecha()), v.pais(),
                        v.producto().nombre(), String.valueOf(v.cantidad()),
                        v.precioUnitarioEur().toPlainString(), v.totalEur().toPlainString())));
        s.agregar(t);
        reporte.raiz().agregar(s);
        return this;
    }

    public ReporteBuilder conSeccionIngresos() {
        Seccion ingresos = new Seccion("1. Ingresos");
        Map<String, BigDecimal> porPais = sumarPor(Venta::pais);
        Map<String, BigDecimal> porCategoria = sumarPor(v -> v.producto().categoria().etiqueta());
        ingresos.agregar(seccionTotales("1.1 Ingresos por país", "País", porPais));
        ingresos.agregar(seccionTotales("1.2 Ingresos por categoría de producto", "Categoría", porCategoria));
        reporte.raiz().agregar(ingresos);
        return this;
    }

    public ReporteBuilder conSeccionGastosImportacion() {
        Seccion gastos = new Seccion("2. Gastos de importación");
        Tabla t = new Tabla(List.of("Producto", "Proveedor", "Importado", "Costo orig.", "Costo EUR", "Cant.", "Gasto EUR"));
        BigDecimal total = BigDecimal.ZERO;
        for (Producto p : importaciones) {
            t.fila(List.of(p.nombre(), p.proveedor(), p.fechaImportacion().format(cfg.getFormatoFecha()),
                    p.costoImportacion().toPlainString() + " " + p.monedaOrigen(),
                    p.costoImportacionEur().toPlainString(), String.valueOf(p.stockInicial()),
                    p.gastoTotalEur().toPlainString()));
            total = total.add(p.gastoTotalEur());
        }
        gastos.agregar(new Seccion("2.1 Lotes importados en el período").agregar(t));
        gastos.agregar(new Seccion("2.2 Total").agregar(
                new Parrafo("Gasto total de importación: " + cfg.formatearMonto(total))));
        reporte.raiz().agregar(gastos);
        return this;
    }

    public ReporteBuilder conSeccionInventario() {
        Seccion inv = new Seccion("3. Inventario por filial (stock actual)");
        Tabla t = new Tabla(List.of("País", "Código", "Stock"));
        new TreeMap<>(inventario).forEach((pais, productos) ->
                new TreeMap<>(productos).forEach((codigo, stock) ->
                        t.fila(List.of(pais, codigo, String.valueOf(stock)))));
        inv.agregar(t);
        reporte.raiz().agregar(inv);
        return this;
    }

    public ReporteBuilder conGraficoComparativo() {
        BigDecimal ingresos = ventas.stream().map(Venta::totalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gastos = importaciones.stream().map(Producto::gastoTotalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        Seccion s = new Seccion("4. Comparativo ingresos vs. gastos");
        s.agregar(new GraficoBarras("Ingresos vs. gastos de importación")
                .dato("Ingresos", ingresos).dato("Gastos importación", gastos));
        GraficoBarras porPais = new GraficoBarras("Ingresos por país");
        sumarPor(Venta::pais).forEach(porPais::dato);
        s.agregar(porPais);
        reporte.raiz().agregar(s);
        return this;
    }

    public ReporteBuilder conConclusiones() {
        BigDecimal ingresos = ventas.stream().map(Venta::totalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal costoVendido = ventas.stream().map(Venta::costoEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gastos = importaciones.stream().map(Producto::gastoTotalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        Seccion c = new Seccion("5. Conclusiones");
        c.agregar(new Parrafo("- Ingresos totales: " + cfg.formatearMonto(ingresos)));
        c.agregar(new Parrafo("- Costo de importación de lo vendido: " + cfg.formatearMonto(costoVendido)));
        c.agregar(new Parrafo("- Utilidad bruta: " + cfg.formatearMonto(ingresos.subtract(costoVendido))));
        c.agregar(new Parrafo("- Gastos de importación del período: " + cfg.formatearMonto(gastos)));
        sumarPor(Venta::pais).entrySet().stream().max(Map.Entry.comparingByValue()).ifPresent(e ->
                c.agregar(new Parrafo("- Filial con mayores ingresos: " + e.getKey()
                        + " (" + cfg.formatearMonto(e.getValue()) + ")")));
        sumarPor(v -> v.producto().categoria().etiqueta()).entrySet().stream()
                .max(Map.Entry.comparingByValue()).ifPresent(e ->
                        c.agregar(new Parrafo("- Categoría líder: " + e.getKey())));
        reporte.raiz().agregar(c);
        return this;
    }

    public Reporte build() {
        return reporte;
    }

    // ---- utilidades ----

    private Map<String, BigDecimal> sumarPor(Function<Venta, String> clave) {
        return ventas.stream().collect(Collectors.groupingBy(clave, TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Venta::totalEur, BigDecimal::add)));
    }

    private Seccion seccionTotales(String titulo, String encabezadoClave, Map<String, BigDecimal> datos) {
        Tabla t = new Tabla(List.of(encabezadoClave, "Ingresos EUR"));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> e : datos.entrySet()) {
            t.fila(new ArrayList<>(List.of(e.getKey(), e.getValue().toPlainString())));
            total = total.add(e.getValue());
        }
        t.fila(List.of("TOTAL", total.toPlainString()));
        return new Seccion(titulo).agregar(t);
    }
}
