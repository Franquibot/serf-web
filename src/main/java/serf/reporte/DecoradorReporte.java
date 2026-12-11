package serf.reporte;

/** PATRÓN DECORATOR - Decorador base: envuelve un DocumentoReporte y lo extiende. */
public abstract class DecoradorReporte implements DocumentoReporte {

    protected final DocumentoReporte envuelto;

    protected DecoradorReporte(DocumentoReporte envuelto) {
        this.envuelto = envuelto;
    }
}
