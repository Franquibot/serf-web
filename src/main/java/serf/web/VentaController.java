package serf.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import serf.config.ConfiguracionGlobal;
import serf.modelo.MetodoPago;
import serf.modelo.Venta;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

@Controller
public class VentaController {

    private final ServicioVentas ventas;
    private final RegistroProductos registro;
    private final ConfiguracionGlobal config;

    public VentaController(ServicioVentas ventas, RegistroProductos registro, ConfiguracionGlobal config) {
        this.ventas = ventas;
        this.registro = registro;
        this.config = config;
    }

    @GetMapping("/ventas")
    public String listar(Model model) {
        model.addAttribute("ventas", ventas.listar().stream()
                .sorted(Comparator.comparing(Venta::fecha).thenComparing(Venta::numeroFactura).reversed())
                .toList());
        model.addAttribute("productos", registro.listar());
        model.addAttribute("filiales", config.getFiliales());
        model.addAttribute("metodos", MetodoPago.values());
        model.addAttribute("activo", "ventas");
        return "ventas";
    }

    @PostMapping("/ventas")
    public String registrar(@RequestParam String numeroFactura,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            @RequestParam String pais,
                            @RequestParam String codigoProducto,
                            @RequestParam int cantidad,
                            @RequestParam BigDecimal precioUnitario,
                            @RequestParam String cliente,
                            @RequestParam String vendedor,
                            @RequestParam MetodoPago metodoPago,
                            RedirectAttributes ra) {
        Venta v = ventas.registrar(numeroFactura.trim(), fecha, pais, codigoProducto, cantidad, precioUnitario,
                cliente.trim(), vendedor.trim(), metodoPago);
        ra.addFlashAttribute("mensaje", "Venta " + v.numeroFactura() + " registrada: " + v.cantidad()
                + " u. = " + config.formatearMonto(v.totalEur()) + ". Stock actualizado.");
        return "redirect:/ventas";
    }
}
