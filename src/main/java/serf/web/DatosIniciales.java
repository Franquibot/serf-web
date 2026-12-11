package serf.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Categoria;
import serf.modelo.MetodoPago;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

/** Carga datos de demostración (noviembre de 2026) para poder probar la aplicación al abrirla. */
@Component
public class DatosIniciales implements ApplicationRunner {

    private final ConfiguracionGlobal config;
    private final RegistroProductos registro;
    private final ServicioVentas ventas;
    private final boolean cargarDemo;

    public DatosIniciales(ConfiguracionGlobal config, RegistroProductos registro, ServicioVentas ventas,
                          @Value("${serf.datos-demo:true}") boolean cargarDemo) {
        this.config = config;
        this.registro = registro;
        this.ventas = ventas;
        this.cargarDemo = cargarDemo;
    }

    @Override
    public void run(ApplicationArguments args) {
        config.registrarFilial("España", "EUR");
        config.registrarFilial("Perú", "PEN");
        config.registrarFilial("México", "MXN");
        if (!cargarDemo) {
            return;
        }

        registro.registrar("SP-X01", "Smartphone modelo X", "Pantalla AMOLED 6.5\", 8 GB RAM, 256 GB",
                Categoria.SMARTPHONE, new BigDecimal("1800.00"), "CNY", new BigDecimal("1500.00"),
                "Shenzhen TechSupply Co.", LocalDate.of(2026, 11, 3), 500, "Perú");
        registro.registrar("LP-A15", "Laptop A15", "15.6\" FHD, Core i7, 16 GB, SSD 512 GB",
                Categoria.LAPTOP, new BigDecimal("3600.00"), "CNY", new BigDecimal("14000.00"),
                "Shenzhen TechSupply Co.", LocalDate.of(2026, 11, 5), 80, "México");
        registro.registrar("RT-R50", "Router Wi-Fi 6 R50", "AX3000 doble banda",
                Categoria.REDES, new BigDecimal("150.00"), "CNY", new BigDecimal("79.90"),
                "Guangzhou NetParts Ltd.", LocalDate.of(2026, 10, 15), 200, "España");

        ventas.registrar("F001-0001", LocalDate.of(2026, 11, 10), "Perú", "SP-X01", 100,
                new BigDecimal("1450.00"), "Distribuidora Andina SAC", "Lucía Paredes", MetodoPago.TRANSFERENCIA);
        ventas.registrar("M001-0001", LocalDate.of(2026, 11, 12), "México", "LP-A15", 15,
                new BigDecimal("13500.00"), "Corporación Azteca", "Carlos Ruiz", MetodoPago.TARJETA);
        ventas.registrar("E001-0001", LocalDate.of(2026, 11, 18), "España", "RT-R50", 60,
                new BigDecimal("75.00"), "Redes Iberia S.L.", "Marta Gil", MetodoPago.EFECTIVO);
    }
}
