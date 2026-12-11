package serf.reporte;

/**
 * PATRÓN PROTOTYPE: el reporte es clonable (copia profunda del árbol Composite),
 * de modo que cada plantilla base se clona en lugar de reconstruirse.
 * También es el componente concreto del DECORATOR.
 */
public class Reporte implements DocumentoReporte {

    private final String tipo;
    private final String titulo;
    private String encabezado = "";
    private final Seccion raiz;
    private String pie = "";

    public Reporte(String tipo, String titulo, Seccion raiz) {
        this.tipo = tipo;
        this.titulo = titulo;
        this.raiz = raiz;
    }

    /** Operación clave de Prototype. */
    public Reporte clonar() {
        Reporte copia = new Reporte(tipo, titulo, raiz.copiar());
        copia.encabezado = encabezado;
        copia.pie = pie;
        return copia;
    }

    public String tipo() {
        return tipo;
    }

    public String titulo() {
        return titulo;
    }

    public Seccion raiz() {
        return raiz;
    }

    public void setEncabezado(String encabezado) {
        this.encabezado = encabezado;
    }

    public void setPie(String pie) {
        this.pie = pie;
    }

    @Override
    public String contenido() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(78)).append("\n");
        sb.append(titulo.toUpperCase()).append("\n");
        sb.append(encabezado).append("\n");
        sb.append("=".repeat(78)).append("\n\n");
        sb.append(raiz.render(0));
        sb.append("-".repeat(78)).append("\n").append(pie).append("\n");
        return sb.toString();
    }
}
