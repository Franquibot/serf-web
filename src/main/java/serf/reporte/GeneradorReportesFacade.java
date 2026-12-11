package serf.reporte;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Producto;
import serf.modelo.Venta;
import serf.servicio.Inventario;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

/**
 * PATRÓN FACADE: expone un único método por tipo de reporte. Internamente coordina
 * ConfiguracionGlobal (Singleton), plantillas (Prototype), ReporteBuilder (Builder),
 * Seccion (Composite) y MarcaDeAgua/FirmaDigital (Decorator).
 */
public class GeneradorReportesFacade {

    private final RegistroProductos registro;
    private final ServicioVentas servicioVentas;
    private final Inventario inventario;
    private final PlantillasReporte plantillas = new PlantillasReporte();
    private final ConfiguracionGlobal cfg = ConfiguracionGlobal.getInstancia();

    public GeneradorReportesFacade(RegistroProductos registro, ServicioVentas servicioVentas, Inventario inventario) {
        this.registro = registro;
        this.servicioVentas = servicioVentas;
        this.inventario = inventario;
    }

    public String generarReporteMensual(YearMonth mes, String firmante) {
        LocalDate desde = mes.atDay(1);
        LocalDate hasta = mes.atEndOfMonth();
        String periodo = mes.getMonth() + " " + mes.getYear();
        return generar(PlantillasReporte.MENSUAL, periodo, desde, hasta, firmante);
    }

    public String generarReporteTrimestral(int anio, int trimestre, String firmante) {
        LocalDate desde = LocalDate.of(anio, (trimestre - 1) * 3 + 1, 1);
        LocalDate hasta = desde.plusMonths(3).minusDays(1);
        return generar(PlantillasReporte.TRIMESTRAL, "T" + trimestre + " " + anio, desde, hasta, firmante);
    }

    public String generarReporteAnual(int anio, String firmante) {
        return generar(PlantillasReporte.ANUAL, String.valueOf(anio),
                LocalDate.of(anio, 1, 1), LocalDate.of(anio, 12, 31), firmante);
    }

    private String generar(String tipo, String periodo, LocalDate desde, LocalDate hasta, String firmante) {
        List<Venta> ventas = servicioVentas.listar().stream()
                .filter(v -> !v.fecha().isBefore(desde) && !v.fecha().isAfter(hasta)).toList();
        List<Producto> importaciones = registro.listar().stream()
                .filter(p -> !p.fechaImportacion().isBefore(desde) && !p.fechaImportacion().isAfter(hasta)).toList();

        // 1) Prototype: clonar plantilla  2) Builder + Composite: armar contenido
        Reporte base = plantillas.clonar(tipo);
        ReporteBuilder builder = new ReporteBuilder(base, ventas, importaciones, inventario.instantanea())
                .conEncabezado(periodo, LocalDate.now());
        switch (tipo) {
            case PlantillasReporte.MENSUAL -> builder.conSeccionIngresos().conTablaVentas()
                    .conSeccionGastosImportacion().conSeccionInventario().conGraficoComparativo().conConclusiones();
            case PlantillasReporte.TRIMESTRAL -> builder.conSeccionIngresos().conSeccionGastosImportacion()
                    .conGraficoComparativo().conConclusiones();
            default -> builder.conSeccionIngresos().conSeccionGastosImportacion().conSeccionInventario()
                    .conGraficoComparativo().conConclusiones();
        }
        Reporte reporte = builder.build();

        // 3) Decorator: marca de agua y firma digital
        DocumentoReporte seguro = new FirmaDigital(
                new MarcaDeAgua(reporte, "CONFIDENCIAL - FINANCORP S.A. (" + cfg.getMonedaCorporativa() + ")"),
                firmante, LocalDateTime.now());
        return seguro.contenido();
    }
}
