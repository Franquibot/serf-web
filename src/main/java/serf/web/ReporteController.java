package serf.web;

import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import serf.reporte.GeneradorReportesFacade;
import serf.reporte.PlantillasReporte;

/** La pantalla solo conoce al Facade: un método por tipo de reporte. */
@Controller
public class ReporteController {

    private final GeneradorReportesFacade facade;

    public ReporteController(GeneradorReportesFacade facade) {
        this.facade = facade;
    }

    @GetMapping("/reportes")
    public String formulario(Model model) {
        preparar(model, PlantillasReporte.MENSUAL, 2026, 11, 4, "Área Contable");
        return "reportes";
    }

    @PostMapping("/reportes/generar")
    public String generar(@RequestParam String tipo, @RequestParam int anio, @RequestParam int mes,
                          @RequestParam int trimestre, @RequestParam String firmante, Model model) {
        String texto = generarTexto(tipo, anio, mes, trimestre, firmante);
        preparar(model, tipo, anio, mes, trimestre, firmante);
        model.addAttribute("reporte", texto);
        return "reportes";
    }

    @PostMapping("/reportes/descargar")
    public ResponseEntity<byte[]> descargar(@RequestParam String tipo, @RequestParam int anio,
                                            @RequestParam int mes, @RequestParam int trimestre,
                                            @RequestParam String firmante) {
        String texto = generarTexto(tipo, anio, mes, trimestre, firmante);
        String nombre = "reporte_" + tipo.toLowerCase() + "_" + anio + ".txt";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nombre).build().toString())
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(texto.getBytes(StandardCharsets.UTF_8));
    }

    private String generarTexto(String tipo, int anio, int mes, int trimestre, String firmante) {
        String quien = firmante.isBlank() ? "Área Contable" : firmante.trim();
        return switch (tipo) {
            case PlantillasReporte.MENSUAL -> facade.generarReporteMensual(YearMonth.of(anio, mes), quien);
            case PlantillasReporte.TRIMESTRAL -> facade.generarReporteTrimestral(anio, trimestre, quien);
            case PlantillasReporte.ANUAL -> facade.generarReporteAnual(anio, quien);
            default -> throw new IllegalArgumentException("Tipo de reporte no válido: " + tipo);
        };
    }

    private void preparar(Model model, String tipo, int anio, int mes, int trimestre, String firmante) {
        model.addAttribute("tipo", tipo);
        model.addAttribute("anio", anio);
        model.addAttribute("mes", mes);
        model.addAttribute("trimestre", trimestre);
        model.addAttribute("firmante", firmante);
        model.addAttribute("activo", "reportes");
    }
}
