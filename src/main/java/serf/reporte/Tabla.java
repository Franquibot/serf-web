package serf.reporte;

import java.util.ArrayList;
import java.util.List;

/** COMPOSITE - Hoja: tabla de datos. */
public class Tabla implements ComponenteReporte {

    private final List<String> columnas;
    private final List<List<String>> filas = new ArrayList<>();

    public Tabla(List<String> columnas) {
        this.columnas = List.copyOf(columnas);
    }

    public Tabla fila(List<String> valores) {
        filas.add(List.copyOf(valores));
        return this;
    }

    @Override
    public String render(int nivel) {
        int n = columnas.size();
        int[] ancho = new int[n];
        for (int i = 0; i < n; i++) {
            ancho[i] = columnas.get(i).length();
            for (List<String> f : filas) {
                ancho[i] = Math.max(ancho[i], f.get(i).length());
            }
        }
        String sangria = "  ".repeat(Math.max(0, nivel));
        StringBuilder sb = new StringBuilder();
        sb.append(sangria).append(linea(columnas, ancho)).append("\n");
        StringBuilder sep = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sep.append("-".repeat(ancho[i])).append(i < n - 1 ? "-+-" : "");
        }
        sb.append(sangria).append(sep).append("\n");
        for (List<String> f : filas) {
            sb.append(sangria).append(linea(f, ancho)).append("\n");
        }
        return sb.toString();
    }

    private String linea(List<String> celdas, int[] ancho) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < celdas.size(); i++) {
            sb.append(String.format("%-" + ancho[i] + "s", celdas.get(i)));
            if (i < celdas.size() - 1) {
                sb.append(" | ");
            }
        }
        return sb.toString();
    }

    @Override
    public Tabla copiar() {
        Tabla t = new Tabla(columnas);
        filas.forEach(t::fila);
        return t;
    }
}
