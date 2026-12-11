package serf.reporte;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import serf.config.ConfiguracionGlobal;

/** COMPOSITE - Hoja: gráfico comparativo de barras en texto. */
public class GraficoBarras implements ComponenteReporte {

    private static final int ANCHO_MAX = 40;

    private final String titulo;
    private final Map<String, BigDecimal> datos = new LinkedHashMap<>();

    public GraficoBarras(String titulo) {
        this.titulo = titulo;
    }

    public GraficoBarras dato(String etiqueta, BigDecimal valor) {
        datos.put(etiqueta, valor);
        return this;
    }

    @Override
    public String render(int nivel) {
        String sangria = "  ".repeat(Math.max(0, nivel));
        BigDecimal max = datos.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        if (max.signum() <= 0) {
            max = BigDecimal.ONE;
        }
        int anchoEtiqueta = datos.keySet().stream().mapToInt(String::length).max().orElse(0);
        ConfiguracionGlobal cfg = ConfiguracionGlobal.getInstancia();
        StringBuilder sb = new StringBuilder(sangria).append("[Gráfico] ").append(titulo).append("\n");
        for (Map.Entry<String, BigDecimal> e : datos.entrySet()) {
            int barras = e.getValue().multiply(BigDecimal.valueOf(ANCHO_MAX))
                    .divide(max, 0, java.math.RoundingMode.HALF_UP).intValue();
            sb.append(sangria).append(String.format("%-" + anchoEtiqueta + "s ", e.getKey()))
                    .append("#".repeat(Math.max(barras, 0))).append(" ")
                    .append(cfg.formatearMonto(e.getValue())).append("\n");
        }
        return sb.toString();
    }

    @Override
    public GraficoBarras copiar() {
        GraficoBarras g = new GraficoBarras(titulo);
        g.datos.putAll(datos);
        return g;
    }
}
