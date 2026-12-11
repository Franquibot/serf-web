package serf.config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PATRÓN SINGLETON.
 * Única fuente de verdad de la configuración corporativa: moneda, tasas de cambio,
 * formato de presentación y filiales registradas. Implementación thread-safe
 * mediante "initialization-on-demand holder".
 */
public final class ConfiguracionGlobal {

    private static final class Holder {
        private static final ConfiguracionGlobal INSTANCIA = new ConfiguracionGlobal();
    }

    public static ConfiguracionGlobal getInstancia() {
        return Holder.INSTANCIA;
    }

    private final String monedaCorporativa = "EUR";
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Valor de 1 unidad de cada moneda expresado en EUR. */
    private final Map<String, BigDecimal> tasasAEur = new ConcurrentHashMap<>();
    /** País de la filial -> moneda local. */
    private final Map<String, String> filiales = new ConcurrentHashMap<>();

    private ConfiguracionGlobal() {
        tasasAEur.put("EUR", BigDecimal.ONE);
        tasasAEur.put("CNY", new BigDecimal("0.13"));
        tasasAEur.put("PEN", new BigDecimal("0.25"));
        tasasAEur.put("USD", new BigDecimal("0.92"));
        tasasAEur.put("MXN", new BigDecimal("0.05"));
        tasasAEur.put("COP", new BigDecimal("0.00023"));
    }

    public String getMonedaCorporativa() {
        return monedaCorporativa;
    }

    public DateTimeFormatter getFormatoFecha() {
        return formatoFecha;
    }

    public void registrarTasa(String moneda, BigDecimal valorEnEur) {
        tasasAEur.put(moneda.toUpperCase(), valorEnEur);
    }

    /** Escalabilidad: una nueva filial se agrega sin tocar el resto del sistema. */
    public void registrarFilial(String pais, String monedaLocal) {
        if (!tasasAEur.containsKey(monedaLocal.toUpperCase())) {
            throw new IllegalArgumentException("Moneda sin tasa configurada: " + monedaLocal);
        }
        filiales.put(pais, monedaLocal.toUpperCase());
    }

    public String monedaDeFilial(String pais) {
        String moneda = filiales.get(pais);
        if (moneda == null) {
            throw new IllegalArgumentException("Filial no registrada: " + pais);
        }
        return moneda;
    }

    public Map<String, BigDecimal> getTasas() {
        return new TreeMap<>(tasasAEur);
    }

    public Map<String, String> getFiliales() {
        return new TreeMap<>(filiales);
    }

    /** Convierte un monto de cualquier moneda configurada a la moneda corporativa. */
    public BigDecimal convertirAEur(BigDecimal monto, String monedaOrigen) {
        BigDecimal tasa = tasasAEur.get(monedaOrigen.toUpperCase());
        if (tasa == null) {
            throw new IllegalArgumentException("Moneda sin tasa configurada: " + monedaOrigen);
        }
        return monto.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
    }

    public String formatearMonto(BigDecimal monto) {
        return String.format(Locale.US, "%s %,.2f", monedaCorporativa, monto);
    }
}
