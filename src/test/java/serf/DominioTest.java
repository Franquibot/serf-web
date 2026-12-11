package serf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Categoria;
import serf.modelo.MetodoPago;
import serf.modelo.Producto;
import serf.modelo.Venta;
import serf.reporte.FirmaDigital;
import serf.reporte.GeneradorReportesFacade;
import serf.reporte.MarcaDeAgua;
import serf.reporte.Parrafo;
import serf.reporte.PlantillasReporte;
import serf.reporte.Reporte;
import serf.reporte.Seccion;
import serf.servicio.Inventario;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

/** Pruebas unitarias del dominio: módulos de negocio y los seis patrones de diseño. */
class DominioTest {

    private static final ConfiguracionGlobal CFG = ConfiguracionGlobal.getInstancia();

    private Inventario inventario;
    private RegistroProductos registro;
    private ServicioVentas ventas;
    private Producto smartphone;

    @BeforeAll
    static void filiales() {
        CFG.registrarFilial("Perú", "PEN");
        CFG.registrarFilial("España", "EUR");
    }

    @BeforeEach
    void escenario() {
        inventario = new Inventario();
        registro = new RegistroProductos(inventario);
        ventas = new ServicioVentas(registro, inventario);
        smartphone = registro.registrar("SP-X01", "Smartphone modelo X", "6.5\" AMOLED", Categoria.SMARTPHONE,
                new BigDecimal("1800"), "CNY", new BigDecimal("1500"), "Shenzhen TechSupply Co.",
                LocalDate.of(2026, 11, 3), 500, "Perú");
    }

    private Venta vender(String factura, int cantidad) {
        return ventas.registrar(factura, LocalDate.of(2026, 11, 10), "Perú", "SP-X01", cantidad,
                new BigDecimal("1450"), "Cliente", "Vendedor", MetodoPago.TARJETA);
    }

    // ---------- Singleton ----------
    @Test
    @DisplayName("Singleton: siempre devuelve la misma instancia")
    void singleton() {
        assertSame(CFG, ConfiguracionGlobal.getInstancia());
    }

    @Test
    @DisplayName("Conversión de moneda: 1800 CNY = 234.00 EUR y 1450 PEN = 362.50 EUR")
    void conversiones() {
        assertEquals(new BigDecimal("234.00"), CFG.convertirAEur(new BigDecimal("1800"), "CNY"));
        assertEquals(new BigDecimal("362.50"), CFG.convertirAEur(new BigDecimal("1450"), "PEN"));
    }

    @Test
    @DisplayName("Escalabilidad: una nueva filial se agrega sin tocar el código")
    void nuevaFilial() {
        CFG.registrarFilial("Colombia", "COP");
        assertEquals("COP", CFG.monedaDeFilial("Colombia"));
    }

    // ---------- Módulos ----------
    @Test
    @DisplayName("Registro de producto: convierte el costo y crea el stock inicial")
    void registroProducto() {
        assertEquals(new BigDecimal("234.00"), smartphone.costoImportacionEur());
        assertEquals(500, inventario.stock("Perú", "SP-X01"));
    }

    @Test
    @DisplayName("Venta de 100 unidades: descuenta stock y convierte a EUR")
    void ventaActualizaStock() {
        Venta v = vender("T-1", 100);
        assertEquals(400, inventario.stock("Perú", "SP-X01"));
        assertEquals(new BigDecimal("36250.00"), v.totalEur());
    }

    @Test
    @DisplayName("Validaciones: stock insuficiente, factura duplicada y filial no registrada")
    void validaciones() {
        assertThrows(IllegalStateException.class, () -> vender("T-2", 9999));
        vender("T-3", 1);
        assertThrows(IllegalArgumentException.class, () -> vender("T-3", 1));
        assertThrows(IllegalArgumentException.class, () -> ventas.registrar("T-4", LocalDate.of(2026, 11, 11),
                "Chile", "SP-X01", 1, new BigDecimal("1"), "C", "V", MetodoPago.EFECTIVO));
    }

    // ---------- Prototype ----------
    @Test
    @DisplayName("Prototype: modificar un clon no altera la plantilla")
    void prototype() {
        PlantillasReporte plantillas = new PlantillasReporte();
        Reporte c1 = plantillas.clonar(PlantillasReporte.MENSUAL);
        c1.raiz().agregar(new Seccion("Extra solo en el clon"));
        Reporte c2 = plantillas.clonar(PlantillasReporte.MENSUAL);
        assertNotSame(c1, c2);
        assertTrue(c1.contenido().contains("Extra solo en el clon"));
        assertFalse(c2.contenido().contains("Extra solo en el clon"));
    }

    // ---------- Composite ----------
    @Test
    @DisplayName("Composite: las subsecciones anidadas se renderizan con jerarquía")
    void composite() {
        Seccion raiz = new Seccion("A").agregar(new Seccion("A.1").agregar(new Parrafo("hoja")));
        String r = raiz.render(0);
        assertTrue(r.indexOf("A.1") > r.indexOf("A"));
        assertTrue(r.contains("hoja"));
    }

    // ---------- Decorator ----------
    @Test
    @DisplayName("Decorator: marca de agua y firma se acumulan sobre el reporte")
    void decorator() {
        Reporte base = new PlantillasReporte().clonar(PlantillasReporte.ANUAL);
        String s = new FirmaDigital(new MarcaDeAgua(base, "CONFIDENCIAL"), "Contable",
                LocalDateTime.of(2026, 12, 10, 10, 0)).contenido();
        assertTrue(s.contains("*** CONFIDENCIAL ***"));
        assertTrue(s.contains("SHA-256"));
        assertTrue(s.contains(base.contenido()));
    }

    @Test
    @DisplayName("Decorator: la firma digital cambia si cambia el contenido")
    void firmaDependeDelContenido() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 10, 0);
        Reporte base = new PlantillasReporte().clonar(PlantillasReporte.ANUAL);
        Reporte otro = base.clonar();
        otro.setPie("pie alterado");
        String huella1 = huella(new FirmaDigital(base, "Contable", fecha).contenido());
        String huella2 = huella(new FirmaDigital(otro, "Contable", fecha).contenido());
        assertNotNull(huella1);
        assertFalse(huella1.equals(huella2));
    }

    // ---------- Facade / Builder ----------
    @Test
    @DisplayName("Facade: genera el reporte mensual completo y firmado")
    void facade() {
        vender("T-5", 100);
        String r = new GeneradorReportesFacade(registro, ventas, inventario)
                .generarReporteMensual(YearMonth.of(2026, 11), "Área Contable");
        assertTrue(r.contains("1.1 Ingresos por país"));
        assertTrue(r.contains("2. Gastos de importación"));
        assertTrue(r.contains("36250.00"));
        assertTrue(r.contains("CONFIDENCIAL"));
        assertTrue(r.contains("SHA-256"));
    }

    @Test
    @DisplayName("Facade: filtra por período (la venta de noviembre no aparece en diciembre)")
    void facadeFiltraPeriodo() {
        vender("T-6", 100);
        String r = new GeneradorReportesFacade(registro, ventas, inventario)
                .generarReporteMensual(YearMonth.of(2026, 12), "Área Contable");
        assertFalse(r.contains("T-6"));
    }

    @Test
    @DisplayName("Facade: los tres tipos de reporte se generan")
    void facadeTipos() {
        vender("T-7", 10);
        GeneradorReportesFacade f = new GeneradorReportesFacade(registro, ventas, inventario);
        assertTrue(f.generarReporteTrimestral(2026, 4, "C").contains("TRIMESTRAL"));
        assertTrue(f.generarReporteAnual(2026, "C").contains("ANUAL"));
    }

    private static String huella(String texto) {
        return texto.substring(texto.indexOf("SHA-256")).trim();
    }
}
