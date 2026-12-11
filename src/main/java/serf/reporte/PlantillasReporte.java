package serf.reporte;

import java.util.HashMap;
import java.util.Map;

/**
 * PATRÓN PROTOTYPE - Registro de prototipos: plantillas base por tipo de reporte.
 * Para crear un reporte se clona la plantilla; nunca se modifica el original.
 */
public class PlantillasReporte {

    public static final String MENSUAL = "MENSUAL";
    public static final String TRIMESTRAL = "TRIMESTRAL";
    public static final String ANUAL = "ANUAL";

    private final Map<String, Reporte> prototipos = new HashMap<>();

    public PlantillasReporte() {
        registrar(plantilla(MENSUAL, "Reporte Mensual de Ingresos Consolidado"));
        registrar(plantilla(TRIMESTRAL, "Reporte Trimestral de Gastos e Ingresos"));
        registrar(plantilla(ANUAL, "Reporte Anual Consolidado"));
    }

    private Reporte plantilla(String tipo, String titulo) {
        Reporte r = new Reporte(tipo, titulo, new Seccion("Reporte corporativo FinanCorp S.A."));
        r.setPie("Formato estandarizado FinanCorp S.A. - Gerencia Corporativa (sede central: España)");
        return r;
    }

    public void registrar(Reporte plantilla) {
        prototipos.put(plantilla.tipo(), plantilla);
    }

    public Reporte clonar(String tipo) {
        Reporte base = prototipos.get(tipo);
        if (base == null) {
            throw new IllegalArgumentException("No existe plantilla para el tipo: " + tipo);
        }
        return base.clonar();
    }
}
