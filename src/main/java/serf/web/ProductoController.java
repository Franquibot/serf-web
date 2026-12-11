package serf.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import serf.config.ConfiguracionGlobal;
import serf.modelo.Categoria;
import serf.modelo.Producto;
import serf.servicio.RegistroProductos;

@Controller
public class ProductoController {

    private final RegistroProductos registro;
    private final ConfiguracionGlobal config;

    public ProductoController(RegistroProductos registro, ConfiguracionGlobal config) {
        this.registro = registro;
        this.config = config;
    }

    @GetMapping("/productos")
    public String listar(Model model) {
        model.addAttribute("productos", registro.listar());
        model.addAttribute("categorias", Categoria.values());
        model.addAttribute("filiales", config.getFiliales());
        model.addAttribute("monedas", config.getTasas().keySet());
        model.addAttribute("activo", "productos");
        return "productos";
    }

    @PostMapping("/productos")
    public String registrar(@RequestParam String codigo,
                            @RequestParam String nombre,
                            @RequestParam String descripcion,
                            @RequestParam Categoria categoria,
                            @RequestParam BigDecimal costoImportacion,
                            @RequestParam String monedaOrigen,
                            @RequestParam BigDecimal precioSugerido,
                            @RequestParam String proveedor,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaImportacion,
                            @RequestParam int stockInicial,
                            @RequestParam String paisDestino,
                            RedirectAttributes ra) {
        Producto p = registro.registrar(codigo.trim(), nombre.trim(), descripcion.trim(), categoria,
                costoImportacion, monedaOrigen, precioSugerido, proveedor.trim(), fechaImportacion,
                stockInicial, paisDestino);
        ra.addFlashAttribute("mensaje", "Producto " + p.codigo() + " registrado. Costo convertido: "
                + config.formatearMonto(p.costoImportacionEur()) + " por unidad.");
        return "redirect:/productos";
    }
}
