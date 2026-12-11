package serf.web;

import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import serf.config.ConfiguracionGlobal;

/** Administra el Singleton ConfiguracionGlobal: filiales y tasas de cambio (escalabilidad). */
@Controller
public class ConfiguracionController {

    private final ConfiguracionGlobal config;

    public ConfiguracionController(ConfiguracionGlobal config) {
        this.config = config;
    }

    @GetMapping("/configuracion")
    public String ver(Model model) {
        model.addAttribute("moneda", config.getMonedaCorporativa());
        model.addAttribute("tasas", config.getTasas());
        model.addAttribute("filiales", config.getFiliales());
        model.addAttribute("activo", "configuracion");
        return "configuracion";
    }

    @PostMapping("/configuracion/tasas")
    public String guardarTasa(@RequestParam String moneda, @RequestParam BigDecimal valor, RedirectAttributes ra) {
        String codigo = moneda.trim().toUpperCase();
        if (codigo.length() != 3) {
            throw new IllegalArgumentException("La moneda debe tener 3 letras (por ejemplo CLP).");
        }
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException("La tasa debe ser mayor que cero.");
        }
        config.registrarTasa(codigo, valor);
        ra.addFlashAttribute("mensaje", "Tasa guardada: 1 " + codigo + " = " + valor + " " + config.getMonedaCorporativa());
        return "redirect:/configuracion";
    }

    @PostMapping("/configuracion/filiales")
    public String agregarFilial(@RequestParam String pais, @RequestParam String moneda, RedirectAttributes ra) {
        if (pais.isBlank()) {
            throw new IllegalArgumentException("Indica el país de la filial.");
        }
        config.registrarFilial(pais.trim(), moneda);
        ra.addFlashAttribute("mensaje", "Filial " + pais.trim() + " (" + moneda + ") agregada.");
        return "redirect:/configuracion";
    }
}
