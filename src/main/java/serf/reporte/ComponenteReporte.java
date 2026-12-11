package serf.reporte;

/** COMPOSITE - Componente: contrato común de hojas (tabla, texto, gráfico) y secciones. */
public interface ComponenteReporte {

    String render(int nivel);

    /** Copia profunda (necesaria para el patrón Prototype). */
    ComponenteReporte copiar();
}
