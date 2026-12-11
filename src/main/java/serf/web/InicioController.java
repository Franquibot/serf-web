package serf.web;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Producto;
import serf.modelo.Venta;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

@Controller
public class InicioController {

    private final RegistroProductos registro;
    private final ServicioVentas ventas;
    private final ConfiguracionGlobal config;

    public InicioController(RegistroProductos registro, ServicioVentas ventas, ConfiguracionGlobal config) {
        this.registro = registro;
        this.ventas = ventas;
        this.config = config;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<Venta> todas = ventas.listar();
        List<Producto> productos = registro.listar();

        BigDecimal ingresos = todas.stream().map(Venta::totalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal costoVendido = todas.stream().map(Venta::costoEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gastos = productos.stream().map(Producto::gastoTotalEur).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> porPais = todas.stream().collect(Collectors.groupingBy(Venta::pais, TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Venta::totalEur, BigDecimal::add)));

        model.addAttribute("ingresos", ingresos);
        model.addAttribute("gastos", gastos);
        model.addAttribute("utilidad", ingresos.subtract(costoVendido));
        model.addAttribute("numVentas", todas.size());
        model.addAttribute("numProductos", productos.size());
        model.addAttribute("numFiliales", config.getFiliales().size());
        model.addAttribute("ingresosPorPais", porPais);
        model.addAttribute("ultimasVentas", todas.stream()
                .sorted(Comparator.comparing(Venta::fecha).thenComparing(Venta::numeroFactura).reversed())
                .limit(5).toList());
        model.addAttribute("moneda", config.getMonedaCorporativa());
        model.addAttribute("activo", "inicio");
        return "inicio";
    }
}
