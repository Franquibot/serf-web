package serf.web;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import serf.modelo.Producto;
import serf.servicio.Inventario;
import serf.servicio.RegistroProductos;

@Controller
public class InventarioController {

    public record FilaInventario(String pais, String codigo, String nombre, String categoria, int stock) { }

    private final Inventario inventario;
    private final RegistroProductos registro;

    public InventarioController(Inventario inventario, RegistroProductos registro) {
        this.inventario = inventario;
        this.registro = registro;
    }

    @GetMapping("/inventario")
    public String ver(Model model) {
        List<FilaInventario> filas = new ArrayList<>();
        new TreeMap<>(inventario.instantanea()).forEach((pais, productos) ->
                new TreeMap<>(productos).forEach((codigo, stock) -> {
                    Producto p = registro.buscar(codigo);
                    filas.add(new FilaInventario(pais, codigo, p.nombre(), p.categoria().etiqueta(), stock));
                }));
        model.addAttribute("filas", filas);
        model.addAttribute("activo", "inventario");
        return "inventario";
    }
}
