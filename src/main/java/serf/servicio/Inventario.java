package serf.servicio;

import java.util.HashMap;
import java.util.Map;

/** Inventario independiente por filial (cada filial administra el suyo). Seguro para uso concurrente web. */
public class Inventario {

    private final Map<String, Map<String, Integer>> stockPorFilial = new HashMap<>();

    public synchronized void agregar(String pais, String codigoProducto, int cantidad) {
        stockPorFilial.computeIfAbsent(pais, k -> new HashMap<>()).merge(codigoProducto, cantidad, Integer::sum);
    }

    public synchronized int stock(String pais, String codigoProducto) {
        return stockPorFilial.getOrDefault(pais, Map.of()).getOrDefault(codigoProducto, 0);
    }

    public synchronized void descontar(String pais, String codigoProducto, int cantidad) {
        int actual = stock(pais, codigoProducto);
        if (cantidad > actual) {
            throw new IllegalStateException("Stock insuficiente en " + pais + " para " + codigoProducto
                    + " (disponible " + actual + ", solicitado " + cantidad + ")");
        }
        stockPorFilial.get(pais).put(codigoProducto, actual - cantidad);
    }

    public synchronized Map<String, Map<String, Integer>> instantanea() {
        Map<String, Map<String, Integer>> copia = new HashMap<>();
        stockPorFilial.forEach((pais, m) -> copia.put(pais, new HashMap<>(m)));
        return copia;
    }
}
